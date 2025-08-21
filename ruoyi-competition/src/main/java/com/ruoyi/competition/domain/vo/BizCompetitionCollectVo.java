package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 赛事收藏视图对象 biz_competition_collect
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionCollectVo implements Serializable {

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
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 数据类型 0赛事收藏 1评论收藏
     */
    @ExcelProperty(value = "数据类型 0赛事收藏 1评论收藏")
    private Long bizType;



    /**
     * 内容JSON
     */
    @ExcelProperty(value = "内容JSON")
    private String bizContentJson;


}
