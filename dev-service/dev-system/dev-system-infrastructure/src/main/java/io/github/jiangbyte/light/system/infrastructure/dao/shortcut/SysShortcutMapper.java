package io.github.jiangbyte.light.system.infrastructure.dao.shortcut;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.shortcut.po.SysShortcut;

/**
 * 用户快捷入口 Mapper。
 */
@Mapper
public interface SysShortcutMapper extends BaseMapper<SysShortcut> {
}
