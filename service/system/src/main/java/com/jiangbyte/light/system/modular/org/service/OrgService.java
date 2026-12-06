package com.jiangbyte.light.system.modular.org.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DataScopeSupport;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgCreateReq;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgDetailQuery;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgItem;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgNode;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgPageQuery;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgTreeQuery;
import com.jiangbyte.light.system.modular.org.dto.OrgDtos.OrgUpdateReq;
import com.jiangbyte.light.system.modular.org.entity.SysOrg;
import com.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import com.jiangbyte.light.system.modular.user.entity.SysUser;
import com.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 组织管理：分页 / 树 / 详情 / 增改删。 */
@Service
@RequiredArgsConstructor
public class OrgService {

  private final SysOrgMapper orgMapper;
  private final SysUserMapper userMapper;
  private final DataScopeSupport dataScopeSupport;

  /** 创建组织：父级与编码唯一性校验。 */
  public IdResp create(OrgCreateReq req) {
    // 1. 校验编码唯一
    assertCodeFree(req.getCode(), null);
    // 2. 校验父组织存在（0 为根）
    long parentId = Numbers.toLong(req.getParentId(), "parent_id", 0);
    if (parentId > 0 && orgMapper.selectById(parentId) == null) {
      throw BizException.badRequest("父组织不存在");
    }
    // 3. 落库
    long operator = CurrentUser.userId();
    SysOrg org = new SysOrg();
    org.setParentId(parentId);
    org.setName(req.getName().trim());
    org.setCode(req.getCode().trim());
    org.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    org.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    org.setCreatedBy(operator);
    org.setUpdatedBy(operator);
    orgMapper.insert(org);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(org.getId()));
    return resp;
  }

  /** 删除组织：存在子节点或仍有用户时拒绝。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 解析并去重 ID，空列表直接返回
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    // 2. 全量校验存在性（分批拉取，逐批校验）
    List<SysOrg> orgs = listByIds(ids);
    if (orgs.size() != ids.size()) {
      throw BizException.badRequest("组织不存在");
    }
    // 3. 存在子节点则拒绝
    Long children =
        orgMapper.selectCount(new LambdaQueryWrapper<SysOrg>().in(SysOrg::getParentId, ids));
    if (children != null && children > 0) {
      throw BizException.badRequest("组织存在子节点，无法删除");
    }
    // 4. 仍有用户挂载则拒绝
    Long users =
        userMapper.selectCount(new LambdaQueryWrapper<SysUser>().in(SysUser::getOrgId, ids));
    if (users != null && users > 0) {
      throw BizException.badRequest("组织下仍有用户，无法删除");
    }
    // 5. 分批物理删除
    for (int i = 0; i < ids.size(); i += 500) {
      orgMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
    }
  }

  /** 组织详情。 */
  public OrgItem detail(OrgDetailQuery query) {
    long id = Numbers.requireLong(query.getId(), "id");
    SysOrg org = orgMapper.selectById(id);
    if (org == null) {
      throw BizException.badRequest("组织不存在");
    }
    return toItem(org);
  }

  /** 组织分页列表。 */
  public PageResult<OrgItem> page(OrgPageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysOrg> wrapper =
        new LambdaQueryWrapper<SysOrg>()
            .like(StrUtil.isNotBlank(query.getName()), SysOrg::getName, query.getName())
            .eq(StrUtil.isNotBlank(query.getCode()), SysOrg::getCode, query.getCode())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysOrg::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysOrg::getSort)
            .orderByAsc(SysOrg::getId);
    Page<SysOrg> result = orgMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 组织树形列表。 */
  public List<OrgNode> tree(OrgTreeQuery query) {
    // 1. 一次性拉取过滤后的全量组织（组织规模天然有界）
    LambdaQueryWrapper<SysOrg> wrapper =
        new LambdaQueryWrapper<SysOrg>()
            .like(StrUtil.isNotBlank(query.getName()), SysOrg::getName, query.getName())
            .eq(StrUtil.isNotBlank(query.getCode()), SysOrg::getCode, query.getCode())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysOrg::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysOrg::getSort)
            .orderByAsc(SysOrg::getId);
    List<SysOrg> orgs = orgMapper.selectList(wrapper);
    // 2. 按父 ID 分组；流已按 sort 排序，组内顺序天然有序
    Map<Long, List<SysOrg>> byParent =
        orgs.stream()
            .collect(
                Collectors.groupingBy(
                    SysOrg::getParentId, LinkedHashMap::new, Collectors.toList()));
    // 3. 从根（0 或父不在结果集内）递归组装，顺序沿用查询排序
    Set<Long> present = orgs.stream().map(SysOrg::getId).collect(Collectors.toSet());
    List<OrgNode> roots = new ArrayList<>();
    for (SysOrg org : orgs) {
      if (org.getParentId() == 0 || !present.contains(org.getParentId())) {
        roots.add(toNode(org, byParent));
      }
    }
    return roots;
  }

  /** 更新组织：仅更新传入字段；不允许把父级改为自身或后代；非全局禁止摘根。 */
  public void update(OrgUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    SysOrg exist = orgMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("组织不存在");
    }
    // 2. 数据范围：目标组织须可见
    long operatorId = CurrentUser.userId();
    DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operatorId);
    long selfOrgId = 0;
    SysUser opUser = userMapper.selectById(operatorId);
    if (opUser != null && opUser.getOrgId() != null) {
      selfOrgId = opUser.getOrgId();
    }
    dataScopeSupport.assertAllowOrg(scope, selfOrgId, id);
    // 3. 编码唯一性校验
    if (StrUtil.isNotBlank(req.getCode())) {
      assertCodeFree(req.getCode(), id);
    }
    // 4. 父级调整：不能为自身；非全局禁止摘根；新父须在范围内且不成环
    if (StrUtil.isNotBlank(req.getParentId())) {
      long parentId = Numbers.toLong(req.getParentId(), "parent_id", 0);
      if (parentId == id) {
        throw BizException.badRequest("父组织不能是自身");
      }
      if (parentId == 0) {
        if (!scope.all()) {
          throw BizException.forbidden("无数据权限");
        }
      } else {
        dataScopeSupport.assertAllowOrg(scope, selfOrgId, parentId);
        Set<Long> descendants = collectDescendants(id);
        if (descendants.contains(parentId)) {
          throw BizException.badRequest("父组织不能是自身的子节点");
        }
        if (orgMapper.selectById(parentId) == null) {
          throw BizException.badRequest("父组织不存在");
        }
      }
    }
    // 5. 按需更新
    SysOrg patch = new SysOrg();
    patch.setId(id);
    patch.setParentId(
        StrUtil.isBlank(req.getParentId())
            ? null
            : Numbers.toLong(req.getParentId(), "parent_id", 0));
    patch.setName(StrUtil.blankToDefault(req.getName(), null));
    patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1));
    patch.setUpdatedBy(operatorId);
    orgMapper.updateById(patch);
  }

  /** 校验编码未被其他组织占用。 */
  private void assertCodeFree(String code, Long selfId) {
    if (StrUtil.isBlank(code)) {
      return;
    }
    SysOrg exist =
        orgMapper.selectOne(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getCode, code.trim()));
    if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
      throw BizException.badRequest("组织编码已存在");
    }
  }

  /** 收集某组织的全部后代 ID（逐层展开，组织树深度有限）。 */
  private Set<Long> collectDescendants(long rootId) {
    Set<Long> result = new java.util.HashSet<>();
    List<Long> frontier = List.of(rootId);
    while (!frontier.isEmpty()) {
      List<SysOrg> children =
          orgMapper.selectList(
              new LambdaQueryWrapper<SysOrg>()
                  .select(SysOrg::getId)
                  .in(SysOrg::getParentId, frontier));
      frontier = children.stream().map(SysOrg::getId).filter(result::add).toList();
    }
    return result;
  }

  private List<SysOrg> listByIds(List<Long> ids) {
    List<SysOrg> result = new ArrayList<>();
    // 1. 500 一批拉取，避免超长 IN
    for (int i = 0; i < ids.size(); i += 500) {
      result.addAll(orgMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    return result;
  }

  private OrgItem toItem(SysOrg org) {
    OrgItem item = new OrgItem();
    item.setId(String.valueOf(org.getId()));
    item.setParentId(String.valueOf(org.getParentId()));
    item.setName(org.getName());
    item.setCode(org.getCode());
    item.setSort(String.valueOf(org.getSort()));
    item.setStatus(String.valueOf(org.getStatus()));
    item.setCreatedBy(String.valueOf(org.getCreatedBy()));
    item.setUpdatedBy(String.valueOf(org.getUpdatedBy()));
    item.setCreatedAt(DateText.format(org.getCreatedAt()));
    item.setUpdatedAt(DateText.format(org.getUpdatedAt()));
    return item;
  }

  private OrgNode toNode(SysOrg org, Map<Long, List<SysOrg>> byParent) {
    OrgNode node = new OrgNode();
    node.setId(String.valueOf(org.getId()));
    node.setParentId(String.valueOf(org.getParentId()));
    node.setName(org.getName());
    node.setCode(org.getCode());
    node.setSort(String.valueOf(org.getSort()));
    node.setStatus(String.valueOf(org.getStatus()));
    node.setCreatedBy(String.valueOf(org.getCreatedBy()));
    node.setUpdatedBy(String.valueOf(org.getUpdatedBy()));
    node.setCreatedAt(DateText.format(org.getCreatedAt()));
    node.setUpdatedAt(DateText.format(org.getUpdatedAt()));
    // 子节点递归组装（父缺失的保留在根，不静默丢弃）；分组保留查询顺序
    List<OrgNode> children = new ArrayList<>();
    for (SysOrg child : byParent.getOrDefault(org.getId(), List.of())) {
      children.add(toNode(child, byParent));
    }
    node.setChildren(children);
    return node;
  }
}
