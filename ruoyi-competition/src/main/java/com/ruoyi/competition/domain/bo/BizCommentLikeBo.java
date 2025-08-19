package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 评论点赞业务对象 biz_comment_like
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCommentLikeBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

    /**
     * 评论ID
     */
    @NotNull(message = "评论ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long commentId;

    /**
     * 业务类型 0赛事
     */
    @NotNull(message = "业务类型 0赛事不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;


    private Long userId;
}
