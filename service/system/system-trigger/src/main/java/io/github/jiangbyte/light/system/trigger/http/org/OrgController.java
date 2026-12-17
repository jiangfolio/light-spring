package io.github.jiangbyte.light.system.trigger.http.org;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.api.org.IOrgApi;
import io.github.jiangbyte.light.system.api.org.param.OrgCreateParam;
import io.github.jiangbyte.light.system.api.org.param.OrgDetailParam;
import io.github.jiangbyte.light.system.api.org.param.OrgPageParam;
import io.github.jiangbyte.light.system.api.org.param.OrgTreeParam;
import io.github.jiangbyte.light.system.api.org.param.OrgUpdateParam;
import io.github.jiangbyte.light.system.api.org.result.OrgNodeResult;
import io.github.jiangbyte.light.system.api.org.result.OrgResult;
import io.github.jiangbyte.light.system.cases.org.service.IOrgCase;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.types.perm.Perm;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.ApiResponse;
import io.github.jiangbyte.light.types.response.IdsParam;
import io.github.jiangbyte.light.types.response.ItemsResult;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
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

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_CREATE, type = "system")
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody @Valid OrgCreateParam req) {
        orgCase.create(
                req.getParentId(),
                req.getName(),
                req.getCode(),
                req.getSort(),
                req.getStatus());
        return ApiResponse.ok();
    }

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DELETE, type = "system")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody @Valid IdsParam req) {
        orgCase.delete(req.getIds());
        return ApiResponse.ok();
    }

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_DETAIL, type = "system")
    @GetMapping("/detail")
    public ApiResponse<OrgResult> detail(OrgDetailParam query) {
        return ApiResponse.ok(toItem(orgCase.detail(query.getId())));
    }

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_PAGE, type = "system")
    @GetMapping("/page")
    public ApiResponse<PageResult<OrgResult>> page(OrgPageParam query) {
        return ApiResponse.ok(
                toPage(
                        orgCase.page(
                                query.getPage(),
                                query.getPage_size(),
                                query.getName(),
                                query.getCode(),
                                query.getStatus())));
    }

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_TREE, type = "system")
    @GetMapping("/tree")
    public ApiResponse<ItemsResult<OrgNodeResult>> tree(OrgTreeParam query) {
        return ApiResponse.ok(
                ItemsResult.of(
                        toTree(
                                orgCase.tree(
                                        query.getName(), query.getCode(), query.getStatus()))));
    }

    @Override
    @SaCheckPermission(value = Perm.SYSTEM_ORG_UPDATE, type = "system")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody @Valid OrgUpdateParam req) {
        orgCase.update(
                req.getId(),
                req.getParentId(),
                req.getName(),
                req.getCode(),
                req.getSort(),
                req.getStatus());
        return ApiResponse.ok();
    }

    private OrgResult toItem(OrgEntity org) {
        return BeanUtil.toBean(org, OrgResult.class);
    }

    private PageResult<OrgResult> toPage(PageResult<OrgEntity> result) {
        return result.withItems(result.getItems().stream().map(this::toItem).toList());
    }

    private OrgNodeResult toNode(OrgEntity org) {
        OrgNodeResult node = BeanUtil.toBean(org, OrgNodeResult.class);
        node.setChildren(new ArrayList<>());
        return node;
    }

    private List<OrgNodeResult> toTree(List<OrgEntity> orgs) {
        Map<Long, List<OrgEntity>> byParent =
                orgs.stream()
                        .collect(
                                Collectors.groupingBy(
                                        OrgEntity::getParentId,
                                        LinkedHashMap::new,
                                        Collectors.toList()));
        Set<Long> present = orgs.stream().map(OrgEntity::getId).collect(Collectors.toSet());
        List<OrgNodeResult> roots = new ArrayList<>();
        for (OrgEntity org : orgs) {
            if (org.getParentId() == 0 || !present.contains(org.getParentId())) {
                roots.add(toNode(org, byParent));
            }
        }
        return roots;
    }

    private OrgNodeResult toNode(OrgEntity org, Map<Long, List<OrgEntity>> byParent) {
        OrgNodeResult node = toNode(org);
        List<OrgNodeResult> children = new ArrayList<>();
        for (OrgEntity child : byParent.getOrDefault(org.getId(), List.of())) {
            children.add(toNode(child, byParent));
        }
        node.setChildren(children);
        return node;
    }
}