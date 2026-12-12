package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.portal.domain.dict.adapter.repository.IDictRepository;
import io.github.jiangbyte.light.portal.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.DictPoConvert;
import io.github.jiangbyte.light.portal.infrastructure.dao.dict.SysDictMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.dict.po.SysDict;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 字典仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class DictRepository implements IDictRepository {

    private final SysDictMapper mapper;
    private final DictPoConvert convert;

    @Override
    public List<DictEntity> listEnabledItemsByCode(String dictCode) {
        return mapper
                .selectList(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, dictCode)
                                .eq(SysDict::getStatus, 1)
                                .gt(SysDict::getParentId, 0)
                                .orderByAsc(SysDict::getSort)
                                .orderByAsc(SysDict::getCreatedAt))
                .stream()
                .map(convert::toEntity)
                .toList();
    }
}
