package io.github.jiangbyte.light.system.modular.org.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.response.ItemsResp;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.org.dto.OrgCreateReq;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDetailQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgItem;
import io.github.jiangbyte.light.system.modular.org.dto.OrgNode;
import io.github.jiangbyte.light.system.modular.org.dto.OrgPageQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgTreeQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgUpdateReq;
import io.github.jiangbyte.light.system.modular.org.service.OrgService;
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
public class OrgController {

    private final OrgService orgService;

    /**
     * 组织-创建。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<IdResp> create(@RequestBody @Valid OrgCreateReq req) {
        return ApiResponse.ok(orgService.create(req));
    }

    /**
     * 组织-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
        orgService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 组织-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<OrgItem> detail(OrgDetailQuery query) {
        return ApiResponse.ok(orgService.detail(query));
    }

    /**
     * 组织-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<OrgItem>> page(OrgPageQuery query) {
        return ApiResponse.ok(orgService.page(query));
    }

    /**
     * 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResp<OrgNode>> tree(OrgTreeQuery query) {
        return ApiResponse.ok(ItemsResp.of(orgService.tree(query)));
    }

    /**
     * 组织-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateReq req) {
        orgService.update(req);
        return ApiResponse.ok();
    }
}
