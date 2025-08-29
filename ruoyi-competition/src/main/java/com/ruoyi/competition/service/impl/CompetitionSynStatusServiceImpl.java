package com.ruoyi.competition.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.mapper.BizCompetitionApplyMapper;
import com.ruoyi.competition.mapper.BizCompetitionStatusLogMapper;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.mapper.NeeStateTracingMapper;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 同步赛事状态
 * @author zhangyd
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class CompetitionSynStatusServiceImpl implements ICompetitionSynStatusService {

    private final CompetitionInfoRepository competitionInfoRepository;
    private final BizCompetitionStatusLogMapper bizCompetitionStatusLogMapper;
    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final NeeStateTracingMapper stateTracingMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 同步赛事状态
     */
    @Override
    public void synStatus() {
        log.info("开始同步赛事状态");
        this.synStatusById(null);
    }

    /**
     * 同步赛事状态
     *
     * @param competitionId
     */
    @Override
    public void synStatusById(Long competitionId) {

        log.info("开始同步赛事状态 {}", competitionId);
        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
            .eq(competitionId!=null,BizCompetitionInfo::getId, competitionId)
            .in(BizCompetitionInfo::getStatus, Arrays.asList(
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.RESULT_PUBLISHED.getCode(),
                CompetitionStatusEnum.REGISTRATION_ENDED.getCode()
            ));
        List<BizCompetitionInfo> bizCompetitionInfoList = competitionInfoRepository.selectList(lqw);

        // 审批通过 ——> 取消
        List<BizCompetitionInfo> passList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.PASS.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(passList)) {
            for (BizCompetitionInfo bizCompetitionInfo : passList) {
                if (bizCompetitionInfo.getRegistrationStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.CANCELED.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);
                    // 维护赛事状态
                    this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.CANCELED.getCode())
                        .setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg())
                    );
                }
            }
        }

        // 即将报名 -> 报名中
        List<BizCompetitionInfo> waitList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(waitList)) {
            for (BizCompetitionInfo bizCompetitionInfo : waitList) {
                if (bizCompetitionInfo.getRegistrationStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);

                    // 维护赛事状态
                    this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode())
                        .setStatusName(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getMsg())
                    );
                }
            }
        }

        // 报名中 -> 报名结束
        List<BizCompetitionInfo> startList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(startList)) {
            for (BizCompetitionInfo bizCompetitionInfo : startList) {
                if (bizCompetitionInfo.getRegistrationEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.REGISTRATION_ENDED.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);
                    // 维护赛事状态
                    this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_ENDED.getCode())
                        .setStatusName(CompetitionLogStatusEnum.REGISTRATION_ENDED.getMsg())
                    );
                }
            }
        }

        // 报名结束 -> 已公布
        List<BizCompetitionInfo> registrationEndedList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.REGISTRATION_ENDED.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(registrationEndedList)) {
            for (BizCompetitionInfo bizCompetitionInfo : registrationEndedList) {
                if (bizCompetitionInfo.getPublishResultStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.RESULT_PUBLISHED.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);
                    // 维护赛事状态
                    this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.RESULT_PUBLISHED.getCode())
                        .setStatusName(CompetitionLogStatusEnum.RESULT_PUBLISHED.getMsg())
                    );

                    // 发送赛事结果公布通知
                    this.remindPublishResult(bizCompetitionInfo);
                }
            }
        }

        // 已公布——> 结束
        List<BizCompetitionInfo> publishList = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.RESULT_PUBLISHED.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(publishList)) {
            for (BizCompetitionInfo bizCompetitionInfo : publishList) {
                if (bizCompetitionInfo.getPublishResultEndTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.FINISH.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);
                    // 维护赛事状态
                    this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(bizCompetitionInfo.getId())
                        .setStatusId(CompetitionLogStatusEnum.FINISH.getCode())
                        .setStatusName(CompetitionLogStatusEnum.FINISH.getMsg())
                    );

                    // 完成后更新需求状态更新为已完成
                    Long needId = bizCompetitionInfo.getNeedId();
                    if (needId != null) {
                        neeProcedureInfoMapper.updateById(new NeeProcedureInfo().setId(needId).setDemandCheckState(NeedStatusEnum.COMPLETED.getCode()));
                        //同步状态追踪数据
                        this.syncStateTracing(needId, "", NeedLogStatusEnum.FINISHED.getCode());//已完成
                    }
                }
            }
        }
    }

    private void remindPublishResult(BizCompetitionInfo bizCompetitionInfo) {
        Long id = bizCompetitionInfo.getId();
        List<BizCompetitionApply> bizCompetitionApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getCompetitionId, id)
            .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
        );
        for (BizCompetitionApply bizCompetitionApply : bizCompetitionApplies) {
            Long userId = bizCompetitionApply.getApplyUserId();
            String content = "%s赛事结果已公布";
            content = String.format(content, bizCompetitionInfo.getCompetitionName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.COMPETITION_INFO.getCode(), "赛事结果公布",content, userId, LoginHelper.getUsername()));
        }
    }

    private void addLog(BizCompetitionStatusLog statusLog) {
        statusLog.setCreateBy("admin");
        statusLog.setCreateTime(new Date());
        statusLog.setOperateTime(new Date());
        statusLog.setOperateUserId(1L);
        statusLog.setOperateUserName("admin");
        statusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        bizCompetitionStatusLogMapper.insert(statusLog);
    }

    /**
     * 同步状态追踪数据
     * */
    public void syncStateTracing(Long demandId , String opinion , Long demandState){
        NeeStateTracing neeStateTracing = new NeeStateTracing();
        neeStateTracing.setDemandId(demandId)
            .setUserId(LoginHelper.getUserId())
            .setDemandState(demandState)
            .setOperationalBy(LoginHelper.getUsername())
            .setOperationalDatetime(new Date())
            .setOperationalOpinion(opinion)
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        stateTracingMapper.insert(neeStateTracing);
    }
}
