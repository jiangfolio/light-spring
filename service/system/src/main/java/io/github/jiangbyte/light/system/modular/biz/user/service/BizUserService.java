package io.github.jiangbyte.light.system.modular.biz.user.service;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.support.AppConfigSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserCreateParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserDetailParam;
import io.github.jiangbyte.light.system.modular.biz.user.result.BizUserResult;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserPageParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserUnlockParam;
import io.github.jiangbyte.light.system.modular.biz.user.param.BizUserUpdateParam;
import io.github.jiangbyte.light.system.modular.biz.user.entity.BizPasswordHistory;
import io.github.jiangbyte.light.system.modular.biz.user.entity.BizUser;
import io.github.jiangbyte.light.system.modular.biz.user.mapper.BizPasswordHistoryMapper;
import io.github.jiangbyte.light.system.modular.biz.user.mapper.BizUserMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 门户用户管理：分页 / 详情 / 增改删 / 解锁。
 */
@Service
@RequiredArgsConstructor
public class BizUserService {

    /**
     * 用户名规则：3~32 位字母数字下划线（对齐 gozero ValidateUsername）。
     */
    private static final Pattern USERNAME_RE = Pattern.compile("^[a-zA-Z0-9_]{3,32}$");

    private final BizUserMapper bizUserMapper;
    private final BizPasswordHistoryMapper bizHistoryMapper;
    private final Sm2PasswordCipher pwdCipher;
    private final PasswordSupport passwordSupport;
    private final AppConfigSupport appConfig;

    /**
     * 创建门户用户：用户名唯一 + 密码策略，置强制改密。
     */
    public void create(BizUserCreateParam req) {
        // 1. 校验用户名格式与唯一
        String username = req.getUsername().trim();
        if (!USERNAME_RE.matcher(username).matches()) {
            throw BizException.badRequest("用户名仅支持字母、数字和下划线，长度 3～32");
        }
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
        user.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        user.setFailCount(0);
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(1);
        user.setCreatedBy(operator);
        user.setUpdatedBy(operator);
        bizUserMapper.insert(user);
        checkBizHistoryAndSave(user.getId(), null, plain);
        AuditSummary.set("创建门户用户「" + username + "」");
    }

    /**
     * 删除门户用户：清密码历史后删行。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsParam req) {
        // 1. 去重 + 上限 100 并校验存在性
        List<Long> ids = req.getIds();
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        List<BizUser> users = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            users.addAll(bizUserMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (users.size() != ids.size()) {
            throw BizException.of(404, "用户不存在");
        }
        // 2. 短事务：清密码历史后删用户
        for (int i = 0; i < ids.size(); i += 500) {
            List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
            bizHistoryMapper.delete(
                    new LambdaQueryWrapper<BizPasswordHistory>().in(BizPasswordHistory::getUserId, chunk));
            bizUserMapper.deleteByIds(chunk);
        }
        AuditSummary.set("删除门户用户 " + ids.size() + " 个");
    }

    /**
     * 门户用户详情。
     */
    public BizUserResult detail(BizUserDetailParam query) {
        long id = query.getId();
        BizUser user = bizUserMapper.selectById(id);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        return BeanUtil.toBean(user, BizUserResult.class);
    }

