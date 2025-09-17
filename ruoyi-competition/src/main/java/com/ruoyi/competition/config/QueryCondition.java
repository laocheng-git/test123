package com.ruoyi.competition.config;

import lombok.Data;
import lombok.experimental.Accessors;


@Data
@Accessors(chain = true)
public class QueryCondition {
    private String field;   // 字段名
    private String op;      // 操作符
    private Object value;   // 条件值
    private String type;    // 数据类型
}
