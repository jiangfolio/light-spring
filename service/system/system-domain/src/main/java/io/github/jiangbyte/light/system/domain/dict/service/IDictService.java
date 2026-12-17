package io.github.jiangbyte.light.system.domain.dict.service;

import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 字典领域服务：类型/项行区分、编码与取值唯一、子项约束及字典维护用例。
 */
public interface IDictService {

    void assertTypeRow(DictEntity row);

    void assertItemRow(DictEntity row);

    void assertCodeFree(String code, Long selfId);

    void assertValueFree(String dictCode, String value, Long selfId);

    void assertNoChildren(List<Long> ids);

    /** 按字典编码取启用项列表（下拉 / 枚举选项场景）。 */
    List<DictEntity> listEnabledItems(String dictCode);

    /** 创建字典类型：编码唯一，值固定空串。 */
    void createType(String dictCode, String label, Integer sort, Integer status, String remark);

    /** 删除字典类型：存在子项则拒绝，且目标必须是类型行。 */
    void deleteTypes(List<Long> ids);

    /** 字典类型详情（项行按不存在处理）。 */
    DictEntity getType(Long id);

    /** 字典类型分页列表。 */
    PageResult<DictEntity> pageTypes(
            Long page, Long pageSize, String dictCode, String label, Integer status);

    /** 更新字典类型：编码不可改；仅更新名称 / 排序 / 状态 / 备注。 */
    void updateType(Long id, String label, Integer sort, Integer status, String remark);

    /** 创建字典项：父类型存在 + 同编码下取值唯一。 */
    void createItem(
            Long parentId,
            String label,
            String value,
            Integer sort,
            Integer status,
            String remark);

    /** 删除字典项：目标必须是项行（parentId!=0）；去重上限 100。 */
    void deleteItems(List<Long> ids);

    /** 字典项详情（类型行按不存在处理）。 */
    DictEntity getItem(Long id);

    /** 字典项分页列表（parentId 必传，且须为存在的类型行）。 */
    PageResult<DictEntity> pageItems(
            Long page,
            Long pageSize,
            Long parentId,
            String label,
            String value,
            Integer status);

    /** 更新字典项：改取值时校验同编码唯一；目标必须是项行。 */
    void updateItem(
            Long id, String label, String value, Integer sort, Integer status, String remark);
}