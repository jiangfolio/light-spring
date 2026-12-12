package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.system.domain.session.adapter.repository.ISessionRepository;
import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;
import io.github.jiangbyte.light.system.infrastructure.convert.SessionPoConvert;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 会话管理仓储实现：MyBatis-Plus 只读查询 + PO→领域视图转换。
 */
@Repository
@RequiredArgsConstructor
public class SessionRepository implements ISessionRepository {

    private static final int CHUNK = 500;

    private final SysUserMapper userMapper;
    private final SessionPoConvert convert;

    @Override
    public SessionUserEntity findById(long id) {
        SysUser po = userMapper.selectById(id);
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public Map<Long, Long> findOrgIdsByIds(List<Long> userIds) {
        Map<Long, Long> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        List<Long> distinct = new ArrayList<>(new HashSet<>(userIds));
        for (int i = 0; i < distinct.size(); i += CHUNK) {
            userMapper
                    .selectList(
                            new LambdaQueryWrapper<SysUser>()
                                    .select(SysUser::getId, SysUser::getOrgId)
                                    .in(
                                            SysUser::getId,
                                            distinct.subList(i, Math.min(i + CHUNK, distinct.size()))))
                    .forEach(u -> result.put(u.getId(), u.getOrgId() == null ? 0L : u.getOrgId()));
        }
        return result;
    }
}
