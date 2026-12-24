package io.github.jiangbyte.light.portal.api.dict;

import io.github.jiangbyte.light.portal.api.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.portal.api.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.shared.core.response.Result;

/**
 * 门户字典 HTTP 契约（只读）。
 */
public interface IDictPublicApi {

    /**
     * 按编码查询字典选项（无需登录）。
     */
    Result<DictByCodeResult> byCode(DictByCodeParam query);
}
