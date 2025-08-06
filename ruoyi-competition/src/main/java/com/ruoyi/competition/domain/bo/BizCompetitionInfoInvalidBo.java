package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhangyd
 */
@Data
public class BizCompetitionInfoInvalidBo implements Serializable {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long id;

    /**
     * 意见
     */
//    @NotEmpty(message = "原因")
    private String reason;
}
