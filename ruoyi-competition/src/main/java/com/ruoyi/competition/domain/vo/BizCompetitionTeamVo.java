package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.vo.BizSysTeamUserVo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 参赛队伍视图对象 biz_competition_team
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionTeamVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 团队名称
     */
    @ExcelProperty(value = "团队名称")
    private String teamName;

    /**
     * 团队描述
     */
    @ExcelProperty(value = "团队描述")
    private String teamDesc;

    /**
     * 领导userId
     */
    @ExcelProperty(value = "领导userId")
    private Long leaderUserId;

    /**
     * 队长名称
     */
    @ExcelProperty(value = "队长名称")
    private String leaderUserName;

    /**
     * 团队人数
     */
    @ExcelProperty(value = "团队人数")
    private Long teamNum;


    private Long isLeader = 0L;

    /**
     * 队员信息
     */
    private List<BizSysTeamUserVo> teamMemberList;

}
