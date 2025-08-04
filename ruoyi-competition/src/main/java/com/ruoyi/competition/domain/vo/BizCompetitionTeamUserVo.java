package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.annotation.Sensitive;
import com.ruoyi.common.convert.ExcelDictConvert;
import com.ruoyi.common.enums.SensitiveStrategy;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 参赛队伍成员视图对象 biz_competition_team_user
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionTeamUserVo implements Serializable {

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
     * 团队名称
     */
    @ExcelProperty(value = "团队名称")
    private String teamName;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 用户名称
     */
    @ExcelProperty(value = "用户名称")
    private String userName;

    /**
     * 是否队长 0否 1是
     */
    @ExcelProperty(value = "是否队长 0否 1是")
    private Long leader;

    /**
     * 用户性别
     */
    private String sex;

    /**
     * 手机号码
     */
    private String phoneNumber;

    /**
     * 部门
     */
    private String deptName;

    /**
     * 单位
     */
    private String company;
}
