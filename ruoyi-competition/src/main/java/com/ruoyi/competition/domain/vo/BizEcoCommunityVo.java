package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 生态社区视图对象 biz_eco_community
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizEcoCommunityVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 业务ID
     */
    @ExcelProperty(value = "业务ID")
    private Long bizId;

    /**
     * 评论人
     */
    @ExcelProperty(value = "评论人")
    private Long commentUserId;

    /**
     * 评论时间
     */
    @ExcelProperty(value = "评论时间")
    private Date commentTime;

    /**
     * 评论内容
     */
    @ExcelProperty(value = "评论内容")
    private String commentContent;

    /**
     * 点赞人数
     */
    @ExcelProperty(value = "点赞人数")
    private Long likeNum;

    /**
     * 关联上级评论ID
     */
    @ExcelProperty(value = "关联上级评论ID")
    private Long parentId;

    /**
     * 评论层级
     */
    @ExcelProperty(value = "评论层级")
    private Long levelNum;

    /**
     * 下一级评论json存储 存储最新5条
     */
    @ExcelProperty(value = "下一级评论json存储 存储最新5条")
    private String childCommentJson;

    /**
     * 类型 0 竞赛社区
     */
    @ExcelProperty(value = "类型 0 竞赛社区")
    private Long bizType;

    /**
     * 评论人名称
     */
    @ExcelProperty(value = "评论人名称")
    private String commentUserName;

    /**
     * 头像URL
     */
    @ExcelProperty(value = "头像URL")
    private String avatarUrl;

    /**
     * 子评论条数
     */
    @ExcelProperty(value = "子评论条数")
    private Long childCommentNum;

    /**
     * 收藏人数
     */
    private Long collectNum;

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
}
