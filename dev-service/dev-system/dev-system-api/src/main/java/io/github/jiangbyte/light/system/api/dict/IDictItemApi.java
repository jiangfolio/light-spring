package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.shared.core.response.IdParam;

import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemUpdateParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.shared.core.response.IdsParam;

/**
 * 字典项管理 HTTP 契约。
 */
public interface IDictItemApi {

    /**
     * 字典-创建（项）。
     */
    Result<Void> create(DictItemCreateParam req);

    /**
     * 字典-删除（项）。
     */
    Result<Void> delete(IdsParam req);

    /**
     * 字典-详情（项）。
     */
    Result<DictResult> detail(IdParam query);

    /**
     * 字典-分页列表（项）。
     */
    Result<Page<DictResult>> page(DictItemPageParam query, Page<DictResult> page);

    /**
     * 字典-更新（项）。
     */
    Result<Void> update(DictItemUpdateParam req);
}
