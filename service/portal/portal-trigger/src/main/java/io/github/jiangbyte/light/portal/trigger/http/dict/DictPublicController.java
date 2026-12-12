package io.github.jiangbyte.light.portal.trigger.http.dict;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.portal.api.dict.IDictPublicApi;
import io.github.jiangbyte.light.portal.api.dict.dto.DictByCodeItem;
import io.github.jiangbyte.light.portal.api.dict.dto.DictByCodeResp;
import io.github.jiangbyte.light.portal.cases.dict.service.IDictPublicCase;
import io.github.jiangbyte.light.types.response.ApiResponse;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典接口（只读）。
 */
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
public class DictPublicController implements IDictPublicApi {

    private final IDictPublicCase dictPublicCase;
    private final DictPublicConvert dictPublicConvert;

    /**
     * GET /api/v1/dict/by/code：按编码查询字典选项（无需登录）。
     */
    @Override
    @SaIgnore
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResp> byCode(@RequestParam(name = "dict_code") String dictCode) {
        List<DictByCodeItem> items =
                dictPublicCase.listEnabledByCode(dictCode).stream()
                        .map(dictPublicConvert::toItem)
                        .toList();
        DictByCodeResp resp = new DictByCodeResp();
        resp.setItems(items);
        return ApiResponse.ok(resp);
    }
}
