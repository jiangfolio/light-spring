package io.github.jiangbyte.light.system.trigger.http.dict;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.dict.IDictTypeApi;
import io.github.jiangbyte.light.system.api.dict.param.DictDetailParam;
import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictTypeCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictTypePageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictTypeUpdateParam;
import io.github.jiangbyte.light.system.cases.dict.service.IDictTypeCase;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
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
public class DictTypeController implements IDictTypeApi {

    private final IDictTypeCase dictTypeCase;

    /**
     * 字典-创建（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid DictTypeCreateParam req) {
        dictTypeCase.createType(
                req.getDictCode(),
                req.getLabel(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return ApiResponse.ok();
    }

    /**
     * 字典-删除（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        dictTypeCase.deleteTypes(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 字典-详情（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<DictResult> detail(DictDetailParam query) {
        return ApiResponse.ok(BeanUtil.toBean(dictTypeCase.getType(query.getId()), DictResult.class));
    }

    /**
     * 字典-分页列表（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<DictResult>> page(DictTypePageParam query) {
        PageResult<DictEntity> result =
                dictTypeCase.pageTypes(
                        query.getPage(),
                        query.getPage_size(),
                        query.getDict_code(),
                        query.getLabel(),
                        query.getStatus());
        return ApiResponse.ok(
                result.withItems(
                        result.getItems().stream()
                                .map(row -> BeanUtil.toBean(row, DictResult.class))
                                .toList()));
    }

    /**
     * 字典-更新（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid DictTypeUpdateParam req) {
        dictTypeCase.updateType(
                req.getId(),
                req.getLabel(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return ApiResponse.ok();
    }
}