    /**
     * 门户用户分页列表。
     */
    public PageResult<BizUserResult> page(BizUserPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        LambdaQueryWrapper<BizUser> wrapper =
                new LambdaQueryWrapper<BizUser>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()), BizUser::getUsername, query.getUsername())
                        .eq(
                                query.getStatus() != null,
                                BizUser::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByDesc(BizUser::getCreatedAt);
        Page<BizUser> result =
                bizUserMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(row -> BeanUtil.toBean(row, BizUserResult.class)).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 解锁门户用户：清失败计数与锁定时间（显式置 NULL）。
     */
    public void unlock(BizUserUnlockParam req) {
        // 1. 存在性校验
        long id = req.getId();
        BizUser exist = bizUserMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 2. 列级清锁（LambdaUpdateWrapper 可显式写 NULL）
        bizUserMapper.update(
                null,
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, id)
                        .set(BizUser::getFailCount, 0)
                        .set(BizUser::getLockedUntil, null)
                        .set(BizUser::getUpdatedBy, CurrentUser.userId())
                        .set(BizUser::getUpdatedAt, LocalDateTime.now()));
        AuditSummary.set("解锁门户用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 更新门户用户：仅更新传入字段；改密走策略与历史；状态流转带锁定副作用。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(BizUserUpdateParam req) {
        // 1. 存在性校验
        long id = req.getId();
        BizUser exist = bizUserMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        long operator = CurrentUser.userId();
        // 2. 改密：解密 + 策略 + 历史防复用，置强制改密
        String newHash = null;
        if (StrUtil.isNotBlank(req.getPassword())) {
            String plain = pwdCipher.decryptPassword(req.getPassword());
            passwordSupport.validatePolicy(plain);
            checkBizHistoryAndSave(id, exist.getPasswordHash(), plain);
            newHash = passwordSupport.hash(plain);
        }
        // 3. 主体字段更新（启用时清失败计数与锁定）
        Integer newStatus =
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus());
        LambdaUpdateWrapper<BizUser> update =
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, id)
                        .set(BizUser::getUpdatedBy, operator)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now());
        if (req.getNickname() != null) {
            update.set(BizUser::getNickname, StrUtil.trimToEmpty(req.getNickname()));
        }
        if (newStatus != null) {
            update.set(BizUser::getStatus, newStatus);
            if (newStatus == 1) {
                update.set(BizUser::getFailCount, 0).set(BizUser::getLockedUntil, null);
            } else {
                // 停用递增认证代际，使门户端旧 token 失效（跨服务吊销）
                update.set(BizUser::getAuthVersion, nextAuthVersion(exist.getAuthVersion()));
            }
        }
        bizUserMapper.update(null, update);
        // 4. 密码单独列级更新（清锁 + 强制改密）
        if (newHash != null) {
            // 读最新代际再写入 next（主体更新可能已抬过一代）
            BizUser current = bizUserMapper.selectById(id);
            if (current != null) {
                bizUserMapper.update(
                        null,
                        new LambdaUpdateWrapper<BizUser>()
                                .eq(BizUser::getId, id)
                                .set(
                                        BizUser::getAuthVersion,
                                        nextAuthVersion(current.getAuthVersion()))
                                .set(BizUser::getPasswordHash, newHash)
                                .set(BizUser::getPasswordChangedAt, LocalDateTime.now())
                                .set(BizUser::getMustChangePassword, 1)
                                .set(BizUser::getFailCount, 0)
                                .set(BizUser::getLockedUntil, null)
                                .set(BizUser::getUpdatedBy, operator)
                                .set(BizUser::getUpdatedAt, LocalDateTime.now()));
            }
        }
        AuditSummary.set("更新门户用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 门户密码历史防复用（PasswordSupport 仅覆盖系统侧，门户侧在此实现）。
     */
    private void checkBizHistoryAndSave(long userId, String oldHash, String newPlain) {
        // 1. 候选哈希：当前密码 + 最近 N 条历史
        List<String> candidates = new ArrayList<>();
        if (StrUtil.isNotBlank(oldHash)) {
            candidates.add(oldHash);
        }
        int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
        if (historyCount > 0) {
            List<BizPasswordHistory> rows =
                    bizHistoryMapper
                            .selectPage(
                                    new Page<>(1, historyCount, false),
                                    new LambdaQueryWrapper<BizPasswordHistory>()
                                            .eq(BizPasswordHistory::getUserId, userId)
                                            .orderByDesc(BizPasswordHistory::getId))
                            .getRecords();
            rows.forEach(row -> candidates.add(row.getPasswordHash()));
        }
        // 2. 逐条比对，命中即拒绝
        for (String candidate : candidates) {
            if (passwordSupport.matches(candidate, newPlain)) {
                throw BizException.badRequest("不能复用近期使用过的密码");
            }
        }
        // 3. 落一条历史：记录被替换的「旧」哈希（对齐 gozero），无旧密码时不写
        if (historyCount > 0 && StrUtil.isNotBlank(oldHash)) {
            BizPasswordHistory history = new BizPasswordHistory();
            history.setUserId(userId);
            history.setPasswordHash(oldHash);
            bizHistoryMapper.insert(history);
            trimHistory(userId, historyCount);
        }
    }

    /**
     * 裁剪门户历史到最近 keep 条（对齐 gozero TrimPasswordHistory）。
     */
    private void trimHistory(long userId, int keep) {
        List<BizPasswordHistory> newest =
                bizHistoryMapper
                        .selectPage(
                                new Page<>(1, keep, false),
                                new LambdaQueryWrapper<BizPasswordHistory>()
                                        .select(BizPasswordHistory::getId)
                                        .eq(BizPasswordHistory::getUserId, userId)
                                        .orderByDesc(BizPasswordHistory::getId))
                        .getRecords();
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(BizPasswordHistory::getId).toList();
        bizHistoryMapper.delete(
                new LambdaQueryWrapper<BizPasswordHistory>()
                        .eq(BizPasswordHistory::getUserId, userId)
                        .notIn(BizPasswordHistory::getId, keepIds));
    }

    private void assertUsernameFree(String username) {
        BizUser exist =
                bizUserMapper.selectOne(
                        new LambdaQueryWrapper<BizUser>().eq(BizUser::getUsername, username));
        if (exist != null) {
            throw BizException.badRequest("用户名已存在");
        }
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
