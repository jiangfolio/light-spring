package com.jiangbyte.light.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** system 管理端启动入口。 */
@SpringBootApplication(scanBasePackages = "com.jiangbyte.light")
@MapperScan("com.jiangbyte.light.system.**.mapper")
public class SystemApplication {

  public static void main(String[] args) {
    SpringApplication.run(SystemApplication.class, args);
  }
}
