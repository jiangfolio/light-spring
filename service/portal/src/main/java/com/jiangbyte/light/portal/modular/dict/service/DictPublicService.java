package com.jiangbyte.light.portal.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.portal.modular.dict.dto.DictByCodeItem;
import com.jiangbyte.light.portal.modular.dict.dto.DictByCodeResp;
import com.jiangbyte.light.portal.modular.dict.entity.SysDict;
import com.jiangbyte.light.portal.modular.dict.mapper.SysDictMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 字典-按编码查询：返回某字典类型下启用项，供下拉 / 选项场景使用。 */
@Service
@RequiredArgsConstructor
public class DictPublicService {

  private final SysDictMapper sysDictMapper;

  /** 按字典编码查询启用项。 */
  public DictByCodeResp byCode(String dictCode) {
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
                .orderByAsc(SysDict::getId));
    // 3. 组装精简选项条目（仅展示所需字段）
    List<DictByCodeItem> items =
        rows.stream()
            .map(
                row -> {
                  DictByCodeItem item = new DictByCodeItem();
                  item.setLabel(row.getLabel());
                  item.setValue(row.getValue());
                  item.setSort(String.valueOf(row.getSort() == null ? 0 : row.getSort()));
                  return item;
                })
            .toList();
    DictByCodeResp resp = new DictByCodeResp();
    resp.setItems(items);
    return resp;
  }
}
