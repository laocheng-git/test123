package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.vo.CompetitionPersonalHighScoreModelVo;
import com.ruoyi.competition.domain.vo.CompetitionTeamHighScoreModelVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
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
    private final BizCompetitionModelMapper modelMapper;
    private final BizCompetitionResultMapper bizCompetitionResultMapper;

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

        // 报名结束 -> 结束(到了需求提交阶段没有人提交作品)
        List<BizCompetitionInfo> registrationEndedList1 = bizCompetitionInfoList.stream().filter(item -> item.getStatus().equals(CompetitionStatusEnum.REGISTRATION_ENDED.getCode())).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(registrationEndedList1)) {
            for (BizCompetitionInfo bizCompetitionInfo : registrationEndedList1) {
                if (bizCompetitionInfo.getSubmitEndTime().getTime() < System.currentTimeMillis()) {
                    // 直接验证是否有参与作品，如果没有则直接结束掉赛事
                    List<BizCompetitionModelVo> bizCompetitionModelList = modelMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
                        .eq(BizCompetitionModel::getCompetitionId, bizCompetitionInfo.getId())
                        .eq(BizCompetitionModel::getBizType, bizCompetitionInfo.getModelTypeId())
                    );
                    if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
                        BizCompetitionInfo bizCompetitionInfoUp = new BizCompetitionInfo();
                        bizCompetitionInfoUp.setStatus(CompetitionStatusEnum.FINISH.getCode());
                        competitionInfoRepository.updateById(bizCompetitionInfoUp);
                        // 维护赛事状态
                        this.addLog(new BizCompetitionStatusLog()
                            .setCompetitionId(bizCompetitionInfo.getId())
                            .setStatusId(CompetitionLogStatusEnum.FINISH.getCode())
                            .setStatusName(CompetitionLogStatusEnum.FINISH.getMsg())
                        );

//                        Long needId = bizCompetitionInfo.getNeedId();
//                        if (needId != null) {
//                            neeProcedureInfoMapper.updateById(new NeeProcedureInfo().setId(needId).setDemandCheckState(NeedStatusEnum.COMPLETED.getCode()));
//                            //同步状态追踪数据
//                            this.syncStateTracing(needId, "", NeedLogStatusEnum.FINISHED.getCode());
//                        }
                    }
                }
                // 报名结束 -> 已公布
                else if (bizCompetitionInfo.getPublishResultStartTime().getTime() < System.currentTimeMillis()) {
                    bizCompetitionInfo.setStatus(CompetitionStatusEnum.RESULT_PUBLISHED.getCode());
                    competitionInfoRepository.updateById(bizCompetitionInfo);

                    // todo: 自动获取前三名数据，公布结果
                    this.autoPublishResult(bizCompetitionInfo);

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

    /**
     * 自动公布结果
     * @param competitionInfo
     */
    private void autoPublishResult(BizCompetitionInfo competitionInfo) {

        log.info("开始自动公布结果任务 {}", competitionInfo.getId());
        Long aLong = bizCompetitionResultMapper.selectCount(new LambdaQueryWrapper<BizCompetitionResult>().eq(BizCompetitionResult::getCompetitionId, competitionInfo.getId()));
        if (aLong > 0) {
            log.info("{} 已经产生结果, 无需再次生成结果");
            return;
        }

        Long scoreNullSize = modelMapper.selectCount(new LambdaQueryWrapper<BizCompetitionModel>()
            .eq(BizCompetitionModel::getCompetitionId, competitionInfo.getId())
            .eq(BizCompetitionModel::getBizType, competitionInfo.getModelTypeId())
            .isNull(BizCompetitionModel::getScore)
        );
        if (scoreNullSize >0) {
            log.info("{} 存在未评分的模型, 无需再次生成结果", competitionInfo.getId());
            return;
        }

        List<BizCompetitionModelVo> bizCompetitionModelList = modelMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
            .eq(BizCompetitionModel::getCompetitionId, competitionInfo.getId())
            .eq(BizCompetitionModel::getBizType, competitionInfo.getModelTypeId())
            .isNotNull(BizCompetitionModel::getScore)
        );
        // 如果没有参赛作品那么直接结束
        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            BizCompetitionInfo competitionInfoUpdate = new BizCompetitionInfo();
            competitionInfoUpdate.setId(competitionInfo.getId());
            competitionInfoUpdate.setStatus(CompetitionStatusEnum.FINISH.getCode());
            competitionInfoRepository.updateById(competitionInfoUpdate);
            // 维护赛事状态
            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(competitionInfoUpdate.getId())
                .setStatusId(CompetitionLogStatusEnum.FINISH.getCode())
                .setStatusName(CompetitionLogStatusEnum.FINISH.getMsg())
            );

            // 完成后更新需求状态更新为已完成
            Long needId = competitionInfo.getNeedId();
            if (needId != null) {
                neeProcedureInfoMapper.updateById(new NeeProcedureInfo().setId(needId).setDemandCheckState(NeedStatusEnum.COMPLETED.getCode()));
                //同步状态追踪数据
                this.syncStateTracing(needId, "", NeedLogStatusEnum.FINISHED.getCode());//已完成
            }
            return;
        }

        if (CompetitionModelTypeEnum.TEAM.getCode().equals(competitionInfo.getModelTypeId())) {
            List<CompetitionTeamHighScoreModelVo> highResultList = new ArrayList<>();
            // 获取每个人的最高分， 并给最后结果从高到底排序
            Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按teamId分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore().compareTo(model2.getScore())>0 ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            List<CompetitionTeamHighScoreModelVo> highScoreModelVoList = teamHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionTeamHighScoreModelVo vo = new CompetitionTeamHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    vo.setTeamId(model.getBizId());
                    vo.setTeamName(model.getBizName());
                    // 可以在这里添加团队信息等其他字段
                    vo.setModelId(model.getId());
                    return vo;
                })
                .sorted((team1, team2) -> Double.compare(team2.getScore(), team1.getScore()))
                .collect(Collectors.toList());
            if (highScoreModelVoList!=null && highScoreModelVoList.size()>=3) {
                highResultList = highScoreModelVoList.subList(0, 3);
            } else if (highScoreModelVoList!=null && highScoreModelVoList.size()==2) {
                highResultList = highScoreModelVoList.subList(0, 2);
            } else if (highScoreModelVoList!=null && highScoreModelVoList.size()==1) {
                highResultList = highScoreModelVoList.subList(0, 1);
            }

            if (CollectionUtil.isNotEmpty(highResultList)) {

                List<BizCompetitionResult> resultList = new ArrayList<>();
                for (int i=0;i<highResultList.size();i++) {
                    BizCompetitionResult result = new BizCompetitionResult();
                    CompetitionTeamHighScoreModelVo resultBo =  highResultList.get(i);
                    BeanUtil.copyProperties(resultBo, result);
                    result.setId(null);
                    result.setCreateBy("admin");
                    result.setCreateTime(new Date());
                    result.setRankNum((long) (i+1));
                    result.setTopScore(resultBo.getScore());
                    result.setDelFlag(DelFlagEnum.NORMAL.getCode());
                    result.setModelId(resultBo.getId());
                    result.setBizType(CompetitionBizTypeEnum.TEAM.getCode());
                    result.setBizName(resultBo.getTeamName());
                    result.setBizId(resultBo.getTeamId());
                    resultList.add(result);
                }
                bizCompetitionResultMapper.insertBatch(resultList);
            }


        } else if(CompetitionModelTypeEnum.PERSONAL.getCode().equals(competitionInfo.getModelTypeId())) {
            List<CompetitionPersonalHighScoreModelVo> highResultList = new ArrayList<>();
            // 获取每个人的最高分， 并给最后结果从高到底排序
            Map<Long, BizCompetitionModelVo> personHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按个人分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            List<CompetitionPersonalHighScoreModelVo> highScoreModelVoList = personHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionPersonalHighScoreModelVo vo = new CompetitionPersonalHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    String memberJson = model.getMemberJson();
                    if (StringUtils.isNotBlank(memberJson)) {
                        BizSysUserVo sysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                        vo.setUserVo(sysUserVo);
                    }
                    vo.setModelId(model.getId());
                    vo.setUserId(model.getBizId());
                    return vo;
                })
                .sorted(Comparator.comparing(CompetitionPersonalHighScoreModelVo::getScore).reversed()) // 按分数降序排序
                .collect(Collectors.toList());
            if (highScoreModelVoList!=null && highScoreModelVoList.size()>=3) {
                highResultList = highScoreModelVoList.subList(0, 3);
            } else if (highScoreModelVoList!=null && highScoreModelVoList.size()==2) {
                highResultList = highScoreModelVoList.subList(0, 2);
            } else if (highScoreModelVoList!=null && highScoreModelVoList.size()==1) {
                highResultList = highScoreModelVoList.subList(0, 1);
            }

            if (CollectionUtil.isNotEmpty(highResultList)) {
                List<BizCompetitionResult> resultList = new ArrayList<>();
                for (int i=0;i<highResultList.size();i++) {
                    CompetitionPersonalHighScoreModelVo resultBo =  highResultList.get(i);
                    BizCompetitionResult result = new BizCompetitionResult();
                    BeanUtil.copyProperties(resultBo, result);
                    result.setId(null);
                    result.setCreateBy("admin");
                    result.setCreateTime(new Date());
                    result.setTopScore(resultBo.getScore());
                    result.setRankNum((long) (i+1));
                    result.setDelFlag(DelFlagEnum.NORMAL.getCode());
                    result.setModelId(resultBo.getId());
                    result.setBizType(CompetitionBizTypeEnum.PERSONAL.getCode());
                    result.setBizName(resultBo.getUserVo().getUserName());
                    result.setBizId(resultBo.getUserId());
                    resultList.add(result);
                }
                bizCompetitionResultMapper.insertBatch(resultList);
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
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.COMPETITION_INFO.getCode(), "赛事结果公布",content, userId, "admin"));
        }
    }

    private void addLog(BizCompetitionStatusLog statusLog) {
        statusLog.setCreateBy("admin");
        statusLog.setCreateTime(new Date());
//        statusLog.setOperateTime(new Date());
//        statusLog.setOperateUserId(1L);
//        statusLog.setOperateUserName("admin");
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
