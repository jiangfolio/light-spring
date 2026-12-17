package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.system.api.dict.param.DictDetailParam;
import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;

/**
 * 字典项管理 HTTP 契约。
 */
public interface IDictItemApi {

    /**
     * 字典-创建（项）。
     */
    ApiResponse<Void> create(DictItemCreateParam req);

    /**
     * 字典-删除（项）。
     */
    ApiResponse<Void> delete(IdsParam req);

    /**
     * 字典-详情（项）。
     */
    ApiResponse<DictResult> detail(DictDetailParam query);

    /**
     * 字典-分页列表（项）。
     */
    ApiResponse<Page<DictResult>> page(DictItemPageParam query, Page<DictResult> page);

    /**
     * 字典-更新（项）。
     */
    ApiResponse<Void> update(DictItemUpdateParam req);
}
