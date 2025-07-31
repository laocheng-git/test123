package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.Date;

/**
 * 首页返回数据
 */
@Data
public class HomeRespVO {

    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 赛事名称
     */
    private String competitionName;
    /**
     * 赛事类型ID
     */
    private Long typeId;
    /**
     * 赛事类型名称
     */
    private String typeName;
    /**
     * 队伍数量
     */
    private Long teamCount;
    /**
     * 人员数量
     */
    private Long userCount;
    /**
     * 赛事模式名称
     */
    private String modelTypeName;
    /**
     * 发布范围
     */
    private String publishScopeName;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 状态
     */
    private Long status;

    /**
     * 查看人数
     */
    private Long viewNum;

    /**
     * 消息数量
     */
    private Long messageNum;

    /**
     * 收藏人数
     */
    private Long collectNum;
}
