package io.github.jiangbyte.light.system.modular.dict.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDetailQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.modular.dict.dto.DictTypeCreateReq;
import io.github.jiangbyte.light.system.modular.dict.dto.DictTypePageQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictTypeUpdateReq;
import io.github.jiangbyte.light.system.modular.dict.service.DictTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典类型管理接口。
 */
@RestController
@RequestMapping("/api/v1/dict/type")
@RequiredArgsConstructor
public class DictTypeController {

    private final DictTypeService dictTypeService;

    /**
     * 字典-创建（类型）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid DictTypeCreateReq req) {
        return ApiResponse.ok(dictTypeService.create(req));
    }

    /**
     * 字典-删除（类型）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        dictTypeService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 字典-详情（类型）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<DictInfo> detail(DictDetailQuery query) {
        return ApiResponse.ok(dictTypeService.detail(query));
    }

    /**
     * 字典-分页列表（类型）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<DictInfo>> page(DictTypePageQuery query) {
        return ApiResponse.ok(dictTypeService.page(query));
    }

    /**
     * 字典-更新（类型）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_DICT_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid DictTypeUpdateReq req) {
        dictTypeService.update(req);
        return ApiResponse.ok();
    }
}
