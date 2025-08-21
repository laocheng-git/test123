package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;

/**
 * @author zhangyd
 */
public interface IProxyCompetitionApi {

    BizCompetitionInfoVo queryById(Long id);

    Boolean updateById(BizCompetitionInfo update);
}
