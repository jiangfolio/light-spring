package io.github.jiangbyte.light.system.api.org;

import io.github.jiangbyte.light.system.api.org.dto.OrgCreateReq;
import io.github.jiangbyte.light.system.api.org.dto.OrgDetailQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgItem;
import io.github.jiangbyte.light.system.api.org.dto.OrgNode;
import io.github.jiangbyte.light.system.api.org.dto.OrgPageQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgTreeQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.response.ItemsResp;

/**
 * 组织管理 HTTP 契约。
 */
public interface IOrgApi {

    /**
     * 组织-创建。
     */
    ApiResponse<IdResp> create(OrgCreateReq req);

    /**
     * 组织-删除。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 组织-详情。
     */
    ApiResponse<OrgItem> detail(OrgDetailQuery query);

    /**
     * 组织-分页列表。
     */
    ApiResponse<PageResult<OrgItem>> page(OrgPageQuery query);

    /**
     * 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。
     */
    ApiResponse<ItemsResp<OrgNode>> tree(OrgTreeQuery query);

    /**
     * 组织-更新。
     */
    ApiResponse<Void> update(OrgUpdateReq req);
}
