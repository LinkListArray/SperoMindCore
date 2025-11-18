package com.speromind.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * 测试控制器
 * 用于验证 HikariCP 迁移
 */
@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    @Autowired
    private DataSource dataSource;

    @GetMapping("/datasource")
    public String testDataSource() {
        try {
            String dataSourceType = dataSource.getClass().getSimpleName();
            String dataSourceClass = dataSource.getClass().getName();
            
            // 测试连接
            try (Connection connection = dataSource.getConnection()) {
                boolean isValid = !connection.isClosed();
                return String.format("数据源类型: %s<br>完整类名: %s<br>连接测试: %s", 
                    dataSourceType, dataSourceClass, isValid ? "成功" : "失败");
            }
        } catch (Exception e) {
            return "数据源测试失败: " + e.getMessage();
        }
    }
}
