package com.ruoyi.competition.strategy.dataset;

import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;

/**
 * @author zhangyd
 */
public interface DatasetHandler {

    String getBizType();

    Long insertData(BizCompetitionDatasetInfoBo bo);

    Boolean apply(BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo);
}
