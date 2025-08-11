package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.entity.SysUser;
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
public class CompetitionTeamDetailVo implements Serializable {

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
     * 队长ID
     */
    private Long leaderUserId;

    private String leaderUserName;

    private List<SysUser> teamMembers;
    /**
     * 模型作品
     */
    private BizCompetitionModelVo model;
}
