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
 * 赛事新闻对象 biz_news
 *
 * @author ruoyi
 * @date 2025-07-30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_news")
public class BizNews extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 新闻名称
     */
    private String newsName;
    /**
     * 所属赛事ID
     */
    private Long belongCompetitionId;
    /**
     * 所属赛事名称
     */
    private String belongCompetitionName;
    /**
     * 浏览量
     */
    private Long viewNum;
    /**
     * 发布时间
     */
    private Date publishTime;
    /**
     * 状态 0发布中 1已废弃
     */
    private Long status;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 新闻内容
     */
    private String content;
    /**
     * 赛事范围ID
     */
    private Long competitionScopeId;

}
