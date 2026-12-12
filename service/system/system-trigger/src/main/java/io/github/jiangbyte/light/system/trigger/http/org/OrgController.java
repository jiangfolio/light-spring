package io.github.jiangbyte.light.system.trigger.http.org;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.response.ItemsResp;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.system.api.org.IOrgApi;
import io.github.jiangbyte.light.system.api.org.dto.OrgCreateReq;
import io.github.jiangbyte.light.system.api.org.dto.OrgDetailQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgItem;
import io.github.jiangbyte.light.system.api.org.dto.OrgNode;
import io.github.jiangbyte.light.system.api.org.dto.OrgPageQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgTreeQuery;
import io.github.jiangbyte.light.system.api.org.dto.OrgUpdateReq;
import io.github.jiangbyte.light.system.cases.org.service.IOrgCase;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 组织管理接口。
 */
@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
public class OrgController implements IOrgApi {

    private final IOrgCase orgCase;
    private final OrgConvert orgConvert;

    /**
     * 组织-创建。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid OrgCreateReq req) {
        OrgEntity created =
                orgCase.create(
                        req.getParentId(),
                        req.getName(),
                        req.getCode(),
                        req.getSort(),
                        req.getStatus());
        return ApiResponse.ok(IdResp.of(created.getId()));
    }

    /**
     * 组织-删除。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        orgCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    /**
     * 组织-详情。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<OrgItem> detail(OrgDetailQuery query) {
        return ApiResponse.ok(orgConvert.toItem(orgCase.detail(query.getId())));
    }

    /**
     * 组织-分页列表。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<OrgItem>> page(OrgPageQuery query) {
        return ApiResponse.ok(
                orgConvert.toPage(
                        orgCase.page(
                                query.getPage(),
                                query.getPage_size(),
                                query.getName(),
                                query.getCode(),
                                query.getStatus())));
    }

    /**
     * 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResp<OrgNode>> tree(OrgTreeQuery query) {
        return ApiResponse.ok(
                ItemsResp.of(
                        orgConvert.toTree(
                                orgCase.tree(
                                        query.getName(), query.getCode(), query.getStatus()))));
    }

    /**
     * 组织-更新。
     */
    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateReq req) {
        orgCase.update(
                req.getId(),
                req.getParentId(),
                req.getName(),
                req.getCode(),
                req.getSort(),
                req.getStatus());
        return ApiResponse.ok();
    }
}
