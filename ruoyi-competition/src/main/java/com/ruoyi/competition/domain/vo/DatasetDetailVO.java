package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DatasetDetailVO implements Serializable {

    private Long competitionId;

    private List<BizCompetitionDatasetInfoVo> datasetInfoVoList;
    private List<BizCompetitionStandardsetInfoVo> standardsetInfoVoList;
}
