package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author zhangyd
 */
@Accessors(chain = true)
@Data
public class CompetitionInfoNameVo {
    /**
     * 赛事ID
     */
    private Long id;

    /**
     * 赛事名称
     */
    private String competitionName;
}
