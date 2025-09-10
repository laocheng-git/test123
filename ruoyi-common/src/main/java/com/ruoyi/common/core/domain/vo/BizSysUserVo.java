package com.ruoyi.common.core.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 用户信息
 */
@Data
public class BizSysUserVo {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 手机号码
     */
    private String phoneNumber;

    /**
     * 用户性别
     */
    private String sex;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 单位
     */
    private String workPlace;

    /**
     * 技术专长
     */
    private String technicalAdvantage;

    /**
     * 领域专长
     */
    private String fieldAdvantage;

    /**
     * 账号
     */
    private String account;

    /**
     * 队伍ID
     */
    private Long teamUserId;

    /**
     * 用户点位
     */
    private String location;

    /**
     * 出生日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthDate;
}
