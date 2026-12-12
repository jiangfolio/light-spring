package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.notice.adapter.repository.INoticeRepository;
import io.github.jiangbyte.light.system.domain.notice.model.entity.NoticeEntity;
import io.github.jiangbyte.light.system.infrastructure.convert.NoticePoConvert;
import io.github.jiangbyte.light.system.infrastructure.dao.notice.SysNoticeMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.notice.po.SysNotice;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 通知公告仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class NoticeRepository implements INoticeRepository {

    private static final int CHUNK = 500;

    private final SysNoticeMapper mapper;
    private final NoticePoConvert convert;

    @Override
    public long save(NoticeEntity notice) {
        SysNotice po = convert.toPo(notice);
        mapper.insert(po);
        return po.getId();
    }

    @Override
    public NoticeEntity findById(long id) {
        SysNotice po = mapper.selectById(id);
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public List<NoticeEntity> findByIds(List<Long> ids) {
        List<NoticeEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.selectByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())))
                    .forEach(po -> result.add(convert.toEntity(po)));
        }
        return result;
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public PageResult<NoticeEntity> pageAdmin(
            long page, long pageSize, String side, String title, Integer type, Integer status) {
        LambdaQueryWrapper<SysNotice> wrapper =
                new LambdaQueryWrapper<SysNotice>()
                        .eq(SysNotice::getSide, side)
                        .like(StrUtil.isNotBlank(title), SysNotice::getTitle, title)
                        .eq(type != null, SysNotice::getType, type)
                        .eq(status != null, SysNotice::getStatus, status)
                        .orderByAsc(SysNotice::getSort)
                        .orderByDesc(SysNotice::getPublishAt)
                        .orderByDesc(SysNotice::getCreatedAt);
        return page(wrapper, page, pageSize);
    }

    @Override
    public PageResult<NoticeEntity> pagePublished(
            long page, long pageSize, String side, String title, Integer type) {
        LambdaQueryWrapper<SysNotice> wrapper =
                new LambdaQueryWrapper<SysNotice>()
                        .eq(SysNotice::getStatus, 1)
                        .eq(SysNotice::getSide, side)
                        .like(StrUtil.isNotBlank(title), SysNotice::getTitle, title)
                        .eq(type != null, SysNotice::getType, type)
                        .orderByAsc(SysNotice::getSort)
                        .orderByDesc(SysNotice::getPublishAt)
                        .orderByDesc(SysNotice::getCreatedAt);
        return page(wrapper, page, pageSize);
    }

    private PageResult<NoticeEntity> page(
            LambdaQueryWrapper<SysNotice> wrapper, long page, long pageSize) {
        Page<SysNotice> result = mapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(convert::toEntity).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public void updateBasic(
            long id,
            String title,
            String content,
            Integer type,
            String side,
            Integer sort,
            String remark,
            long operator) {
        SysNotice patch = new SysNotice();
        patch.setId(id);
        patch.setTitle(title);
        patch.setContent(content);
        patch.setType(type);
        patch.setSide(side);
        patch.setSort(sort);
        patch.setRemark(remark);
        patch.setUpdatedBy(operator);
        mapper.updateById(patch);
    }

    @Override
    public void updateStatus(
            long id, int status, LocalDateTime publishAt, boolean clearPublishAt, long operator) {
        LambdaUpdateWrapper<SysNotice> update =
                new LambdaUpdateWrapper<SysNotice>()
                        .eq(SysNotice::getId, id)
                        .set(SysNotice::getStatus, status)
                        .set(SysNotice::getUpdatedBy, operator);
        if (publishAt != null) {
            update.set(SysNotice::getPublishAt, publishAt);
        } else if (clearPublishAt) {
            update.set(SysNotice::getPublishAt, null);
        }
        mapper.update(null, update);
    }
}
