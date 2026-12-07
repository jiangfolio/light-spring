package io.github.jiangbyte.light.demoservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** demoservice 启动入口。 */
@SpringBootApplication(scanBasePackages = "io.github.jiangbyte.light.demoservice")
@EnableScheduling
public class DemoserviceApplication {

  public static void main(String[] args) {
    SpringApplication.run(DemoserviceApplication.class, args);
  }
}
