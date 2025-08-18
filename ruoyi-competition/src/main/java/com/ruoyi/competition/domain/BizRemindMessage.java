package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 消息提醒对象 biz_remind_message
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_remind_message")
public class BizRemindMessage extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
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
    /**
     * 消息接收人ID
     */
    private Long userId;
    /**
     * 消息类型 0用户消息
     */
    private Long bizType;
    /**
     * 业务数据ID
     */
    private Long bizId;

    /**
     * 消息模块
     */
    private Long moduleId;
    /**
     * 消息模块名称
     */
    private String moduleName;
    /**
     * 消息标题
     */
    private String title;

}
