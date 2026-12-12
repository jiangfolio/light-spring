package io.github.jiangbyte.light.system.trigger.http.dict;

import io.github.jiangbyte.light.system.api.dict.dto.DictByCodeItem;
import io.github.jiangbyte.light.system.api.dict.dto.DictByCodeResp;
import io.github.jiangbyte.light.system.api.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 字典领域实体 → 出站 DTO（入站适配层转换；类型与项共用）。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface DictConvert {

    DictInfo toInfo(DictEntity row);

    DictByCodeItem toByCodeItem(DictEntity row);

    /**
     * 实体列表 → 按编码查询响应（仅保留精简字段）。
     */
    default DictByCodeResp toByCode(List<DictEntity> rows) {
        DictByCodeResp resp = new DictByCodeResp();
        resp.setItems(rows.stream().map(this::toByCodeItem).toList());
        return resp;
    }

    /**
     * 实体分页 → 行分页（保持分页数字字符串契约）。
     */
    default PageResult<DictInfo> toInfoPage(PageResult<DictEntity> result) {
        return PageResult.of(
                result.getItems().stream().map(this::toInfo).toList(),
                Long.parseLong(result.getPage()),
                Long.parseLong(result.getPageSize()),
                Long.parseLong(result.getTotal()));
    }
}
