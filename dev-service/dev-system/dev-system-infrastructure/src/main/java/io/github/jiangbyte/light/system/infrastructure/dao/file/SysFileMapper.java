package io.github.jiangbyte.light.system.infrastructure.dao.file;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.SysFile;

@Mapper

public interface SysFileMapper extends BaseMapper<SysFile> {
}
