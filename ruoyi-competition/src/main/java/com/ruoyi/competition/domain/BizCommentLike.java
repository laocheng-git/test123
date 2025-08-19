package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论点赞对象 biz_comment_like
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_comment_like")
public class BizCommentLike extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id" , type = IdType.AUTO)
    private Long id;
    /**
     * 业务ID
     */
    private Long bizId;
    /**
     * 评论ID
     */
    private Long commentId;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 业务类型 0赛事
     */
    private Long bizType;

    private Long userId;

}
