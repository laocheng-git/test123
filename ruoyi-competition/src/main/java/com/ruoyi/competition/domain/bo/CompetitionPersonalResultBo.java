package com.ruoyi.competition.domain.bo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 模型视图对象 biz_comment_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@ExcelIgnoreUnannotated
public class CompetitionPersonalResultBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long competitionId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;


    /**
     * 比赛成绩
     */
    @NotNull(message = "比赛成绩不能为空")
    private Double score;

    /**
     * 排名
     */
    @NotNull(message = "排名不能为空")
    private Long rankNum;


    /**
     * 用户名称
     */
    @NotEmpty(message = "用户名称不能为空")
    private String userName;
}
