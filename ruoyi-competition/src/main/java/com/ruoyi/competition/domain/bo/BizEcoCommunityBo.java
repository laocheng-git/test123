package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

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
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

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
     * 评论层级
     */
    @NotNull(message = "评论层级不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long levelNum;

    /**
     * 下一级评论json存储 存储最新5条
     */
    @NotBlank(message = "下一级评论json存储 存储最新5条不能为空", groups = { AddGroup.class, EditGroup.class })
    private String childCommentJson;

    /**
     * 类型 0 竞赛社区
     */
    @NotNull(message = "类型 0 竞赛社区不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 评论人名称
     */
    @NotBlank(message = "评论人名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String commentUserName;

    /**
     * 头像URL
     */
    @NotBlank(message = "头像URL不能为空", groups = { AddGroup.class, EditGroup.class })
    private String avatarUrl;

    /**
     * 子评论条数
     */
    @NotNull(message = "子评论条数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long childCommentNum;

    /**
     * 收藏人数
     */
    private Long collectNum;
}
