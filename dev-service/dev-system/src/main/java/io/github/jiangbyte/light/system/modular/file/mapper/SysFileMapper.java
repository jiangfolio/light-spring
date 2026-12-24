package io.github.jiangbyte.light.system.modular.file.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.file.entity.SysFile;

@Mapper

public interface SysFileMapper extends BaseMapper<SysFile> {
}
