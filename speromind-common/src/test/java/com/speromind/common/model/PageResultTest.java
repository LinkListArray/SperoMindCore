package com.speromind.common.model;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * PageResult 分页响应测试
 */
@DisplayName("PageResult 分页响应测试")
class PageResultTest {

    @Test
    @DisplayName("测试从MyBatis Plus分页创建")
    void testFromMyBatisPage() {
        // 准备测试数据
        List<String> records = Arrays.asList("item1", "item2", "item3");
        IPage<String> mybatisPage = new Page<>(1, 10, 30);
        mybatisPage.setRecords(records);
        
        // 创建PageResult
        PageResult<String> pageResult = PageResult.of(mybatisPage);
        
        // 验证结果
        assertEquals(30L, pageResult.getTotal());
        assertEquals(3, pageResult.getRecords().size());
        assertEquals(1, pageResult.getCurrent());
        assertEquals(10, pageResult.getSize());
        assertEquals(3, pageResult.getPages());
        assertEquals(records, pageResult.getRecords());
    }

    @Test
    @DisplayName("测试手动创建分页结果")
    void testManualCreate() {
        List<String> records = Arrays.asList("a", "b", "c");
        
        PageResult<String> pageResult = PageResult.builder()
                .records(records)
                .total(100L)
                .current(2)
                .size(10)
                .pages(10)
                .build();
        
        assertEquals(100L, pageResult.getTotal());
        assertEquals(3, pageResult.getRecords().size());
        assertEquals(2, pageResult.getCurrent());
        assertEquals(10, pageResult.getSize());
        assertEquals(10, pageResult.getPages());
    }

    @Test
    @DisplayName("测试空分页结果")
    void testEmptyPageResult() {
        PageResult<String> pageResult = PageResult.empty();
        
        assertEquals(0L, pageResult.getTotal());
        assertTrue(pageResult.getRecords().isEmpty());
        assertEquals(1, pageResult.getCurrent());
        assertEquals(10, pageResult.getSize());
        assertEquals(0, pageResult.getPages());
    }

    @Test
    @DisplayName("测试分页计算")
    void testPageCalculation() {
        // 测试第一页
        PageResult<String> firstPage = PageResult.builder()
                .records(Arrays.asList("item1"))
                .total(25L)
                .current(1)
                .size(10)
                .build();
        
        assertEquals(3, firstPage.getPages());
        
        // 测试最后一页
        PageResult<String> lastPage = PageResult.builder()
                .records(Arrays.asList("item25"))
                .total(25L)
                .current(3)
                .size(10)
                .build();
        
        assertEquals(3, lastPage.getPages());
        
        // 测试刚好整除的情况
        PageResult<String> exactPage = PageResult.builder()
                .records(Arrays.asList("item1", "item2"))
                .total(20L)
                .current(2)
                .size(10)
                .build();
        
        assertEquals(2, exactPage.getPages());
    }

    @Test
    @DisplayName("测试Builder模式")
    void testBuilderPattern() {
        List<String> records = Arrays.asList("test");
        
        PageResult<String> pageResult = PageResult.builder()
                .records(records)
                .total(50L)
                .current(1)
                .size(20)
                .build();
        
        assertNotNull(pageResult);
        assertEquals(records, pageResult.getRecords());
        assertEquals(50L, pageResult.getTotal());
        assertEquals(1, pageResult.getCurrent());
        assertEquals(20, pageResult.getSize());
        assertEquals(3, pageResult.getPages()); // 50/20 = 2.5 -> 3页
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        PageResult<String> pageResult = PageResult.builder()
                .records(Arrays.asList("test"))
                .total(10L)
                .current(1)
                .size(5)
                .build();
        
        String resultString = pageResult.toString();
        
        assertTrue(resultString.contains("total=10"));
        assertTrue(resultString.contains("current=1"));
        assertTrue(resultString.contains("size=5"));
        assertTrue(resultString.contains("pages=2"));
    }
}
