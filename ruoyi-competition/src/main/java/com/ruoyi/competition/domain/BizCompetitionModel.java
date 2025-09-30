package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 模型对象 biz_competition_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_model")
public class BizCompetitionModel extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 业务ID 人员ID/团队ID
     */
    private Long bizId;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 模型运行文件
     */
    private String runFileUrl;
    /**
     * 模型源代码文件
     */
    private String sourceFileUrl;
    /**
     * 比赛类型 0个人 1团队
     */
    private Long bizType;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 比赛成绩
     */
    private Double score;
    /**
     * 模型编码
     */
    private String modelCode;
    /**
     * 模型运行ID
     */
    private Long runFileId;
    /**
     * 模型运行文件名称
     */
    private String runFileName;
    /**
     * 模型源代码ID
     */
    private Long sourceFileId;
    /**
     * 模型源代码名称
     */
    private String sourceFileName;
    /**
     * 业务名称
     */
    private String bizName;
    /**
     * 赛事信息JSON存储
     */
    private String competitionJson;
    /**
     * 赛事名称
     */
    private String competitionName;
    /**
     * 赛事类型ID
     */
    private Long competitionTypeId;

    /**
     * 成员信息JSON存储
     */
    private String memberJson;


    /**
     * 赛事创建人ID
     */
    private Long competitionApplyUserId;

    /**
     * 模型作品链接
     */
    private String modelFileUrl;
    /**
     * 模型作品用户名
     */
    private String modelFileUserName;
    /**
     * 模型作品密码
     */
    private String modelFilePassword;
    /**
     * 模型作品文件Hash
     */
    private String modelFileHash;

    /**
     * 模型作品备注
     */
    private String modelFileRemark;

    private String autoScoreDirPath;
    private String autoScoreTaskId;
    private Long autoScoreTaskStatus;
    private String autoScoreTaskResult;
    private String autoScoreRemark;
    private String autoScoreCallback;
    /**
     * 反作弊状态
     */
    private Long antiCheatStatus;
    /**
     * 反作弊请求参数
     */
    private String antiCheatReq;
    /**
     * 反作弊请求返回
     */
    private String antiCheatResp;
    /**
     * 反作弊回调
     */
    private String antiCheatCallback;
    /**
     * 反作弊任务ID
     */
    private String antiCheatJobId;

}
