package io.github.jiangbyte.light.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * system 管理端启动入口。
 */
@SpringBootApplication(scanBasePackages = "io.github.jiangbyte.light")
@MapperScan({
    "io.github.jiangbyte.light.system.**.mapper",
    "io.github.jiangbyte.light.system.infrastructure.dao"
})
@EnableScheduling
public class SystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
