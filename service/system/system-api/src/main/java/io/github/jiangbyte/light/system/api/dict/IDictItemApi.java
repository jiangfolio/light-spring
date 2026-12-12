package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.system.api.dict.dto.DictDetailQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.api.dict.dto.DictItemCreateReq;
import io.github.jiangbyte.light.system.api.dict.dto.DictItemPageQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictItemUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 字典项管理 HTTP 契约。
 */
public interface IDictItemApi {

    /**
     * 字典-创建（项）。
     */
    ApiResponse<IdResp> create(DictItemCreateReq req);

    /**
     * 字典-删除（项）。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 字典-详情（项）。
     */
    ApiResponse<DictInfo> detail(DictDetailQuery query);

    /**
     * 字典-分页列表（项）。
     */
    ApiResponse<PageResult<DictInfo>> page(DictItemPageQuery query);

    /**
     * 字典-更新（项）。
     */
    ApiResponse<Void> update(DictItemUpdateReq req);
}
