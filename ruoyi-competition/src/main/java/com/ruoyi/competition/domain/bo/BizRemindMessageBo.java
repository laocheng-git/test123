package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 消息提醒业务对象 biz_remind_message
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizRemindMessageBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 消息内容
     */
    @NotBlank(message = "消息内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String messageContent;

    /**
     * 是否已读
     */
//    @NotNull(message = "是否已读不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long readFlag;

    /**
     * 消息接收人ID
     */
//    @NotNull(message = "消息接收人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 消息类型 0用户消息
     */
//    @NotNull(message = "消息类型 0用户消息不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 业务数据ID
     */
//    @NotNull(message = "业务数据ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

    /**
     * 消息模块
     */
//    @NotNull(message = "消息模块不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long moduleId;

    /**
     * 消息模块名称
     */
//    @NotBlank(message = "消息模块名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String moduleName;

    /**
     * 消息标题
     */
//    @NotBlank(message = "消息标题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String title;


}
