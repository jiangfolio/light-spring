package io.github.jiangbyte.light.system.trigger.http.dict;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.dict.IDictTypeApi;
import io.github.jiangbyte.light.system.api.dict.dto.DictDetailQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictInfo;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypeCreateReq;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypePageQuery;
import io.github.jiangbyte.light.system.api.dict.dto.DictTypeUpdateReq;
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
    private final DictConvert dictConvert;

    /**
     * 字典-创建（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid DictTypeCreateReq req) {
        DictEntity type =
                dictTypeCase.createType(
                        req.getDictCode(),
                        req.getLabel(),
                        req.getSort(),
                        req.getStatus(),
                        req.getRemark());
        return ApiResponse.ok(IdResp.of(type.getId()));
    }

    /**
     * 字典-删除（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        dictTypeCase.deleteTypes(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 字典-详情（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<DictInfo> detail(DictDetailQuery query) {
        return ApiResponse.ok(dictConvert.toInfo(dictTypeCase.getType(query.getId())));
    }

    /**
     * 字典-分页列表（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<DictInfo>> page(DictTypePageQuery query) {
        PageResult<DictEntity> result =
                dictTypeCase.pageTypes(
                        query.getPage(),
                        query.getPage_size(),
                        query.getDict_code(),
                        query.getLabel(),
                        query.getStatus());
        return ApiResponse.ok(dictConvert.toInfoPage(result));
    }

    /**
     * 字典-更新（类型）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_DICT_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid DictTypeUpdateReq req) {
        dictTypeCase.updateType(
                req.getId(),
                req.getLabel(),
                req.getSort(),
                req.getStatus(),
                req.getRemark());
        return ApiResponse.ok();
    }
}
