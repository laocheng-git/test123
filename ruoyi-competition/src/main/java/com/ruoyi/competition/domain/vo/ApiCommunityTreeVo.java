package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ApiCommunityTreeVo {

    /**
     * 评论ID
     */
    private Long id;
    /**
     * 赛事ID
     */
    private Long competitionId;

    /**
     * 评论人
     */
    private Long commentUserId;

    /**
     * 评论人名称
     */
    private String commentUserName;

    /**
     * 评论时间
     */
    private Date commentTime;

    /**
     * 评论内容
     */
    private String commentContent;

    /**
     * 点赞人数
     */
    private Long likeNum;

    /**
     * 评论人数
     */
    private Long commentNum;

    /**
     * 子评论列表
     */
    private List<BizEcoCommunityVo> childrenList;

    /**
     * 是否收藏
     */
    private Boolean isCollect = false;
    private Long collectId;

    /**
     * 是否点赞
     */
    private Boolean isLike = false;
    private Long likeId;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 子评论条数
     */
    private Long childCommentNum;

    /**
     * 收藏人数
     */
    private Long collectNum;
}
