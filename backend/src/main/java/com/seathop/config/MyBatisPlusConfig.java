package com.seathop.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.seathop.mapper")
public class MyBatisPlusConfig {
}
