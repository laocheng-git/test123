package com.ruoyi.competition.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.experimental.Accessors;

/**
 * 需求流程审批对象 nee_procedure_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("nee_procedure_info")
public class NeeProcedureInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 迭代模型id
     */
    private Long iterateModelId;
    /**
     * 需求模板id
     */
    private Long demandIterateId;
    /**
     * 需求类型
     */
    private String demandType;
    /**
     * 所属领域  H、L、K、HJJ
     */
    private String belongingField;
    /**
     * 任务场景
     */
    private String taskScene;
    /**
     * 任务方向
     */
    private String taskDirection;
    /**
     * 需求名称
     */
    private String demandName;
    /**
     * 技术分类  java\python\c\c++
     */
    private String techniqueClass;
    /**
     * 发布范围
     */
    private String releaseScope;
    /**
     * 关键词
     */
    private String keyWords;
    /**
     * 截止时间
     */
    private Date deadline;
    /**
     * 需求文件id
     */
    private Long demandFileId;
    /**
     * 需求文件名称
     */
    private String demandFileName;
    /**
     * 需求文件路径
     */
    private String demandFileUrl;
    /**
     * 数据集id
     */
    private Long dataSetId;
    /**
     * 数据集名称
     */
    private String dataSetName;
    /**
     * 数据集路径
     */
    private String dataSetUrl;
    /**
     * 标准集id
     */
    private Long standardSetId;
    /**
     * 标准集名称
     */
    private String standardSetName;
    /**
     * 标准集路径
     */
    private String standardSetUrl;
    /**
     * 需求描述文本
     */
    private String demandDescribeText;
    /**
     * 需求描述思维导图
     */
    private String demandDescribeMind;
    /**
     * 需求审核状态  待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  管理驳回12   审核驳回13
     */
    private Long demandCheckState;
    /**
     * 评论数量
     */
    private Long commentNum;

    /**
     * 关联原始需求id
     */
    private String integreteDemandId;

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
     * 需求整合状态：0非整合需求  1被整合需求 2整合需求
     * */
    private Long integrateState;

    /**
     * 需求提起单位
     * */
    private String demandUnit;

    /**
     * 需求提取部门
     * */
    private String demandDept;

    /**
     * 审核申请时间
     * */
    private Date applicationTime;

    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
