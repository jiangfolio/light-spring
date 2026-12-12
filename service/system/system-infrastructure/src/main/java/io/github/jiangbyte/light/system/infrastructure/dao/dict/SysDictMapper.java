package io.github.jiangbyte.light.system.infrastructure.dao.dict;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.dict.po.SysDict;

/**
 * 字典 Mapper。
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {
}
