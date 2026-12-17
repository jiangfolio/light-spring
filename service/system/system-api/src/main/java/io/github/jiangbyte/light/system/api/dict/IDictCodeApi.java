package io.github.jiangbyte.light.system.api.dict;

import io.github.jiangbyte.light.system.api.dict.param.DictByCodeParam;
import io.github.jiangbyte.light.system.api.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.types.response.ApiResponse;

/**
 * 字典选项 HTTP 契约（登录即可，供下拉场景取枚举项）。
 */
public interface IDictCodeApi {

    /**
     * 字典-按编码查询。
     */
    ApiResponse<DictByCodeResult> byCode(DictByCodeParam query);
}
