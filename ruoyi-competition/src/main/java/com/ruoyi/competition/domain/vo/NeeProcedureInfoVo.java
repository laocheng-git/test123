package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.NeeDemandDeveloperInfo;
import com.ruoyi.competition.domain.NeeSelectionModelInof;
import com.ruoyi.competition.domain.NeeStateTracing;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 需求流程审批视图对象 nee_procedure_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@ExcelIgnoreUnannotated
public class NeeProcedureInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 用户id
     */
    @ExcelProperty(value = "用户id")
    private Long userId;

    /**
     * 迭代模型id
     */
    @ExcelProperty(value = "迭代模型id")
    private Long iterateModelId;

    /**
     * 需求模板id
     */
    @ExcelProperty(value = "需求模板id")
    private Long demandIterateId;

    /**
     * 需求类型
     */
    @ExcelProperty(value = "需求类型")
    private String demandType;

    /**
     * 所属领域  H、L、K、HJJ
     */
    @ExcelProperty(value = "所属领域  H、L、K、HJJ")
    private String belongingField;

    /**
     * 任务场景
     */
    @ExcelProperty(value = "任务场景")
    private String taskScene;

    /**
     * 任务方向
     */
    @ExcelProperty(value = "任务方向")
    private String taskDirection;

    /**
     * 需求名称
     */
    @ExcelProperty(value = "需求名称")
    private String demandName;

    /**
     * 技术分类  java\python\c\c++
     */
    @ExcelProperty(value = "技术分类  java python c c++")
    private String techniqueClass;

    /**
     * 发布范围
     */
    @ExcelProperty(value = "发布范围")
    private String releaseScope;

    /**
     * 关键词
     */
    @ExcelProperty(value = "关键词")
    private String keyWords;

    /**
     * 截止时间
     */
    @ExcelProperty(value = "截止时间")
    private Date deadline;

    /**
     * 需求文件id
     */
    @ExcelProperty(value = "需求文件id")
    private Long demandFileId;

    /**
     * 需求文件名称
     */
    @ExcelProperty(value = "需求文件名称")
    private String demandFileName;

    /**
     * 需求文件路径
     */
    @ExcelProperty(value = "需求文件路径")
    private String demandFileUrl;

    /**
     * 数据集id
     */
    @ExcelProperty(value = "数据集id")
    private Long dataSetId;

    /**
     * 数据集名称
     */
    @ExcelProperty(value = "数据集名称")
    private String dataSetName;

    /**
     * 数据集路径
     */
    @ExcelProperty(value = "数据集路径")
    private String dataSetUrl;

    /**
     * 标准集id
     */
    @ExcelProperty(value = "标准集id")
    private Long standardSetId;

    /**
     * 标准集名称
     */
    @ExcelProperty(value = "标准集名称")
    private String standardSetName;

    /**
     * 标准集路径
     */
    @ExcelProperty(value = "标准集路径")
    private String standardSetUrl;

    /**
     * 需求描述文本
     */
    @ExcelProperty(value = "需求描述文本")
    private String demandDescribeText;

    /**
     * 需求描述思维导图
     */
    @ExcelProperty(value = "需求描述思维导图")
    private String demandDescribeMind;

    /**
     * 需求审核状态  待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  管理驳回12   审核驳回13
     */
    @ExcelProperty(value = "需求审核状态  待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  管理驳回12   审核驳回13")
    private Long demandCheckState;

    /**
     * 关联原始需求id/整合需求数据
     */
    private String integreteDemandId;

    /**
     * 评论数量
     */
    private Long commentNum;

    /**
     * 数据集版本
     */
    private Long datasetOssVersion;

    /**
     * 标准集版本
     */
    private Long standardOssVersion;

    /**
     * 需求完成时间
     * */
    private Date finishTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 需求状态追踪
     * */
    private List<NeeStateTracing> listStateTracing;

    /**
     * 需求互动消息
     * */
    private TableDataInfo<ApiCommunityTreeVo> listApiCommunityTreeVo;

    /**
     * 需求遴选模型数据
     * */
    private List<NeeSelectionModelInof> listNeeSelectionModelInfoVo;

    /**
     * 需求开发者信息
     * */
    private List<NeeDemandDeveloperInfo> neeDemandDeveloperInfoList;

    /**
     * 赛事需求详情数据---参赛人员信息
     */
    List<BizCompetitionApplyVo> listBizCompetitionApply;

    /**
     * 赛事需求详情数据---参赛模型信息
     */
    List<BizCompetitionModelVo> listBizCompetitionModel;

    /**
     * 关联原始需求数据/整合需求数据
     */
    List<NeeProcedureInfoVo> neeProcedureInfoVoList;

    /**
     * 需求相似度
     */
    private String similarity;

    /**
     * 需求提起单位
     * */
    private String demandUnit;

    /**
     * 需求提取部门
     * */
    private String demandDept;

    /**
     * 需求整合状态：0非整合需求  1被整合需求 2整合需求
     * */
    private Long integrateState;

    /**
     * 审核申请时间
     * */
    private Date applicationTime;


    private Date updateTime;

}
