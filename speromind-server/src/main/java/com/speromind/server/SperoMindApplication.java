package com.speromind.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * SperoMind 主启动类
 */
@SpringBootApplication(scanBasePackages = "com.speromind", exclude = DataSourceAutoConfiguration.class)
// @MapperScan("com.speromind.system.mapper")
@EnableTransactionManagement
public class SperoMindApplication {

    public static void main(String[] args) {
        SpringApplication.run(SperoMindApplication.class, args);
    }
}
