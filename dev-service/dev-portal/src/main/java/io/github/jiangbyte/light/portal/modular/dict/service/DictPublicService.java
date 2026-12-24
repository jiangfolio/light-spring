package io.github.jiangbyte.light.portal.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.core.exception.BizException;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.portal.modular.dict.result.DictByCodeItemResult;
import io.github.jiangbyte.light.portal.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.portal.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.portal.modular.dict.mapper.SysDictMapper;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典-按编码查询：返回某字典类型下启用项，供下拉 / 选项场景使用。
 */
@Service
@RequiredArgsConstructor
public class DictPublicService {

    private final SysDictMapper sysDictMapper;
    /**
     * 按字典编码查询启用项。
     */
    public DictByCodeResult byCode(String dictCode) {
        // 1. 编码必填校验
        if (StrUtil.isBlank(dictCode)) {
            throw BizException.badRequest("dict_code 不能为空");
        }
        // 2. 只取启用状态的字典项（parent_id>0 表示项而非类型行），按 sort 升序稳定输出
        List<SysDict> rows =
                sysDictMapper.selectList(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, dictCode.trim())
                                .eq(SysDict::getStatus, 1)
                                .gt(SysDict::getParentId, 0)
                                .orderByAsc(SysDict::getSort)
                                .orderByAsc(SysDict::getCreatedAt));
        // 3. 拷贝精简选项字段
        List<DictByCodeItemResult> items =
                rows.stream().map(row -> BeanUtil.toBean(row, DictByCodeItemResult.class)).toList();
        DictByCodeResult resp = new DictByCodeResult();
        resp.setItems(items);
        return resp;
    }
}
