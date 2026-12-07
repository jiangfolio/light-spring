package io.github.jiangbyte.light.system.modular.dict.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.system.core.perm.Perm;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictDetailQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictInfo;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemCreateReq;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemPageQuery;
import io.github.jiangbyte.light.system.modular.dict.dto.DictDtos.DictItemUpdateReq;
import io.github.jiangbyte.light.system.modular.dict.service.DictItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 字典项管理接口。 */
@RestController
@RequestMapping("/api/v1/dict/item")
@RequiredArgsConstructor
public class DictItemController {

  private final DictItemService dictItemService;

  /** 字典-创建（项）。 */
  @SaCheckPermission(Perm.SYSTEM_DICT_CREATE)
  @PostMapping("/create")
  public ApiResponse<IdResp> create(@RequestBody @Valid DictItemCreateReq req) {
    return ApiResponse.ok(dictItemService.create(req));
  }

  /** 字典-删除（项）。 */
  @SaCheckPermission(Perm.SYSTEM_DICT_DELETE)
  @PostMapping("/delete")
  public ApiResponse<Void> delete(@RequestBody @Valid IdsReq req) {
    dictItemService.delete(req);
    return ApiResponse.ok();
  }

  /** 字典-详情（项）。 */
  @SaCheckPermission(Perm.SYSTEM_DICT_DETAIL)
  @GetMapping("/detail")
  public ApiResponse<DictInfo> detail(DictDetailQuery query) {
    return ApiResponse.ok(dictItemService.detail(query));
  }

  /** 字典-分页列表（项）。 */
  @SaCheckPermission(Perm.SYSTEM_DICT_PAGE)
  @GetMapping("/page")
  public ApiResponse<PageResult<DictInfo>> page(DictItemPageQuery query) {
    return ApiResponse.ok(dictItemService.page(query));
  }

  /** 字典-更新（项）。 */
  @SaCheckPermission(Perm.SYSTEM_DICT_UPDATE)
  @PostMapping("/update")
  public ApiResponse<Void> update(@RequestBody @Valid DictItemUpdateReq req) {
    dictItemService.update(req);
    return ApiResponse.ok();
  }
}
