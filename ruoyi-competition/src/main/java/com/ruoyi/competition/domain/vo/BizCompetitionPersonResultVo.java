package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 赛事个人结果视图对象 biz_competition_person_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionPersonResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 参赛人ID
     */
    @ExcelProperty(value = "参赛人ID")
    private Long userId;

    /**
     * 申请时间
     */
    @ExcelProperty(value = "申请时间")
    private Date applyTime;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    private Long applyStatus;

    /**
     * 申请人ID
     */
    @ExcelProperty(value = "申请人ID")
    private Long applyUserId;

    /**
     * 模型编码
     */
    @ExcelProperty(value = "模型编码")
    private String modelCode;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date submitTime;

    /**
     * 最高得分
     */
    @ExcelProperty(value = "最高得分")
    private Double topScore;

    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 用户名称
     */
    private String userName;
    /**
     * 排名
     */
    private Long rankNum;

    /**
     * 性别
     */
    private String sex;

    /**
     * 工作单位
     */
    private String workPlace;

    /**
     * 部门
     */
    private String deptName;

}
