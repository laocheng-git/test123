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
public class CompetitionTeamResultBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID  模型ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long competitionId;

    /**
     * 团队ID
     */
    @NotNull(message = "团队ID不能为空")
    private Long teamId;


    /**
     * 比赛成绩
     */
    @NotNull(message = "比赛成绩不能为空")
    private Double score;


    /**
     * 团队名称
     */
    @NotEmpty(message = "团队名称不能为空")
    private String teamName;

    /**
     * 排名
     */
    @NotNull(message = "排名不能为空")
    private Integer rankNum;
}
