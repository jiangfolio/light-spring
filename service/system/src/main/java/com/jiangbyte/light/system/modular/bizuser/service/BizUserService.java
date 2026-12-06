package com.jiangbyte.light.system.modular.bizuser.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.AppConfigSupport;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.core.support.PasswordSupport;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserCreateReq;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserDetailQuery;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserItem;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserPageQuery;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserUnlockReq;
import com.jiangbyte.light.system.modular.bizuser.dto.BizUserDtos.BizUserUpdateReq;
import com.jiangbyte.light.system.modular.bizuser.entity.BizPasswordHistory;
import com.jiangbyte.light.system.modular.bizuser.entity.BizUser;
import com.jiangbyte.light.system.modular.bizuser.mapper.BizPasswordHistoryMapper;
import com.jiangbyte.light.system.modular.bizuser.mapper.BizUserMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 门户用户管理：分页 / 详情 / 增改删 / 解锁。 */
@Service
@RequiredArgsConstructor
public class BizUserService {

  private final BizUserMapper bizUserMapper;
  private final BizPasswordHistoryMapper bizHistoryMapper;
  private final Sm2PasswordCipher pwdCipher;
  private final PasswordSupport passwordSupport;
  private final AppConfigSupport appConfig;

  /** 创建门户用户：用户名唯一 + 密码策略，置强制改密。 */
  public IdResp create(BizUserCreateReq req) {
    // 1. 校验用户名唯一
    String username = req.getUsername().trim();
    assertUsernameFree(username);
    // 2. 解密并校验密码策略
    String plain = pwdCipher.decryptPassword(req.getPassword());
    passwordSupport.validatePolicy(plain);
    // 3. 落库（强制改密，首次登录引导改密）
    long operator = CurrentUser.userId();
    BizUser user = new BizUser();
    user.setUsername(username);
    user.setPasswordHash(passwordSupport.hash(plain));
    user.setNickname(StrUtil.blankToDefault(req.getNickname(), ""));
    user.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    user.setFailCount(0);
    user.setPasswordChangedAt(LocalDateTime.now());
    user.setMustChangePassword(1);
    user.setCreatedBy(operator);
    user.setUpdatedBy(operator);
    bizUserMapper.insert(user);
    checkBizHistoryAndSave(user.getId(), null, plain);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(user.getId()));
    return resp;
  }

  /** 删除门户用户：清密码历史后删行。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<BizUser> users = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      users.addAll(bizUserMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (users.size() != ids.size()) {
      throw BizException.badRequest("用户不存在");
    }
    // 2. 短事务：清密码历史后删用户
    for (int i = 0; i < ids.size(); i += 500) {
      List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
      bizHistoryMapper.delete(
          new LambdaQueryWrapper<BizPasswordHistory>().in(BizPasswordHistory::getUserId, chunk));
      bizUserMapper.deleteByIds(chunk);
    }
  }

  /** 门户用户详情。 */
  public BizUserItem detail(BizUserDetailQuery query) {
    long id = Numbers.requireLong(query.getId(), "id");
    BizUser user = bizUserMapper.selectById(id);
    if (user == null) {
      throw BizException.badRequest("用户不存在");
    }
    return toItem(user);
  }

  /** 门户用户分页列表。 */
  public PageResult<BizUserItem> page(BizUserPageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<BizUser> wrapper =
        new LambdaQueryWrapper<BizUser>()
            .like(
                StrUtil.isNotBlank(query.getUsername()), BizUser::getUsername, query.getUsername())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                BizUser::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByDesc(BizUser::getId);
    Page<BizUser> result =
        bizUserMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 解锁门户用户：清失败计数与锁定时间。 */
  public void unlock(BizUserUnlockReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    if (bizUserMapper.selectById(id) == null) {
      throw BizException.badRequest("用户不存在");
    }
    // 2. 列级清锁
    BizUser patch = new BizUser();
    patch.setId(id);
    patch.setFailCount(0);
    patch.setLockedUntil(null);
    patch.setUpdatedBy(CurrentUser.userId());
    bizUserMapper.updateById(patch);
  }

  /** 更新门户用户：仅更新传入字段；改密走策略与历史校验并置强制改密。 */
  public void update(BizUserUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    BizUser exist = bizUserMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("用户不存在");
    }
    // 2. 改密：解密 + 策略 + 历史防复用，置强制改密
    String newHash = null;
    if (StrUtil.isNotBlank(req.getPassword())) {
      String plain = pwdCipher.decryptPassword(req.getPassword());
      passwordSupport.validatePolicy(plain);
      checkBizHistoryAndSave(id, exist.getPasswordHash(), plain);
      newHash = passwordSupport.hash(plain);
    }
    // 3. 按需更新
    BizUser patch = new BizUser();
    patch.setId(id);
    patch.setNickname(StrUtil.blankToDefault(req.getNickname(), null));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1));
    patch.setUpdatedBy(CurrentUser.userId());
    bizUserMapper.updateById(patch);
    // 4. 密码单独列级更新（带改密时间与强制改密标记）
    if (newHash != null) {
      LambdaUpdateWrapper<BizUser> update =
          new LambdaUpdateWrapper<BizUser>()
              .eq(BizUser::getId, id)
              .set(BizUser::getPasswordHash, newHash)
              .set(BizUser::getPasswordChangedAt, LocalDateTime.now())
              .set(BizUser::getMustChangePassword, 1)
              .set(BizUser::getUpdatedBy, CurrentUser.userId());
      bizUserMapper.update(null, update);
    }
  }

  /** 门户密码历史防复用（PasswordSupport 仅覆盖系统侧，门户侧在此实现）。 */
  private void checkBizHistoryAndSave(long userId, String oldHash, String newPlain) {
    // 1. 候选哈希：当前密码 + 最近 N 条历史
    List<String> candidates = new ArrayList<>();
    if (StrUtil.isNotBlank(oldHash)) {
      candidates.add(oldHash);
    }
    int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
    if (historyCount > 0) {
      List<BizPasswordHistory> rows =
          bizHistoryMapper.selectList(
              new LambdaQueryWrapper<BizPasswordHistory>()
                  .eq(BizPasswordHistory::getUserId, userId)
                  .orderByDesc(BizPasswordHistory::getId)
                  .last("LIMIT " + historyCount));
      rows.forEach(row -> candidates.add(row.getPasswordHash()));
    }
    // 2. 逐条比对，命中即拒绝
    for (String candidate : candidates) {
      if (passwordSupport.matches(candidate, newPlain)) {
        throw BizException.badRequest("不能复用近期使用过的密码");
      }
    }
    // 3. 落一条历史
    if (historyCount > 0) {
      BizPasswordHistory history = new BizPasswordHistory();
      history.setUserId(userId);
      history.setPasswordHash(passwordSupport.hash(newPlain));
      bizHistoryMapper.insert(history);
    }
  }

  private void assertUsernameFree(String username) {
    BizUser exist =
        bizUserMapper.selectOne(
            new LambdaQueryWrapper<BizUser>().eq(BizUser::getUsername, username));
    if (exist != null) {
      throw BizException.badRequest("用户名已存在");
    }
  }

  private BizUserItem toItem(BizUser user) {
    BizUserItem item = new BizUserItem();
    item.setId(String.valueOf(user.getId()));
    item.setUsername(user.getUsername());
    item.setNickname(user.getNickname());
    item.setStatus(String.valueOf(user.getStatus()));
    item.setFailCount(String.valueOf(user.getFailCount()));
    item.setLockedUntil(DateText.format(user.getLockedUntil()));
    item.setCreatedBy(String.valueOf(user.getCreatedBy()));
    item.setUpdatedBy(String.valueOf(user.getUpdatedBy()));
    item.setCreatedAt(DateText.format(user.getCreatedAt()));
    item.setUpdatedAt(DateText.format(user.getUpdatedAt()));
    return item;
  }
}
