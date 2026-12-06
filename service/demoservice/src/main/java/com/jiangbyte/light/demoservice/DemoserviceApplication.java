package com.jiangbyte.light.demoservice;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** demoservice 启动入口。 */
@SpringBootApplication(scanBasePackages = "com.jiangbyte.light")
@MapperScan("com.jiangbyte.light.demoservice.**.mapper")
public class DemoserviceApplication {

  public static void main(String[] args) {
    SpringApplication.run(DemoserviceApplication.class, args);
  }
}
