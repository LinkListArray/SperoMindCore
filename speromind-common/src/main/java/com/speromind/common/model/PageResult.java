package com.speromind.common.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 分页响应结构
 * 与 Vben Admin 前端分页组件对接
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    
    /**
     * 当前页码
     */
    private Long pageNo;
    
    /**
     * 每页大小
     */
    private Long pageSize;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 数据列表
     */
    private List<T> list;

    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(
            page.getCurrent(),
            page.getSize(),
            page.getTotal(),
            page.getRecords()
        );
    }

    public static <T> PageResult<T> of(Long pageNo, Long pageSize, Long total, List<T> list) {
        return new PageResult<>(pageNo, pageSize, total, list);
    }

    public static <T> PageResult<T> empty(Long pageNo, Long pageSize) {
        return new PageResult<>(pageNo, pageSize, 0L, List.of());
    }
}
