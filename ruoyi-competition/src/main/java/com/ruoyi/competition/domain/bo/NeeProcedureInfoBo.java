package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 需求流程审批业务对象 nee_procedure_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeProcedureInfoBo extends BaseEntity {

    /**
     * 主键
     */
//    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 用户id
     */
//    @NotNull(message = "用户id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 迭代模型id
     */
//    @NotNull(message = "迭代模型id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long iterateModelId;

    /**
     * 需求模板id
     */
//    @NotNull(message = "需求模板id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long demandIterateId;

    /**
     * 需求类型
     */
//    @NotBlank(message = "需求类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandType;

    /**
     * 所属领域  H、L、K、HJJ
     */
//    @NotBlank(message = "所属领域  H、L、K、HJJ不能为空", groups = { AddGroup.class, EditGroup.class })
    private String belongingField;

    /**
     * 任务场景
     */
//    @NotBlank(message = "任务场景不能为空", groups = { AddGroup.class, EditGroup.class })
    private String taskScene;

    /**
     * 任务方向
     */
//    @NotBlank(message = "任务方向不能为空", groups = { AddGroup.class, EditGroup.class })
    private String taskDirection;

    /**
     * 需求名称
     */
//    @NotBlank(message = "需求名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandName;

    /**
     * 技术分类  java\python\c\c++
     */
//    @NotBlank(message = "技术分类  java python c c++不能为空", groups = { AddGroup.class, EditGroup.class })
    private String techniqueClass;

    /**
     * 发布范围
     */
//    @NotBlank(message = "发布范围不能为空", groups = { AddGroup.class, EditGroup.class })
    private String releaseScope;

    /**
     * 关键词
     */
//    @NotBlank(message = "关键词不能为空", groups = { AddGroup.class, EditGroup.class })
    private String keyWords;

    /**
     * 截止时间
     */
//    @NotNull(message = "截止时间不能为空", groups = { AddGroup.class, EditGroup.class })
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
//    @NotBlank(message = "需求描述文本不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandDescribeText;

    /**
     * 需求描述思维导图
     */
//    @NotBlank(message = "需求描述思维导图不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandDescribeMind;

    /**
     * 需求审核状态  待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  管理驳回12   审核驳回13
     */
//    @NotNull(message = "需求审核状态  待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  管理驳回12   审核驳回13不能为空", groups = { AddGroup.class, EditGroup.class })
    private List<Long> demandCheckState;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 评论数量
     */
    private Long commentNum;

    /**
     * 审批状态 审核通过：1  驳回：2
     * */
    private Long ApprovalStatus;

    /**
     * 审核意见
     * */
    private String demandOpinion;

    /**
     * 关联原始需求id
     */
    private String integreteDemandId;

    /**
     * 原始需求id集合
     * */
    private List<Long> originalDemandIds;

    /**
     * 模型遴选集合
     */
    private List<NeeSelectionModelInofBo> choseModels;

    /**
     * 开发者信息集合
     */
    private List<NeeDemandDeveloperInfoBo> choseDevelopers;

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
     * 被迭代需求id（迭代需求时，需传参被迭代需求id来修改被迭代需求状态）
     * */
    private Long iteratedDemandId;

    /**
     * 处理状态 0：未处理   1：已处理
     * */
    private Long processingState;

}
