package com.speromind.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.speromind.common.model.BaseQuery;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

/**
 * QueryWrapper 工具类
 * 统一构建查询条件
 */
public class QueryWrapperUtils {

    /**
     * 构建基础查询条件
     * @param query 查询参数
     * @param entityClass 实体类
     * @return QueryWrapper
     */
    public static <T> QueryWrapper<T> buildWrapper(BaseQuery query, Class<T> entityClass) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        
        // 关键字模糊查询 - 这里默认查询name、title、code等常用字段
        if (StringUtils.isNotBlank(query.getKeyword())) {
            wrapper.and(w -> w
                .like("name", query.getKeyword())
                .or()
                .like("title", query.getKeyword())
                .or()
                .like("code", query.getKeyword())
                .or()
                .like("username", query.getKeyword())
                .or()
                .like("nickname", query.getKeyword())
            );
        }
        
        // 状态查询
        if (query.getStatus() != null) {
            wrapper.eq("status", query.getStatus());
        }
        
        // 时间范围查询
        if (StringUtils.isNotBlank(query.getBeginTime())) {
            wrapper.ge("create_time", query.getBeginTime());
        }
        if (StringUtils.isNotBlank(query.getEndTime())) {
            wrapper.le("create_time", query.getEndTime());
        }
        
        // 排序
        if (StringUtils.isNotBlank(query.getSortField())) {
            String orderField = camelToSnake(query.getSortField());
            if ("ascend".equals(query.getSortOrder())) {
                wrapper.orderByAsc(orderField);
            } else if ("descend".equals(query.getSortOrder())) {
                wrapper.orderByDesc(orderField);
            } else {
                // 默认降序
                wrapper.orderByDesc(orderField);
            }
        } else {
            // 默认按创建时间降序
            wrapper.orderByDesc("create_time");
        }
        
        return wrapper;
    }

    /**
     * 驼峰转下划线
     */
    private static String camelToSnake(String camelCase) {
        if (StringUtils.isBlank(camelCase)) {
            return camelCase;
        }
        return camelCase.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }

    /**
     * 添加自定义条件
     */
    public static <T> QueryWrapper<T> addCondition(QueryWrapper<T> wrapper, String column, Object value) {
        if (!ObjectUtils.isEmpty(value)) {
            wrapper.eq(column, value);
        }
        return wrapper;
    }

    /**
     * 添加模糊查询条件
     */
    public static <T> QueryWrapper<T> addLikeCondition(QueryWrapper<T> wrapper, String column, String value) {
        if (StringUtils.isNotBlank(value)) {
            wrapper.like(column, value);
        }
        return wrapper;
    }
}
