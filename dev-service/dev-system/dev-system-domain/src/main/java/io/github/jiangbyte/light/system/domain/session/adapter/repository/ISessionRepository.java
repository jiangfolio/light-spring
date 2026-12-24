package io.github.jiangbyte.light.system.domain.session.adapter.repository;

import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;

import java.util.List;
import java.util.Map;

/**
 * 会话管理仓储端口：只暴露会话管理所需的只读用户数据。
 */
public interface ISessionRepository {

    /** 按 ID 查用户只读视图；不存在返回 {@code null}。 */
    SessionUserEntity findById(long id);

    /** 按用户 ID 批量取组织归属（user_id → org_id，无组织记 0，分片查询）。 */
    Map<Long, Long> findOrgIdsByIds(List<Long> userIds);
}
