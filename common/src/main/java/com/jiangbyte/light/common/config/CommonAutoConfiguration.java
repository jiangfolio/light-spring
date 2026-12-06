package com.jiangbyte.light.common.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** 扫描 common 组件并导入基础配置。 */
@Configuration
@ComponentScan("com.jiangbyte.light.common")
@Import(MybatisPlusConfig.class)
public class CommonAutoConfiguration {}
