package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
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
    @NotEmpty(message = "赛事ID拼接不能为空")
    private String ids;

    /**
     * 意见
     */
//    @NotEmpty(message = "意见不能为空")
    private String opinion;
}
