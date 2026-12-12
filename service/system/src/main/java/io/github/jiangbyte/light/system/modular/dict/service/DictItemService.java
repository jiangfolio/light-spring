package io.github.jiangbyte.light.system.modular.dict.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.modular.dict.convert.DictConvert;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDetailQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.modular.dict.dto.DictItemCreateReq;
import io.github.jiangbyte.light.system.modular.dict.dto.DictItemPageQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictItemUpdateReq;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 字典项管理（parent_id 指向类型行，dict_code 冗余父编码）。
 */
@Service
@RequiredArgsConstructor
public class DictItemService {

    private final SysDictMapper dictMapper;
    private final DictConvert dictConvert;

    /**
     * 创建字典项：父类型存在 + 同编码下取值唯一。
     */
    public IdResp create(DictItemCreateReq req) {
        // 1. 校验父类型存在（必须是类型行）
        long parentId = IdUtil.requireLong(req.getParentId(), "parent_id");
        SysDict type = dictMapper.selectById(parentId);
        if (type == null || type.getParentId() == null || type.getParentId() != 0) {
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
        item.setSort(IdUtil.toInt(req.getSort(), "sort", 0));
        item.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        item.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        item.setCreatedBy(CurrentUser.userId());
        item.setUpdatedBy(CurrentUser.userId());
        dictMapper.insert(item);
        AuditSummary.set("创建字典项「" + (StrUtil.isBlank(item.getLabel()) ? value : item.getLabel()) + "」");
        return IdResp.of(item.getId());
    }

    /**
     * 删除字典项：目标必须是项行（parent_id!=0）；去重上限 100。
     */
    public void delete(IdsReq req) {
        // 1. 去重 + 上限校验
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(IdUtil.parseIds(req.getIds(), Integer.MAX_VALUE)));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 校验存在且均为项行
        List<SysDict> items = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            items.addAll(dictMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (items.size() != ids.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (SysDict item : items) {
            if (item.getParentId() == null || item.getParentId() == 0) {
                throw BizException.badRequest("目标不是字典项");
            }
        }
        // 3. 分批删除
        for (int i = 0; i < ids.size(); i += 500) {
            dictMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
        }
        AuditSummary.set("删除字典项");
    }

    /**
     * 字典项详情（类型行按不存在处理）。
     */
    public DictInfo detail(DictDetailQuery query) {
        long id = IdUtil.requireLong(query.getId(), "id");
        SysDict item = dictMapper.selectById(id);
        if (item == null || item.getParentId() == null || item.getParentId() == 0) {
            throw BizException.of(404, "字典不存在");
        }
        return dictConvert.toInfo(item);
    }

    /**
     * 字典项分页列表（parent_id 必传，且须为存在的类型行）。
     */
    public PageResult<DictInfo> page(DictItemPageQuery query) {
        // 1. parent_id 必填校验
        if (StrUtil.isBlank(query.getParent_id())) {
            throw BizException.badRequest("parent_id 不能为空");
        }
        long parentId = IdUtil.requireLong(query.getParent_id(), "parent_id");
        // 2. 上级必须存在且为类型行（对齐 gozero）
        SysDict parent = dictMapper.selectById(parentId);
        if (parent == null) {
            throw BizException.badRequest("上级字典不存在");
        }
        if (parent.getParentId() == null || parent.getParentId() != 0) {
            throw BizException.badRequest("parent_id 必须是字典类型");
        }
        // 3. 解析分页参数并组装过滤条件
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, parentId)
                        .like(StrUtil.isNotBlank(query.getLabel()), SysDict::getLabel, query.getLabel())
                        .eq(StrUtil.isNotBlank(query.getValue()), SysDict::getValue, query.getValue())
                        .eq(
                                StrUtil.isNotBlank(query.getStatus()),
                                SysDict::getStatus,
                                IdUtil.toInt(query.getStatus(), "status", 1))
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        Page<SysDict> result = dictMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(dictConvert::toInfo).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 更新字典项：改取值时校验同编码唯一；目标必须是项行。
     */
    public void update(DictItemUpdateReq req) {
        // 1. 存在性校验（必须是项行）
        long id = IdUtil.requireLong(req.getId(), "id");
        SysDict exist = dictMapper.selectById(id);
        if (exist == null || exist.getParentId() == null || exist.getParentId() == 0) {
            throw BizException.of(404, "字典不存在");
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
        patch.setSort(StrUtil.isBlank(req.getSort()) ? null : IdUtil.toInt(req.getSort(), "sort", 0));
        patch.setStatus(
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1));
        patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
        patch.setUpdatedBy(CurrentUser.userId());
        dictMapper.updateById(patch);
        AuditSummary.set("更新字典项");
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
