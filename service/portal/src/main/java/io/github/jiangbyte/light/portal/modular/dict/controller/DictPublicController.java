package io.github.jiangbyte.light.portal.modular.dict.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.portal.modular.dict.result.DictByCodeResult;
import io.github.jiangbyte.light.portal.modular.dict.service.DictPublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典接口。
 */
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
public class DictPublicController {

    private final DictPublicService dictPublicService;

    /**
     * GET /api/v1/dict/by/code：按编码查询字典选项（无需登录）。
     */
    @SaIgnore
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResult> byCode(@RequestParam(name = "dict_code") String dictCode) {
        return ApiResponse.ok(dictPublicService.byCode(dictCode));
    }
}
