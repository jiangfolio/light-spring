package com.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictDetailQuery;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictInfo;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemCreateReq;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemPageQuery;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemUpdateReq;
import com.jiangbyte.light.system.modular.dict.entity.SysDict;
import com.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 字典项管理（parent_id 指向类型行，dict_code 冗余父编码）。 */
@Service
@RequiredArgsConstructor
public class DictItemService {

  private final SysDictMapper dictMapper;
  private final DictTypeService dictTypeService;

  /** 创建字典项：父类型存在 + 同编码下取值唯一。 */
  public IdResp create(DictItemCreateReq req) {
    // 1. 校验父类型存在
    long parentId = Numbers.requireLong(req.getParentId(), "parent_id");
    SysDict type = dictMapper.selectById(parentId);
    if (type == null || type.getParentId() != 0) {
      throw BizException.badRequest("字典类型不存在");
    }
    // 2. 同编码下取值唯一（uk_sys_dict_code_value 兜底）
    String value = req.getValue().trim();
    assertValueFree(type.getDictCode(), value, null);
    // 3. 落库（dict_code 冗余父编码）
    SysDict item = new SysDict();
    item.setParentId(parentId);
    item.setDictCode(type.getDictCode());
    item.setLabel(req.getLabel().trim());
    item.setValue(value);
    item.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    item.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    item.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
    item.setCreatedBy(CurrentUser.userId());
    item.setUpdatedBy(CurrentUser.userId());
    dictMapper.insert(item);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(item.getId()));
    return resp;
  }

  /** 删除字典项。 */
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性（必须是项行）
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<SysDict> items = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      items.addAll(dictMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (items.size() != ids.size()) {
      throw BizException.badRequest("字典不存在");
    }
    // 2. 分批删除
    for (int i = 0; i < ids.size(); i += 500) {
      dictMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
    }
  }

  /** 字典项详情。 */
  public DictInfo detail(DictDetailQuery query) {
    long id = Numbers.requireLong(query.getId(), "id");
    SysDict item = dictMapper.selectById(id);
    if (item == null) {
      throw BizException.badRequest("字典不存在");
    }
    return dictTypeService.toInfo(item);
  }

  /** 字典项分页列表（parent_id 必传）。 */
  public PageResult<DictInfo> page(DictItemPageQuery query) {
    // 1. parent_id 必填校验
    if (StrUtil.isBlank(query.getParent_id())) {
      throw BizException.badRequest("parent_id 不能为空");
    }
    long parentId = Numbers.requireLong(query.getParent_id(), "parent_id");
    // 2. 解析分页参数并组装过滤条件
    var page = Pages.of(query.getPage(), query.getPage_size());
    LambdaQueryWrapper<SysDict> wrapper =
        new LambdaQueryWrapper<SysDict>()
            .eq(SysDict::getParentId, parentId)
            .like(StrUtil.isNotBlank(query.getLabel()), SysDict::getLabel, query.getLabel())
            .eq(StrUtil.isNotBlank(query.getValue()), SysDict::getValue, query.getValue())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysDict::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysDict::getSort)
            .orderByDesc(SysDict::getId);
    Page<SysDict> result = dictMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(dictTypeService::toInfo).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 更新字典项：改取值时校验同编码唯一。 */
  public void update(DictItemUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    SysDict exist = dictMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("字典不存在");
    }
    // 2. 取值变更时校验唯一
    if (StrUtil.isNotBlank(req.getValue()) && !exist.getValue().equals(req.getValue().trim())) {
      assertValueFree(exist.getDictCode(), req.getValue().trim(), id);
    }
    // 3. 按需更新
    SysDict patch = new SysDict();
    patch.setId(id);
    patch.setLabel(StrUtil.blankToDefault(req.getLabel(), null));
    patch.setValue(StrUtil.blankToDefault(req.getValue(), null));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1));
    patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
    patch.setUpdatedBy(CurrentUser.userId());
    dictMapper.updateById(patch);
  }

  private void assertValueFree(String dictCode, String value, Long selfId) {
    SysDict exist =
        dictMapper.selectOne(
            new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, dictCode)
                .eq(SysDict::getValue, value));
    if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
      throw BizException.badRequest("字典取值已存在");
    }
  }
}
