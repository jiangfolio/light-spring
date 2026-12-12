package io.github.jiangbyte.light.system.modular.notice.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.notice.entity.SysNotice;

/**
 * 通知公告 Mapper。
 */
@Mapper
public interface SysNoticeMapper extends BaseMapper<SysNotice> {
}
