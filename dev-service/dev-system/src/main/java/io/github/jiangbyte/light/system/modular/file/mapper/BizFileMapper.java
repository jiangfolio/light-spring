package io.github.jiangbyte.light.system.modular.file.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.modular.file.entity.BizFile;

/**
 * biz_file Mapper（管理端文件列表 source=biz）。
 */
@Mapper
public interface BizFileMapper extends BaseMapper<BizFile> {
}
