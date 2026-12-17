package io.github.jiangbyte.light.system.trigger.http.dict;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.dict.IDictItemApi;
import io.github.jiangbyte.light.system.api.dict.param.DictDetailParam;
import io.github.jiangbyte.light.system.api.dict.result.DictResult;
import io.github.jiangbyte.light.system.api.dict.param.DictItemCreateParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemPageParam;
import io.github.jiangbyte.light.system.api.dict.param.DictItemUpdateParam;
import io.github.jiangbyte.light.system.cases.dict.service.IDictItemCase;
import io.github.jiangbyte.light.system.domain.dict.model.entity.DictEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典项管理接口。
 */
@RestController
@RequestMapping("/api/v1/dict/item")
@RequiredArgsConstructor
public class DictItemController implements IDictItemApi {

    private final IDictItemCase dictItemCase;

    /**
     * 字典-创建（项）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid DictItemCreateParam req) {
        dictItemCase.createItem(
                req.getParentId(),
                req.getLabel(),
                req.getValue(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return ApiResponse.ok();
    }

    /**
     * 字典-删除（项）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        dictItemCase.deleteItems(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 字典-详情（项）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<DictResult> detail(DictDetailParam query) {
        return ApiResponse.ok(BeanUtil.toBean(dictItemCase.getItem(query.getId()), DictResult.class));
    }

    /**
     * 字典-分页列表（项）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<DictResult>> page(DictItemPageParam query) {
        PageResult<DictEntity> result =
                dictItemCase.pageItems(
                        query.getPage(),
                        query.getPage_size(),
                        query.getParent_id(),
                        query.getLabel(),
                        query.getValue(),
                        query.getStatus());
        return ApiResponse.ok(
                result.withItems(
                        result.getItems().stream()
                                .map(row -> BeanUtil.toBean(row, DictResult.class))
                                .toList()));
    }

    /**
     * 字典-更新（项）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid DictItemUpdateParam req) {
        dictItemCase.updateItem(
                req.getId(),
                req.getLabel(),
                req.getValue(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return ApiResponse.ok();
    }
}
