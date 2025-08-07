package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 赛事团队结果业务对象 biz_competition_team_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionTeamResultBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 团队ID
     */
    @NotBlank(message = "团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long teamId;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;

    /**
     * 模型编码
     */
    @NotBlank(message = "模型编码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelCode;

    /**
     * 最高得分
     */
    @NotNull(message = "最高得分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double topScore;

    /**
     * 赛事ID
     */
    private Long competitionId;

    /**
     * 团队名称
     */
    private String teamName;
}
