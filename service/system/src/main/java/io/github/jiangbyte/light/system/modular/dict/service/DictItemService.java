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
import io.github.jiangbyte.light.system.modular.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.modular.dict.param.DictItemUpdateParam;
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

    /**
     * 创建字典项：父类型存在 + 同编码下取值唯一。
     */
    public void create(DictItemCreateParam req) {
        // 1. 校验父类型存在（必须是类型行）
        long parentId = req.getParentId();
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
        item.setSort((req.getSort() == null ? 0 : req.getSort()));
        item.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        item.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
        item.setCreatedBy(CurrentUser.userId());
        item.setUpdatedBy(CurrentUser.userId());
        dictMapper.insert(item);
        AuditSummary.set("创建字典项「" + (StrUtil.isBlank(item.getLabel()) ? value : item.getLabel()) + "」");
    }

    /**
     * 删除字典项：目标必须是项行（parent_id!=0）；去重上限 100。
     */
    public void delete(IdsParam req) {
        // 1. 去重 + 上限校验
        List<Long> ids =
                new ArrayList<>(new LinkedHashSet<>(req.getIds()));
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
    public DictResult detail(DictDetailParam query) {
        long id = query.getId();
        SysDict item = dictMapper.selectById(id);
        if (item == null || item.getParentId() == null || item.getParentId() == 0) {
            throw BizException.of(404, "字典不存在");
        }
        return BeanUtil.toBean(item, DictResult.class);
    }

    /**
     * 字典项分页列表（parent_id 必传，且须为存在的类型行）。
     */
    public PageResult<DictResult> page(DictItemPageParam query) {
        // 1. parent_id 必填校验
        if (query.getParent_id() == null) {
            throw BizException.badRequest("parent_id 不能为空");
        }
        long parentId = query.getParent_id();
        // 2. 上级必须存在且为类型行（对齐 gozero）
        SysDict parent = dictMapper.selectById(parentId);
        if (parent == null) {
            throw BizException.badRequest("上级字典不存在");
        }
        if (parent.getParentId() == null || parent.getParentId() != 0) {
            throw BizException.badRequest("parent_id 必须是字典类型");
        }
        // 3. 解析分页参数并组装过滤条件
        var page = PageParam.of(query.getPage(), query.getPage_size());
        LambdaQueryWrapper<SysDict> wrapper =
                new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getParentId, parentId)
                        .like(StrUtil.isNotBlank(query.getLabel()), SysDict::getLabel, query.getLabel())
                        .eq(StrUtil.isNotBlank(query.getValue()), SysDict::getValue, query.getValue())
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
     * 更新字典项：改取值时校验同编码唯一；目标必须是项行。
     */
    public void update(DictItemUpdateParam req) {
        // 1. 存在性校验（必须是项行）
        long id = req.getId();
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
        patch.setSort(req.getSort() == null ? null : (req.getSort() == null ? 0 : req.getSort()));
        patch.setStatus(
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus()));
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
