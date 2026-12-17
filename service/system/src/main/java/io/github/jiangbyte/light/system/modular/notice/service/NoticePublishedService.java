package io.github.jiangbyte.light.system.modular.notice.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.system.modular.notice.param.NoticeDetailParam;
import io.github.jiangbyte.light.system.modular.notice.result.NoticeResult;
import io.github.jiangbyte.light.system.modular.notice.param.NoticePublishedPageParam;
import io.github.jiangbyte.light.system.modular.notice.entity.SysNotice;
import io.github.jiangbyte.light.system.modular.notice.mapper.SysNoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 已发布公告只读视图：固定 status=1。
 */
@Service
@RequiredArgsConstructor
public class NoticePublishedService {

    private final SysNoticeMapper noticeMapper;
    private final NoticeService noticeService;

    /**
     * 已发布公告详情（非已发布按不存在处理；屏蔽操作人 ID）。
     */
    public NoticeResult detail(NoticeDetailParam query) {
        // 1. 取公告并校验为已发布
        long id = query.getId();
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw BizException.of(404, "公告不存在");
        }
        return noticeService.toPublishedInfo(notice);
    }

    /**
     * 已发布公告分页（固定 status=1；side 缺省 admin；排序 sort 升序 + 发布时间倒序）。
     */
    public PageResult<NoticeResult> page(NoticePublishedPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. side 缺省 admin（对齐 gozero），type 枚举校验
        String side = StrUtil.blankToDefault(StrUtil.trimToEmpty(query.getSide()), "admin");
        Integer type = null;
        if (query.getType() != null) {
            int t = (query.getType() == null ? 1 : query.getType());
            if (t != 1 && t != 2) {
                throw BizException.badRequest("类型无效");
            }
            type = t;
        }
        // 3. 组装过滤条件（固定已发布）
        LambdaQueryWrapper<SysNotice> wrapper =
                new LambdaQueryWrapper<SysNotice>()
                        .eq(SysNotice::getStatus, 1)
                        .eq(SysNotice::getSide, side)
                        .like(StrUtil.isNotBlank(query.getTitle()), SysNotice::getTitle, query.getTitle())
                        .eq(type != null, SysNotice::getType, type)
                        .orderByAsc(SysNotice::getSort)
                        .orderByDesc(SysNotice::getPublishAt)
                        .orderByDesc(SysNotice::getCreatedAt);
        Page<SysNotice> result =
                noticeMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(noticeService::toPublishedInfo).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

}
