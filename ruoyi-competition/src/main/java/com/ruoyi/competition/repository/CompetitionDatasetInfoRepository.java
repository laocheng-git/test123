package com.ruoyi.competition.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.CompetitionDataSetTypeEnum;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class CompetitionDatasetInfoRepository {

    private final BizCompetitionDatasetInfoMapper datasetInfoMapper;

    public BizCompetitionDatasetInfo getUseDatasetInfo(Long competitionId) {
        return datasetInfoMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getBizId, competitionId)
            .eq(BizCompetitionDatasetInfo::getDataType, CompetitionDataSetTypeEnum.STANDARD.getCode())
            .eq(BizCompetitionDatasetInfo::getUseFlag, CommonYesOrNoEnum.YES.getCode())
            .last("limit 1")
        );
    }
}
