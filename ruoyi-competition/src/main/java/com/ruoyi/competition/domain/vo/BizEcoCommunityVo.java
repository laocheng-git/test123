package com.ruoyi.competition.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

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
     * 赛事ID
     */
    @ExcelProperty(value = "赛事ID")
    private Long competitionId;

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
    private Long levelNum;
}
