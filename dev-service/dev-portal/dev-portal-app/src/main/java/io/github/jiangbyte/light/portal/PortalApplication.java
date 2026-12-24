package io.github.jiangbyte.light.portal;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * portal 门户端启动入口。
 */
@SpringBootApplication(scanBasePackages = "io.github.jiangbyte.light")
@MapperScan({
    "io.github.jiangbyte.light.portal.**.mapper",
    "io.github.jiangbyte.light.portal.infrastructure.dao"
})
@EnableScheduling
public class PortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalApplication.class, args);
    }
}
