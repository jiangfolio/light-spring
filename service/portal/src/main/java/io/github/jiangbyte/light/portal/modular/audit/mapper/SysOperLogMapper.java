package io.github.jiangbyte.light.portal.modular.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import org.apache.ibatis.annotations.Select;

/** 操作审计日志数据访问。 */
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

  /** 锁定链尖取上一行哈希（FOR UPDATE）。 手写 SQL 原因：审计链写入依赖「SELECT ... FOR UPDATE」悲观锁防并发断链，ORM 条件构造器无法表达行锁。 */
  @Select("SELECT row_hash FROM sys_oper_log ORDER BY id DESC LIMIT 1 FOR UPDATE")
  String selectLastRowHashForUpdate();
}
