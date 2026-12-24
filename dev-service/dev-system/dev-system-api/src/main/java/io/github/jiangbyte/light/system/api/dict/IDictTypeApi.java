package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictTypeCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictTypePageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictTypeUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;

/**
 * 字典类型管理 HTTP 契约。
 */
public interface IDictTypeApi {

    /**
     * 字典-创建（类型）。
     */
    Result<Void> create(DictTypeCreateParam req);

    /**
     * 字典-删除（类型）。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 字典-详情（类型）。
     */
    Result<DictResult> detail(IdParam query);

    /**
     * 字典-分页列表（类型）。
     */
    Result<Page<DictResult>> page(DictTypePageParam query, Page<DictResult> page);

    /**
     * 字典-更新（类型）。
     */
    Result<Void> update(DictTypeUpdateParam req);
}
