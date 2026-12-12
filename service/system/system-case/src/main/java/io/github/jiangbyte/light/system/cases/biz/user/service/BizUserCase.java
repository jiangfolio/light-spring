package io.github.jiangbyte.light.system.cases.biz.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserCreateReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserDetailQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserItem;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserPageQuery;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUnlockReq;
import io.github.jiangbyte.light.system.api.biz.user.dto.BizUserUpdateReq;
import io.github.jiangbyte.light.system.cases.biz.user.convert.BizUserConvert;
import io.github.jiangbyte.light.system.domain.biz.user.adapter.repository.IBizUserRepository;
import io.github.jiangbyte.light.system.domain.biz.user.model.entity.BizUserEntity;
import io.github.jiangbyte.light.system.domain.biz.user.service.IBizUserService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 门户用户应用服务：用例编排、事务边界、DTO↔Entity。
 */
@Service
@RequiredArgsConstructor
public class BizUserCase implements IBizUserCase {

    private final IBizUserService domainService;
    private final IBizUserRepository repository;
    private final IPasswordPort passwordPort;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;
    private final BizUserConvert convert;

    /**
     * 创建门户用户：用户名唯一 + 密码策略，置强制改密。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public IdResp create(BizUserCreateReq req) {
        // 1. 校验用户名格式与唯一
        String username = req.getUsername().trim();
        domainService.validateUsername(username);
        domainService.assertUsernameFree(username);
        // 2. 解密并校验密码策略
        String plain = passwordPort.decrypt(req.getPassword());
        domainService.validatePolicy(plain);
        // 3. 落库（强制改密，首次登录引导改密）
        long operator = currentUser.userId();
        BizUserEntity user = new BizUserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordPort.hash(plain));
        user.setNickname(StrUtil.blankToDefault(req.getNickname(), ""));
        user.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        user.setFailCount(0);
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(1);
        user.setCreatedBy(operator);
        user.setUpdatedBy(operator);
        long id = repository.save(user);
        audit.setSummary("创建门户用户「" + username + "」");
        return IdResp.of(id);
    }

    /**
     * 删除门户用户：清密码历史后删行。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 去重 + 上限 100 并校验存在性
        List<Long> ids = IdUtil.parseIds(req.getIds(), Integer.MAX_VALUE);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        List<BizUserEntity> users = repository.findByIds(ids);
        if (users.size() != ids.size()) {
            throw BizException.of(404, "用户不存在");
        }
        // 2. 清密码历史后删用户
        repository.deletePasswordHistoryByUserIds(ids);
        repository.deleteByIds(ids);
        audit.setSummary("删除门户用户 " + ids.size() + " 个");
    }

    /**
     * 门户用户详情。
     */
    @Override
    public BizUserItem detail(BizUserDetailQuery query) {
        long id = IdUtil.requireLong(query.getId(), "id");
        BizUserEntity user = repository.findById(id);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        return convert.toItem(user);
    }

    /**
     * 门户用户分页列表。
     */
    @Override
    public PageResult<BizUserItem> page(BizUserPageQuery query) {
        // 1. 解析分页参数
        PageQuery.ResolvedPage page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 解析过滤条件
        Integer status =
                StrUtil.isBlank(query.getStatus()) ? null : IdUtil.toInt(query.getStatus(), "status", 1);
        PageResult<BizUserEntity> result =
                repository.page(page.page(), page.pageSize(), query.getUsername(), status);
        return PageResult.of(
                result.getItems().stream().map(convert::toItem).toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 解锁门户用户：清失败计数与锁定时间。
     */
    @Override
    public void unlock(BizUserUnlockReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        BizUserEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 2. 列级清锁
        repository.unlock(id, currentUser.userId());
        audit.setSummary("解锁门户用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 更新门户用户：仅更新传入字段；改密走策略与历史；状态流转带锁定副作用。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BizUserUpdateReq req) {
        // 1. 存在性校验
        long id = IdUtil.requireLong(req.getId(), "id");
        BizUserEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        long operator = currentUser.userId();
        // 2. 改密：解密 + 策略 + 历史防复用，置强制改密
        String newHash = null;
        if (StrUtil.isNotBlank(req.getPassword())) {
            String plain = passwordPort.decrypt(req.getPassword());
            domainService.validatePolicy(plain);
            domainService.checkAndRecordPasswordHistory(id, exist.getPasswordHash(), plain);
            newHash = passwordPort.hash(plain);
        }
        // 3. 主体字段更新（启用时清失败计数与锁定）
        Integer newStatus =
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1);
        String nickname = req.getNickname() == null ? null : StrUtil.trimToEmpty(req.getNickname());
        repository.updateProfile(id, nickname, newStatus, operator);
        // 4. 密码单独列级更新（清锁 + 强制改密）
        if (newHash != null) {
            repository.updatePassword(id, newHash, operator);
        }
        audit.setSummary("更新门户用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }
}
