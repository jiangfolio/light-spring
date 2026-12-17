package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.model.entity.AuditOutboxEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.SysAuditOutboxMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.SysLoginLogMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.SysOperLogMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysAuditOutbox;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysLoginLog;
import io.github.jiangbyte.light.system.infrastructure.dao.audit.po.SysOperLog;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 审计仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class AuditRepository implements IAuditRepository {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_PROCESSING = 1;

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperLogMapper operLogMapper;
    private final SysAuditOutboxMapper outboxMapper;

    @Override
    public PageResult<LoginLogEntity> pageLogin(
            long page, long pageSize, String username, String result) {
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .like(StrUtil.isNotBlank(username), SysLoginLog::getUsername, username)
                        .eq(StrUtil.isNotBlank(result), SysLoginLog::getResult, result)
                        .orderByDesc(SysLoginLog::getId);
        return pageLogin(wrapper, page, pageSize);
    }

    @Override
    public PageResult<LoginLogEntity> pageLoginByUser(
            long page, long pageSize, long userId, String result) {
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .eq(SysLoginLog::getUserId, userId)
                        .eq(StrUtil.isNotBlank(result), SysLoginLog::getResult, result)
                        .orderByDesc(SysLoginLog::getId);
        return pageLogin(wrapper, page, pageSize);
    }

    @Override
    public PageResult<OperLogEntity> pageOper(
            long page, long pageSize, String username, String module, String result) {
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .like(StrUtil.isNotBlank(username), SysOperLog::getUsername, username)
                        .eq(StrUtil.isNotBlank(module), SysOperLog::getModule, module)
                        .eq(StrUtil.isNotBlank(result), SysOperLog::getResult, result)
                        .orderByDesc(SysOperLog::getId);
        return pageOper(wrapper, page, pageSize);
    }

    @Override
    public PageResult<OperLogEntity> pageOperByUser(
            long page, long pageSize, long userId, String module, String result) {
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .eq(SysOperLog::getUserId, userId)
                        .eq(StrUtil.isNotBlank(module), SysOperLog::getModule, module)
                        .eq(StrUtil.isNotBlank(result), SysOperLog::getResult, result)
                        .orderByDesc(SysOperLog::getId);
        return pageOper(wrapper, page, pageSize);
    }

    @Override
    public List<LoginLogEntity> exportLogin(
            String username, String result, LocalDateTime begin, LocalDateTime end, int limit) {
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .like(StrUtil.isNotBlank(username), SysLoginLog::getUsername, username)
                        .eq(StrUtil.isNotBlank(result), SysLoginLog::getResult, result)
                        .ge(SysLoginLog::getCreatedAt, begin)
                        .lt(SysLoginLog::getCreatedAt, end)
                        .orderByDesc(SysLoginLog::getId);
        return loginLogMapper.selectPage(new Page<>(1, limit, false), wrapper).getRecords().stream()
                .map(po -> BeanUtil.toBean(po, LoginLogEntity.class))
                .toList();
    }

    @Override
    public List<OperLogEntity> exportOper(
            String username,
            String module,
            String result,
            LocalDateTime begin,
            LocalDateTime end,
            int limit) {
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .like(StrUtil.isNotBlank(username), SysOperLog::getUsername, username)
                        .eq(StrUtil.isNotBlank(module), SysOperLog::getModule, module)
                        .eq(StrUtil.isNotBlank(result), SysOperLog::getResult, result)
                        .ge(SysOperLog::getCreatedAt, begin)
                        .lt(SysOperLog::getCreatedAt, end)
                        .orderByDesc(SysOperLog::getId);
        return operLogMapper.selectPage(new Page<>(1, limit, false), wrapper).getRecords().stream()
                .map(po -> BeanUtil.toBean(po, OperLogEntity.class))
                .toList();
    }

    @Override
    public List<LoginLogEntity> recentLoginLogs(int limit) {
        return loginLogMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysLoginLog>().orderByDesc(SysLoginLog::getId))
                .getRecords()
                .stream()
                .map(po -> BeanUtil.toBean(po, LoginLogEntity.class))
                .toList();
    }

    @Override
    public List<OperLogEntity> recentOperLogs(int limit) {
        return operLogMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysOperLog>().orderByDesc(SysOperLog::getId))
                .getRecords()
                .stream()
                .map(po -> BeanUtil.toBean(po, OperLogEntity.class))
                .toList();
    }

    @Override
    public List<AuditOutboxEntity> findPendingOutbox(int limit) {
        return outboxMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysAuditOutbox>()
                                .eq(SysAuditOutbox::getStatus, STATUS_PENDING)
                                .orderByAsc(SysAuditOutbox::getId))
                .getRecords()
                .stream()
                .map(po -> BeanUtil.toBean(po, AuditOutboxEntity.class))
                .toList();
    }

    @Override
    public void markOutboxProcessing(long id, int attempts, LocalDateTime lockedUntil) {
        outboxMapper.update(
                null,
                new LambdaUpdateWrapper<SysAuditOutbox>()
                        .eq(SysAuditOutbox::getId, id)
                        .set(SysAuditOutbox::getAttempts, attempts)
                        .set(SysAuditOutbox::getLockedUntil, lockedUntil)
                        .set(SysAuditOutbox::getStatus, STATUS_PROCESSING)
                        .set(SysAuditOutbox::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    public void deleteOutbox(long id) {
        outboxMapper.deleteById(id);
    }

    private PageResult<LoginLogEntity> pageLogin(
            LambdaQueryWrapper<SysLoginLog> wrapper, long page, long pageSize) {
        Page<SysLoginLog> result = loginLogMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, LoginLogEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    private PageResult<OperLogEntity> pageOper(
            LambdaQueryWrapper<SysOperLog> wrapper, long page, long pageSize) {
        Page<SysOperLog> result = operLogMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, OperLogEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }
}
