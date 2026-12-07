package io.github.jiangbyte.light.system.modular.org.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.response.ItemsResp;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgCreateReq;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgDetailQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgItem;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgNode;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgPageQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgTreeQuery;
import io.github.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgUpdateReq;
import io.github.jiangbyte.light.system.modular.org.service.OrgService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 组织管理接口。 */
@RestController
@RequestMapping("/api/v1/org")
@RequiredArgsConstructor
public class OrgController {

  private final OrgService orgService;

  /** 组织-创建。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid OrgCreateReq req) {
    return ApiResponse.ok(orgService.create(req));
  }

  /** 组织-删除。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    orgService.delete(req);
    return ApiResponse.ok();
  }

  /** 组织-详情。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<OrgItem> detail(OrgDetailQuery query) {
    return ApiResponse.ok(orgService.detail(query));
  }

  /** 组织-分页列表。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<OrgItem>> page(OrgPageQuery query) {
    return ApiResponse.ok(orgService.page(query));
  }

  /** 组织-树形列表（data.items，对齐 gozero OrgTreeResp）。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_TREE)
  @GetMapping("/tree")
  public ApiResponse<ItemsResp<OrgNode>> tree(OrgTreeQuery query) {
    return ApiResponse.ok(ItemsResp.of(orgService.tree(query)));
  }

  /** 组织-更新。 */
  @SaCheckPermission(Perm.SYSTEM_ORG_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateReq req) {
    orgService.update(req);
    return ApiResponse.ok();
  }
}
