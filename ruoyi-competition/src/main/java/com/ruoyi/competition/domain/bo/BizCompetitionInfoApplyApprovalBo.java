package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 报名审核表
 * @author zhangyd
 */
@Data
public class BizCompetitionInfoApplyApprovalBo implements Serializable {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long id;

    /**
     * 意见
     */
    @NotEmpty(message = "意见不能为空")
    private String opinion;
}
