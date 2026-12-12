package io.github.jiangbyte.light.system.modular.dict.controller;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.dict.dto.DictByCodeQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictByCodeResp;
import io.github.jiangbyte.light.system.modular.dict.service.DictCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典选项接口（登录即可，供下拉场景取枚举项）。
 */
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
public class DictCodeController {

    private final DictCodeService dictCodeService;

    /**
     * 字典-按编码查询。
     */
    @GetMapping("/by/code")
    public ApiResponse<DictByCodeResp> byCode(DictByCodeQuery query) {
        return ApiResponse.ok(dictCodeService.byCode(query));
    }
}
