package com.ruoyi.competition.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.BizCompetitionStatusLog;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.enums.CompetitionLogStatusEnum;
import com.ruoyi.competition.enums.CompetitionStatusEnum;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.mapper.BizCompetitionStatusLogMapper;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhangyd
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class CompetitionSynStatusServiceImpl implements ICompetitionSynStatusService {

    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizCompetitionStatusLogMapper bizCompetitionStatusLogMapper;

    /**
     * 同步赛事状态
     */
    @Override
    public void synStatus() {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
                    .in(BizCompetitionInfo::getStatus, Arrays.asList(
                            CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                            CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                            CompetitionStatusEnum.RESULT_PUBLISHED.getCode()
                    ));
        List<BizCompetitionInfo> bizCompetitionInfoList = bizCompetitionInfoMapper.selectList(lqw);

        List<BizCompetitionInfo> waitList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(waitList)) {
            for (BizCompetitionInfo bizCompetitionInfo : waitList) {
                if (bizCompetitionInfo.getRegistrationStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationStartTime())
                    );
                }
            }
        }

        List<BizCompetitionInfo> startList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.RESULT_PUBLISHED.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(startList)) {
            for (BizCompetitionInfo bizCompetitionInfo : startList) {
                if (bizCompetitionInfo.getPublishResultEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_ENDED.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_ENDED.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationEndTime())
                    );
                }
            }
        }

        List<BizCompetitionInfo> publishList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(publishList)) {
            for (BizCompetitionInfo bizCompetitionInfo : publishList) {
                if (bizCompetitionInfo.getRegistrationEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.FINISH.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.FINISH.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationEndTime())
                    );
                }
            }
        }
    }

    /**
     * 同步赛事状态
     *
     * @param competitionId
     */
    @Override
    public void synStatusById(Long competitionId) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
            .eq(BizCompetitionInfo::getId, competitionId)
            .in(BizCompetitionInfo::getStatus, Arrays.asList(
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.RESULT_PUBLISHED.getCode()
            ));
        List<BizCompetitionInfo> bizCompetitionInfoList = bizCompetitionInfoMapper.selectList(lqw);
        List<BizCompetitionInfo> waitList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(waitList)) {
            for (BizCompetitionInfo bizCompetitionInfo : waitList) {
                if (bizCompetitionInfo.getRegistrationStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationStartTime())
                    );
                }
            }
        }

        List<BizCompetitionInfo> startList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.RESULT_PUBLISHED.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(startList)) {
            for (BizCompetitionInfo bizCompetitionInfo : startList) {
                if (bizCompetitionInfo.getPublishResultEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_ENDED.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_ENDED.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationEndTime())
                    );
                }
            }
        }

        List<BizCompetitionInfo> publishList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(publishList)) {
            for (BizCompetitionInfo bizCompetitionInfo : publishList) {
                if (bizCompetitionInfo.getRegistrationEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.FINISH.getCode());
                    bizCompetitionInfoMapper.updateById(bizCompetitionInfo);
                    bizCompetitionStatusLogMapper.insert(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.FINISH.getCode())
                        .setBusinessTime(bizCompetitionInfo.getRegistrationEndTime())
                    );
                }
            }
        }
    }
}
