package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 消息提醒对象 biz_remind_message
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_remind_message")
public class BizRemindMessage extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 消息内容
     */
    private String messageContent;
    /**
     * 是否已读
     */
    private Long readFlag;

}
