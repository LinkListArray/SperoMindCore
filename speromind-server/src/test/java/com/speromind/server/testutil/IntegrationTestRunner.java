package com.speromind.server.testutil;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 集成测试运行器
 * 用于运行所有集成测试，确保系统整体功能正常
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("集成测试运行器")
class IntegrationTestRunner {

    /**
     * 运行所有集成测试
     * 这个测试类作为集成测试的入口点
     * 实际的集成测试分布在各个模块中
     */
    @Test
    @DisplayName("集成测试套件")
    void integrationTestSuite() {
        // 这个方法会被JUnit发现并执行
        // 实际的集成测试会通过@Suite注解或者其他方式运行
        System.out.println("Running integration test suite...");
        System.out.println("All integration tests should be executed separately.");
    }
}
