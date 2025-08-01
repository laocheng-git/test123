package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 参赛报名视图对象 biz_competition_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionApplyVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 团队ID
     */
    @ExcelProperty(value = "团队ID")
    private Long teamId;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 用户类型 0个人 1团队
     */
    @ExcelProperty(value = "用户类型 0个人 1团队")
    private Long userType;

    /**
     * 状态 0待审核 1通过 2驳回
     */
    private Long status;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 审核状态
     */
    private Long applyStatus;
    /**
     * 申请人ID
     */
    private Long applyUserId;

    /**
     * 赛事ID
     */
    private Long competitionId;

    /**
     * 参赛资料
     */
    private String informationFileUrl;
}
