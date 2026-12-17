package io.github.jiangbyte.light.system.modular.dict.service;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdsParam;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.dict.param.DictDetailParam;
import io.github.jiangbyte.light.system.modular.dict.result.DictResult;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypeCreateParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypePageParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictTypeUpdateParam;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;
import io.github.jiangbyte.light.system.modular.dict.mapper.SysDictMapper;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 字典类型管理（parent_id=0 的行；项见 DictItemService）。
 */
@Service
@RequiredArgsConstructor
public class DictTypeService {

    private final SysDictMapper dictMapper;

    /**
     * 创建字典类型：编码唯一，值固定空串。
     */
    public void create(DictTypeCreateParam req) {
        // 1. 校验编码未被其他类型占用
        String code = req.getDictCode().trim();
        assertCodeFree(code, null);
        // 2. 落库（类型行 value 固定空串）
        SysDict type = new SysDict();
        type.setParentId(0L);
        type.setDictCode(code);
        type.setLabel(req.getLabel().trim());
        type.setValue("");
        type.setSort((req.getSort() == null ? 0 : req.getSort()));
        type.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        type.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        type.setCreatedBy(CurrentUser.userId());
        type.setUpdatedBy(CurrentUser.userId());
        dictMapper.insert(type);
    }

    /**
     * 删除字典类型：存在子项则拒绝（对齐 gozero），且目标必须是类型行。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsParam req) {
        // 1. 去重 + 上限 100（对齐 gozero，超过直接拒绝不静默截断）
        List<Long> ids =
                new ArrayList<>(
                        new java.util.LinkedHashSet<>(req.getIds()));
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        // 2. 全量校验存在且均为类型行（parent_id=0）
        List<SysDict> types = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            types.addAll(dictMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        if (types.size() != ids.size()) {
            throw BizException.of(404, "字典不存在");
        }
        for (SysDict type : types) {
            if (type.getParentId() == null || type.getParentId() != 0) {
                throw BizException.badRequest("目标不是字典类型");
            }
        }
        // 3. 存在子项则拒绝（不级联删除）
        Long children =
                dictMapper.selectCount(new LambdaQueryWrapper<SysDict>().in(SysDict::getParentId, ids));
        if (children != null && children > 0) {
            throw BizException.badRequest("字典存在子项，无法删除");
        }
        // 4. 删除类型行
        for (int i = 0; i < ids.size(); i += 500) {
            dictMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
        }
        AuditSummary.set("删除字典类型");
    }

    /**
     * 字典类型详情（项行按不存在处理）。
     */
    public DictResult detail(DictDetailParam query) {
        long id = query.getId();
        SysDict type = dictMapper.selectById(id);
        if (type == null || type.getParentId() == null || type.getParentId() != 0) {
            throw BizException.of(404, "字典不存在");
        }
        return BeanUtil.toBean(type, DictResult.class);
    }

    /**
     * 字典类型分页列表。
     */
    public PageResult<DictResult> page(DictTypePageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件（仅类型行）
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, 0)
                        .eq(
                                StrUtil.isNotBlank(query.getDict_code()),
                                SysDict::getDictCode,
                                query.getDict_code())
                        .like(StrUtil.isNotBlank(query.getLabel()), SysDict::getLabel, query.getLabel())
                        .eq(
                                query.getStatus() != null,
                                SysDict::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByAsc(SysDict::getSort)
                        .orderByDesc(SysDict::getCreatedAt);
        Page<SysDict> result = dictMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(r -> BeanUtil.toBean(r, DictResult.class)).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 更新字典类型：编码不可改；仅更新名称 / 排序 / 状态 / 备注。
     */
    public void update(DictTypeUpdateParam req) {
        // 1. 存在性校验（且必须是类型行）
        long id = req.getId();
        SysDict exist = dictMapper.selectById(id);
        if (exist == null || exist.getParentId() == null || exist.getParentId() != 0) {
            throw BizException.of(404, "字典不存在");
        }
        // 2. 按需更新
        SysDict patch = new SysDict();
        patch.setId(id);
        patch.setLabel(StrUtil.blankToDefault(req.getLabel(), null));
        patch.setSort(req.getSort() == null ? null : (req.getSort() == null ? 0 : req.getSort()));
        patch.setStatus(
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus()));
        patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
        patch.setUpdatedBy(CurrentUser.userId());
        dictMapper.updateById(patch);
    }

    /**
     * SysDict → DictResult 行转换（类型与项共用，dict.item 复用）。
     */
    public DictResult toInfo(SysDict row) {
        return BeanUtil.toBean(row, DictResult.class);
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
