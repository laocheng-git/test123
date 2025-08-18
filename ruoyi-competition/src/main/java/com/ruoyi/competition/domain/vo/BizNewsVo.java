package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 赛事新闻视图对象 biz_news
 *
 * @author ruoyi
 * @date 2025-07-30
 */
@Data
@ExcelIgnoreUnannotated
public class BizNewsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 新闻名称
     */
    @ExcelProperty(value = "新闻名称")
    private String newsName;

    /**
     * 所属赛事ID
     */
    @ExcelProperty(value = "所属赛事ID")
    private Long belongCompetitionId;

    /**
     * 所属赛事名称
     */
    @ExcelProperty(value = "所属赛事名称")
    private String belongCompetitionName;

    /**
     * 浏览量
     */
    @ExcelProperty(value = "浏览量")
    private Long viewNum;

    /**
     * 发布时间
     */
    @ExcelProperty(value = "发布时间")
    private Date publishTime;

    /**
     * 状态 0发布中 1已废弃
     */
    @ExcelProperty(value = "状态 0发布中 1已废弃")
    private Long status;
    /**
     * 新闻内容
     */
    private String content;

    /**
     * 发布日期
     */
    private String publishDateStr;

    /**
     * 赛事范围ID
     */
    private Long competitionScopeId;

}
