package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.system.api.dict.dto.DictDetailQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypeCreateReq;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypePageQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypeUpdateReq;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;

/**
 * 字典类型管理 HTTP 契约。
 */
public interface IDictTypeApi {

    /**
     * 字典-创建（类型）。
     */
    ApiResponse<IdResp> create(DictTypeCreateReq req);

    /**
     * 字典-删除（类型）。
     */
    ApiResponse<Void> delete(IdsReq req);

    /**
     * 字典-详情（类型）。
     */
    ApiResponse<DictInfo> detail(DictDetailQuery query);

    /**
     * 字典-分页列表（类型）。
     */
    ApiResponse<PageResult<DictInfo>> page(DictTypePageQuery query);

    /**
     * 字典-更新（类型）。
     */
    ApiResponse<Void> update(DictTypeUpdateReq req);
}
