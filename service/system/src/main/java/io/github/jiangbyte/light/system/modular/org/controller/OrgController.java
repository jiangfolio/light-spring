package io.github.jiangbyte.light.system.modular.org.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.common.response.ItemsResult;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgDetailParam;
import io.github.jiangbyte.light.system.modular.org.result.OrgResult;
import io.github.jiangbyte.light.system.modular.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.modular.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.modular.org.param.OrgUpdateParam;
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
    public ApiResponse<Void> create(@RequestBody @Valid OrgCreateParam req) {
        orgService.create(req);
        return ApiResponse.ok();
    }

    /**
     * 组织-删除。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        orgService.delete(req);
        return ApiResponse.ok();
    }

    /**
     * 组织-详情。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<OrgResult> detail(OrgDetailParam query) {
        return ApiResponse.ok(orgService.detail(query));
    }

    /**
     * 组织-分页列表。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<Page<OrgResult>> page(OrgPageParam query, Page<OrgResult> page) {
        return ApiResponse.ok(orgService.page(page, query));
    }

    /**
     * 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query) {
        return ApiResponse.ok(ItemsResult.of(orgService.tree(query)));
    }

    /**
     * 组织-更新。
     */
    @SaCheckPermission(value = Perm.SYSTEM_ORG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateParam req) {
        orgService.update(req);
        return ApiResponse.ok();
    }
}
