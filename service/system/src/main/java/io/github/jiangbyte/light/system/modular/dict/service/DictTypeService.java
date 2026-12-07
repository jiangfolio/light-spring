package io.github.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.system.modular.dict.convert.DictConvert;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictDetailQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictInfo;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypeCreateReq;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypePageQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictTypeUpdateReq;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;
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
  private final DictConvert dictConvert;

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
    type.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
    type.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
    type.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
    type.setCreatedBy(CurrentUser.userId());
    type.setUpdatedBy(CurrentUser.userId());
    dictMapper.insert(type);
    return IdResp.of(type.getId());
  }

  /** 删除字典类型：级联删除其下字典项。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性（必须是类型行）
    List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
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
    long id = IdUtil.requireLong(query.getId(), "id");
    SysDict type = dictMapper.selectById(id);
    if (type == null) {
      throw BizException.badRequest("字典不存在");
    }
    return dictConvert.toInfo(type);
  }

  /** 字典类型分页列表。 */
  public PageResult<DictInfo> page(DictTypePageQuery query) {
    // 1. 解析分页参数
    var page = PageQuery.of(query.getPage(), query.getPage_size());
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
                IdUtil.toInt(query.getStatus(), "status", 1))
            .orderByDesc(SysDict::getId);
    Page<SysDict> result = dictMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(dictConvert::toInfo).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 更新字典类型：编码不可改；仅更新名称 / 排序 / 状态 / 备注。 */
  public void update(DictTypeUpdateReq req) {
    // 1. 存在性校验
    long id = IdUtil.requireLong(req.getId(), "id");
    if (dictMapper.selectById(id) == null) {
      throw BizException.badRequest("字典不存在");
    }
    // 2. 按需更新
    SysDict patch = new SysDict();
    patch.setId(id);
    patch.setLabel(StrUtil.blankToDefault(req.getLabel(), null));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1));
    patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
    patch.setUpdatedBy(CurrentUser.userId());
    dictMapper.updateById(patch);
  }

  /** SysDict → DictInfo 行转换（类型与项共用，dict.item 复用）。 */
  public DictInfo toInfo(SysDict row) {
    return dictConvert.toInfo(row);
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
}
