package com.speromind.common.model;

import lombok.Data;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 基础查询参数
 * 统一分页、排序、关键字查询参数
 */
@Data
public class BaseQuery {

    /**
     * 当前页码，默认1
     */
    @Min(value = 1, message = "页码最小值为1")
    private Long pageNo = 1L;

    /**
     * 每页大小，默认20，最大200
     */
    @Min(value = 1, message = "每页大小最小值为1")
    @Max(value = 200, message = "每页大小最大值为200")
    private Long pageSize = 20L;

    /**
     * 关键字搜索（模糊匹配）
     */
    private String keyword;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序方向：ascend/descend
     */
    private String sortOrder;

    /**
     * 开始时间
     */
    private String beginTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 状态（通用）
     */
    private Integer status;
}
