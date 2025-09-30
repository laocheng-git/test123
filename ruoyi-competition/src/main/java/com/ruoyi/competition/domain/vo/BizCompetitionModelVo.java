package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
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
public class BizCompetitionModelVo implements Serializable {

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
     * 业务ID 人员ID/团队ID
     */
    @ExcelProperty(value = "业务ID 人员ID/团队ID")
    private Long bizId;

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
    @ExcelProperty(value = "模型编码")
    private String modelCode;

    /**
     * 模型运行ID
     */
    @ExcelProperty(value = "模型运行ID")
    private Long runFileId;

    /**
     * 模型运行文件名称
     */
    @ExcelProperty(value = "模型运行文件名称")
    private String runFileName;

    /**
     * 模型源代码ID
     */
    @ExcelProperty(value = "模型源代码ID")
    private Long sourceFileId;

    /**
     * 模型源代码名称
     */
    @ExcelProperty(value = "模型源代码名称")
    private String sourceFileName;

    /**
     * 业务名称
     */
    @ExcelProperty(value = "业务名称")
    private String bizName;

    /**
     * 赛事信息JSON存储
     */
    @ExcelProperty(value = "赛事信息JSON存储")
    private String competitionJson;

    /**
     * 赛事名称
     */
    @ExcelProperty(value = "赛事名称")
    private String competitionName;

    /**
     * 赛事类型ID
     */
    @ExcelProperty(value = "赛事类型ID")
    private Long competitionTypeId;

    private String typeName;
    private String modelTypeName;

    /**
     * 参赛人员信息
     */
    @ExcelProperty(value = "参赛人员信息")
    private String memberJson;

    private BizSysUserVo submitPersonData;
    private BizCompetitionTeamVo submitTeamData;
    private List<BizSysUserVo> teamMemberList;



    /**
     * 赛事创建人ID
     */
    private Long competitionApplyUserId;

    /**
     * 模型作品链接
     */
    @ExcelProperty(value = "模型作品链接")
    private String modelFileUrl;

    /**
     * 模型作品用户名
     */
    @ExcelProperty(value = "模型作品用户名")
    private String modelFileUserName;

    /**
     * 模型作品密码
     */
    @ExcelProperty(value = "模型作品密码")
    private String modelFilePassword;

    /**
     * 模型作品备注
     */
    private String modelFileRemark;


    private String modelFileHash;

    /**
     * 自动评分失败原因
     */
    private String autoScoreRemark;

    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 反作弊状态
     */
    @ExcelProperty(value = "反作弊状态")
    private Long antiCheatStatus;

    /**
     * 反作弊请求参数
     */
    @ExcelProperty(value = "反作弊请求参数")
    private String antiCheatReq;

    /**
     * 反作弊请求返回
     */
    @ExcelProperty(value = "反作弊请求返回")
    private String antiCheatResp;

    /**
     * 反作弊回调
     */
    @ExcelProperty(value = "反作弊回调")
    private String antiCheatCallback;

    /**
     * 反作弊任务ID
     */
    @ExcelProperty(value = "反作弊任务ID")
    private String antiCheatJobId;


}
