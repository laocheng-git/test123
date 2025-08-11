package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.entity.SysUser;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 模型视图对象 biz_comment_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionTeamModelVo implements Serializable {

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
     * 团队ID
     */
    @ExcelProperty(value = "团队ID")
    private Long teamId;
    /**
     * 队伍名称
     */
    private String teamName;

    /**
     * 模型运行文件
     */
    @ExcelProperty(value = "模型运行文件")
    private String runFileUrl;

    /**
     * 模型源代码文件
     */
    @ExcelProperty(value = "模型源代码文件")
    private String sourceFileUrl;


    /**
     * 比赛类型 0个人 1团队
     */
    @ExcelProperty(value = "比赛类型 0个人 1团队")
    private Long bizType;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date submitTime;

    /**
     * 比赛成绩
     */
    @ExcelProperty(value = "比赛成绩")
    private Double score;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 团队信息
     */
//    private BizCompetitionTeamVo teamVo;
    /**
     * 团队成员信息
     */
    private List<SysUser> teamUserVos;
}
