package io.github.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictByCodeItem;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictByCodeQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictByCodeResp;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 字典选项：按编码取启用项（下拉 / 枚举选项场景）。 */
@Service
@RequiredArgsConstructor
public class DictCodeService {

  private final SysDictMapper dictMapper;

  /** 按字典编码取启用项列表。 */
  public DictByCodeResp byCode(DictByCodeQuery query) {
    // 1. 入参校验
    if (StrUtil.isBlank(query.getDict_code())) {
      throw BizException.badRequest("dict_code 不能为空");
    }
    String code = query.getDict_code().trim();
    // 2. 定位字典类型（parent_id=0）；不存在返回空列表（对齐 gozero，弱鉴权只读）
    SysDict type =
        dictMapper.selectOne(
            new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, code)
                .eq(SysDict::getParentId, 0));
    DictByCodeResp resp = new DictByCodeResp();
    if (type == null) {
      resp.setItems(List.of());
      return resp;
    }
    // 3. 取该类型下启用项（按 sort 升序）
    List<SysDict> items =
        dictMapper.selectList(
            new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getParentId, type.getId())
                .eq(SysDict::getStatus, 1)
                .orderByAsc(SysDict::getSort)
                .orderByAsc(SysDict::getId));
    // 4. 组装精简字段
    resp.setItems(
        items.stream()
            .map(
                row -> {
                  DictByCodeItem item = new DictByCodeItem();
                  item.setLabel(row.getLabel());
                  item.setValue(row.getValue());
                  item.setSort(String.valueOf(row.getSort()));
                  return item;
                })
            .toList());
    return resp;
  }
}
