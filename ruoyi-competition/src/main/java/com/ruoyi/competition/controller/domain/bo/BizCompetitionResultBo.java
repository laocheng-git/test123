package com.ruoyi.competition.controller.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 赛事公布结果业务对象 biz_competition_result
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionResultBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 团队ID
     */
    @NotBlank(message = "团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private String bizId;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;

    /**
     * 模型ID
     */
    @NotNull(message = "模型ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long modelId;

    /**
     * 最高得分
     */
    @NotNull(message = "最高得分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double topScore;

    /**
     * 排名
     */
    @NotNull(message = "排名不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long rankNum;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 团队名称
     */
    @NotBlank(message = "团队名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String bizName;

    /**
     * 业务类型
     */
    @NotNull(message = "业务类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;


}
