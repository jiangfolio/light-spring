package io.github.jiangbyte.light.system.api.org;

import io.github.jiangbyte.light.system.api.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.api.org.param.OrgDetailParam;
import io.github.jiangbyte.light.system.api.org.result.OrgResult;
import io.github.jiangbyte.light.system.api.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.api.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.api.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.api.org.param.OrgUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.types.response.ItemsResult;

/**
 * 组织管理 HTTP 契约。
 */
public interface IOrgApi {

    /**
     * 组织-创建。
     */
    ApiResponse<Void> create(OrgCreateParam req);

    /**
     * 组织-删除。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 组织-详情。
     */
    ApiResponse<OrgResult> detail(OrgDetailParam query);

    /**
     * 组织-分页列表。
     */
    ApiResponse<Page<OrgResult>> page(OrgPageParam query, Page<OrgResult> page);

    /**
     * 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。
     */
    ApiResponse<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query);

    /**
     * 组织-更新。
     */
    ApiResponse<Void> update(OrgUpdateParam req);
}
