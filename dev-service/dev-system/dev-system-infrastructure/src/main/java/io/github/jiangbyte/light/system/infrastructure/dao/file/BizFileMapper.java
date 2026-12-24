package io.github.jiangbyte.light.system.infrastructure.dao.file;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.file.po.BizFile;

/**
 * biz_file Mapper（管理端文件列表 source=biz）。
 */
@Mapper
public interface BizFileMapper extends BaseMapper<BizFile> {
}
