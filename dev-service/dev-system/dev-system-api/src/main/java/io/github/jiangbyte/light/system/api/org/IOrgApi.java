package io.github.jiangbyte.light.system.api.org;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.system.api.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.api.org.result.OrgResult;
import io.github.jiangbyte.light.system.api.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.api.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.api.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.api.org.param.OrgUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;
import io.github.jiangbyte.light.shared.core.response.ItemsResult;

/**
 * 组织管理 HTTP 契约。
 */
public interface IOrgApi {

    /**
     * 组织-创建。
     */
    Result<Void> create(OrgCreateParam req);

    /**
     * 组织-删除。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 组织-详情。
     */
    Result<OrgResult> detail(IdParam query);

    /**
     * 组织-分页列表。
     */
    Result<Page<OrgResult>> page(OrgPageParam query, Page<OrgResult> page);

    /**
     * 组织-树形列表。
     */
    Result<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query);

    /**
     * 组织-更新。
     */
    Result<Void> update(OrgUpdateParam req);
}
