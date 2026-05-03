package com.work.restaurant.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@MapperScan("com.work.restaurant.module.*.mapper")
@EnableTransactionManagement
public class MyBatisConfig {
}
