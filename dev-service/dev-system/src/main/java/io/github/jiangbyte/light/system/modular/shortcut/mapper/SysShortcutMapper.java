package io.github.jiangbyte.light.system.modular.shortcut.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.shortcut.entity.SysShortcut;

/**
 * 用户快捷入口 Mapper。
 */
@Mapper
public interface SysShortcutMapper extends BaseMapper<SysShortcut> {
}
