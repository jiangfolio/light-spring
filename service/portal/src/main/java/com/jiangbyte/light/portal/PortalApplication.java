package com.jiangbyte.light.portal;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** portal 门户端启动入口。 */
@SpringBootApplication(scanBasePackages = "com.jiangbyte.light")
@MapperScan("com.jiangbyte.light.portal.**.mapper")
public class PortalApplication {

  public static void main(String[] args) {
    SpringApplication.run(PortalApplication.class, args);
  }
}
