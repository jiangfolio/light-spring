package io.github.jiangbyte.light.system.modular.dict.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.dict.entity.SysDict;

/**
 * 字典 Mapper。
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}
