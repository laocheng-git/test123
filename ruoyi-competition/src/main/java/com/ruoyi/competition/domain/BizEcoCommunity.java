package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 生态社区对象 biz_eco_community
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_eco_community")
public class BizEcoCommunity extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 业务ID
     */
    private Long bizId;
    /**
     * 评论人
     */
    private Long commentUserId;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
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
     * 关联上级评论ID
     */
    private Long parentId;
    /**
     * 评论层级
     */
    private Long levelNum;
    /**
     * 下一级评论json存储 存储最新5条
     */
    private String childCommentJson;
    /**
     * 类型 0 竞赛社区
     */
    private Long bizType;
    /**
     * 评论人名称
     */
    private String commentUserName;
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
