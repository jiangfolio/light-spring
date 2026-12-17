package io.github.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.modular.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictByCodeItemResult;
import io.github.jiangbyte.light.system.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典选项：按编码取启用项（下拉 / 枚举选项场景）。
 */
@Service
@RequiredArgsConstructor
public class DictCodeService {

    private final SysDictMapper dictMapper;

    /**
     * 按字典编码取启用项列表。
     */
    public DictByCodeResult byCode(DictByCodeParam query) {
        // 1. 入参校验
        if (StrUtil.isBlank(query.getDict_code())) {
            throw BizException.badRequest("dict_code 不能为空");
        }
        String code = query.getDict_code().trim();
        // 2. 直接按 dict_code 取启用项（parent_id>0 表示项行），不强制存在类型行（对齐 gozero）
        List<SysDict> items =
                dictMapper.selectList(
                        new LambdaQueryWrapper<SysDict>()
                                .eq(SysDict::getDictCode, code)
                                .gt(SysDict::getParentId, 0)
                                .eq(SysDict::getStatus, 1)
                                .orderByAsc(SysDict::getSort)
                                .orderByAsc(SysDict::getCreatedAt));
        DictByCodeResult resp = new DictByCodeResult();
        // 4. 组装精简字段
        resp.setItems(
                items.stream()
                        .map(
                                row -> {
                                    DictByCodeItemResult item = new DictByCodeItemResult();
                                    item.setLabel(row.getLabel());
                                    item.setValue(row.getValue());
                                    item.setSort(row.getSort());
                                    return item;
                                })
                        .toList());
        return resp;
    }
}
