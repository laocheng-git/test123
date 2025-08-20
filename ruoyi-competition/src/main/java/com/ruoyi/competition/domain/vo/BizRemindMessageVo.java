package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息提醒视图对象 biz_remind_message
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizRemindMessageVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 消息内容
     */
    @ExcelProperty(value = "消息内容")
    private String messageContent;

    /**
     * 是否已读
     */
    @ExcelProperty(value = "是否已读")
    private Long readFlag;

    /**
     * 消息接收人ID
     */
    @ExcelProperty(value = "消息接收人ID")
    private Long userId;

    /**
     * 消息类型 0用户消息
     */
    @ExcelProperty(value = "消息类型 0用户消息")
    private Long bizType;

    /**
     * 业务数据ID
     */
    @ExcelProperty(value = "业务数据ID")
    private Long bizId;


    /**
     * 消息模块
     */
    @ExcelProperty(value = "消息模块")
    private Long moduleId;

    /**
     * 消息模块名称
     */
    @ExcelProperty(value = "消息模块名称")
    private String moduleName;

    /**
     * 消息标题
     */
    @ExcelProperty(value = "消息标题")
    private String title;

    /**
     * 创建时间
     */
    private Date createTime;
}
