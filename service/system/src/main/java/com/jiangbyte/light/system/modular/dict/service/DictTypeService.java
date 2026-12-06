package com.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictDetailQuery;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictInfo;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypeCreateReq;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypePageQuery;
import com.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypeUpdateReq;
import com.jiangbyte.light.system.modular.dict.entity.SysDict;
import com.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 字典类型管理（parent_id=0 的行；项见 DictItemService）。 */
@Service
@RequiredArgsConstructor
public class DictTypeService {

  private final SysDictMapper dictMapper;

  /** 创建字典类型：编码唯一，值固定空串。 */
  public IdResp create(DictTypeCreateReq req) {
    // 1. 校验编码未被其他类型占用
    String code = req.getDictCode().trim();
    assertCodeFree(code, null);
    // 2. 落库（类型行 value 固定空串）
    SysDict type = new SysDict();
    type.setParentId(0L);
    type.setDictCode(code);
    type.setLabel(req.getLabel().trim());
    type.setValue("");
    type.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    type.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    type.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
    type.setCreatedBy(CurrentUser.userId());
    type.setUpdatedBy(CurrentUser.userId());
    dictMapper.insert(type);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(type.getId()));
    return resp;
  }

  /** 删除字典类型：级联删除其下字典项。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性（必须是类型行）
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<SysDict> types = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      types.addAll(dictMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (types.size() != ids.size()) {
      throw BizException.badRequest("字典不存在");
    }
    // 2. 级联删除类型及其全部字典项
    for (int i = 0; i < ids.size(); i += 500) {
      List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
      dictMapper.delete(new LambdaQueryWrapper<SysDict>().in(SysDict::getParentId, chunk));
      dictMapper.deleteByIds(chunk);
    }
  }

  /** 字典类型详情。 */
  public DictInfo detail(DictDetailQuery query) {
    long id = Numbers.requireLong(query.getId(), "id");
    SysDict type = dictMapper.selectById(id);
    if (type == null) {
      throw BizException.badRequest("字典不存在");
    }
    return toInfo(type);
  }

  /** 字典类型分页列表。 */
  public PageResult<DictInfo> page(DictTypePageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件（仅类型行）
    LambdaQueryWrapper<SysDict> wrapper =
        new LambdaQueryWrapper<SysDict>()
            .eq(SysDict::getParentId, 0)
            .like(
                StrUtil.isNotBlank(query.getDict_code()),
                SysDict::getDictCode,
                query.getDict_code())
            .like(StrUtil.isNotBlank(query.getLabel()), SysDict::getLabel, query.getLabel())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysDict::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByDesc(SysDict::getId);
    Page<SysDict> result = dictMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toInfo).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 更新字典类型：编码不可改；仅更新名称 / 排序 / 状态 / 备注。 */
  public void update(DictTypeUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    if (dictMapper.selectById(id) == null) {
      throw BizException.badRequest("字典不存在");
    }
    // 2. 按需更新
    SysDict patch = new SysDict();
    patch.setId(id);
    patch.setLabel(StrUtil.blankToDefault(req.getLabel(), null));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1));
    patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
    patch.setUpdatedBy(CurrentUser.userId());
    dictMapper.updateById(patch);
  }

  private void assertCodeFree(String code, Long selfId) {
    SysDict exist =
        dictMapper.selectOne(
            new LambdaQueryWrapper<SysDict>()
                .eq(SysDict::getDictCode, code)
                .eq(SysDict::getParentId, 0));
    if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
      throw BizException.badRequest("字典编码已存在");
    }
  }

  /** SysDict → DictInfo 行转换（类型与项共用，dict.item 复用）。 */
  public DictInfo toInfo(SysDict row) {
    DictInfo info = new DictInfo();
    info.setId(String.valueOf(row.getId()));
    info.setParentId(String.valueOf(row.getParentId()));
    info.setDictCode(row.getDictCode());
    info.setLabel(row.getLabel());
    info.setValue(row.getValue());
    info.setSort(String.valueOf(row.getSort()));
    info.setStatus(String.valueOf(row.getStatus()));
    info.setRemark(row.getRemark());
    info.setCreatedBy(String.valueOf(row.getCreatedBy()));
    info.setUpdatedBy(String.valueOf(row.getUpdatedBy()));
    info.setCreatedAt(DateText.format(row.getCreatedAt()));
    info.setUpdatedAt(DateText.format(row.getUpdatedAt()));
    return info;
  }
}
