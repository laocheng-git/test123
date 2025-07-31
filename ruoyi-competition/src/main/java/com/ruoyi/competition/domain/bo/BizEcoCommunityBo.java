package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 生态社区业务对象 biz_eco_community
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizEcoCommunityBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 评论人
     */
    @NotNull(message = "评论人不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long commentUserId;

    /**
     * 评论时间
     */
    @NotNull(message = "评论时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date commentTime;

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String commentContent;

    /**
     * 点赞人数
     */
    @NotNull(message = "点赞人数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long likeNum;

    /**
     * 关联上级评论ID
     */
    @NotNull(message = "关联上级评论ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long parentId;

    /**
     * 层级数
     */
    private Long levelNum;


}
