package com.ruoyi.competition.domain.bo;

import lombok.Data;

/**
 * @author zhangyd
 */
@Data
public class DevelopSelectMatchReqBo {

    /**
     * 技术专长
     */
    private String technicalAdvantage;

    /**
     * 领域专长
     */
    private String fieldAdvantage;

    /**
     * 用户点位
     */
    private String location;

    /**
     * 姓名
     */
    private String userName;


    /**
     * 用户性别
     */
    private String sex;

    /**
     * 单位
     */
    private String workPlace;

    /**
     * 部门
     */
    private String deptName;
}
