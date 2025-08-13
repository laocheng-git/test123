package com.ruoyi.competition.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import com.ruoyi.competition.domain.NeeStateTracing;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;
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
     * 需求文件id
     */
    @ExcelProperty(value = "需求文件id")
    private Long dataSetId;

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

    private List<NeeStateTracing> listStateTracing;

    /**
     * 评论数量
     */
    private Long commentNum;

}
