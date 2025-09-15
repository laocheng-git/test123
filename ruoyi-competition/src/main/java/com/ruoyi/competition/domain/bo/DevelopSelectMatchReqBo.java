package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author zhangyd
 */
@Data
public class DevelopSelectMatchReqBo {

    /**
     * 技术专长
     */
    @NotEmpty(message = "技术专长不能为空")
    private String technicalAdvantage;

    /**
     * 领域专长
     */
    @NotEmpty(message = "所属领域不能为空")
    private String fieldAdvantage;

    /**
     * 用户点位
     */
    @NotNull(message = "发布范围不能为空")
    private Long location;

    /**
     * 姓名
     */
    private String userName;


    /**
     * 用户性别
     */
    private Long sex;

    /**
     * 单位
     */
    private Long unitId;

    /**
     * 部门
     */
    private Long deptId;
}
