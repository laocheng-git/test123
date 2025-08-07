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
 * 赛事个人结果业务对象 biz_competition_person_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionPersonResultBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 参赛人ID
     */
    @NotNull(message = "参赛人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 申请时间
     */
    @NotNull(message = "申请时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date applyTime;

    /**
     * 审核状态
     */
    @NotNull(message = "审核状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyStatus;

    /**
     * 申请人ID
     */
    @NotNull(message = "申请人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyUserId;

    /**
     * 模型编码
     */
    @NotBlank(message = "模型编码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelCode;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;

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
     * 用户名称
     */
    private String userName;
}
