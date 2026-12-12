package io.github.jiangbyte.light.system.infrastructure.dao.dict.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统字典表 sys_dict（类型与项同表：parent_id=0 为类型，否则为项）。
 */
@Data
@TableName("sys_dict")
public class SysDict {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 父ID：0为字典类型，否则为类型ID
     */
    private Long parentId;

    /**
     * 字典编码；类型唯一，项冗余父编码
     */
    private String dictCode;

    private String label;

    /**
     * 类型固定空串；项取值
     */
    private String value;

    private Integer sort;
    private Integer status;
    private String remark;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
