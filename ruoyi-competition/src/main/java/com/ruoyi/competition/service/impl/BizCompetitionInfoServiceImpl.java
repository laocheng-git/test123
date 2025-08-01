package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoApprovalBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoInvalidBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoPublishBo;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamUserVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 赛事信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionInfoServiceImpl implements IBizCompetitionInfoService {

    private final BizCompetitionInfoMapper baseMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final BizCompetitionStatusLogMapper competitionStatusLogMapper;
    private final BizCompetitionTeamUserMapper bizCompetitionTeamUserMapper;
    private final BizCompetitionCollectMapper bizCompetitionCollectMapper;

    /**
     * 查询赛事信息
     */
    @Override
    public BizCompetitionInfoVo queryById(Long id){
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(id);
        return bizCompetitionInfoVo;
    }

    /**
     * 查询赛事信息列表
     */
    @Override
    public TableDataInfo<BizCompetitionInfoVo> queryPageList(BizCompetitionInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事信息列表
     */
    @Override
    public List<BizCompetitionInfoVo> queryList(BizCompetitionInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionInfo> buildQueryWrapper(BizCompetitionInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionInfo::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getTypeId() != null, BizCompetitionInfo::getTypeId, bo.getTypeId());
        lqw.like(StringUtils.isNotBlank(bo.getTypeName()), BizCompetitionInfo::getTypeName, bo.getTypeName());
        lqw.eq(StringUtils.isNotBlank(bo.getTeamUnit()), BizCompetitionInfo::getTeamUnit, bo.getTeamUnit());
        lqw.eq(bo.getTeamNum() != null, BizCompetitionInfo::getTeamNum, bo.getTeamNum());
        lqw.eq(bo.getPublishScopeId() != null, BizCompetitionInfo::getPublishScopeId, bo.getPublishScopeId());
        lqw.like(StringUtils.isNotBlank(bo.getPublishScopeName()), BizCompetitionInfo::getPublishScopeName, bo.getPublishScopeName());
        lqw.eq(StringUtils.isNotBlank(bo.getCompetitionSummary()), BizCompetitionInfo::getCompetitionSummary, bo.getCompetitionSummary());
        lqw.eq(StringUtils.isNotBlank(bo.getRules()), BizCompetitionInfo::getRules, bo.getRules());
        lqw.eq(StringUtils.isNotBlank(bo.getEventIntroduction()), BizCompetitionInfo::getEventIntroduction, bo.getEventIntroduction());
        lqw.eq(StringUtils.isNotBlank(bo.getScoringCriteria()), BizCompetitionInfo::getScoringCriteria, bo.getScoringCriteria());
        lqw.eq(bo.getRegistrationStartTime() != null, BizCompetitionInfo::getRegistrationStartTime, bo.getRegistrationStartTime());
        lqw.eq(bo.getRegistrationEndTime() != null, BizCompetitionInfo::getRegistrationEndTime, bo.getRegistrationEndTime());
        lqw.eq(bo.getSubmitStartTime() != null, BizCompetitionInfo::getSubmitStartTime, bo.getSubmitStartTime());
        lqw.eq(bo.getSubmitEndTime() != null, BizCompetitionInfo::getSubmitEndTime, bo.getSubmitEndTime());
        lqw.eq(bo.getPublishResultStartTime() != null, BizCompetitionInfo::getPublishResultStartTime, bo.getPublishResultStartTime());
        lqw.eq(bo.getPublishResultEndTime() != null, BizCompetitionInfo::getPublishResultEndTime, bo.getPublishResultEndTime());
        lqw.eq(StringUtils.isNotBlank(bo.getCoverOssUrl()), BizCompetitionInfo::getCoverOssUrl, bo.getCoverOssUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getDataOssUrl()), BizCompetitionInfo::getDataOssUrl, bo.getDataOssUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getDatasetOssUrl()), BizCompetitionInfo::getDatasetOssUrl, bo.getDatasetOssUrl());
        lqw.eq(bo.getSubmitSourceCode() != null, BizCompetitionInfo::getSubmitSourceCode, bo.getSubmitSourceCode());
        lqw.eq(StringUtils.isNotBlank(bo.getSourceCodeSubmissionInstructions()), BizCompetitionInfo::getSourceCodeSubmissionInstructions, bo.getSourceCodeSubmissionInstructions());
        lqw.eq(bo.getSubmitCompetitionInformation() != null, BizCompetitionInfo::getSubmitCompetitionInformation, bo.getSubmitCompetitionInformation());
        lqw.eq(StringUtils.isNotBlank(bo.getSubmitCompetitionInformationInstructions()), BizCompetitionInfo::getSubmitCompetitionInformationInstructions, bo.getSubmitCompetitionInformationInstructions());
        lqw.eq(bo.getStatus() != null, BizCompetitionInfo::getStatus, bo.getStatus());
        return lqw;
    }

    /**
     * 新增赛事信息
     */
    @Override
    public Boolean insertByBo(BizCompetitionInfoBo bo) {
        BizCompetitionInfo add = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(add);
        add.setCreateBy(LoginHelper.getUsername());
        add.setApplyUserId(LoginHelper.getUserId());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setApprovalStatus(CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode()); // 待审核
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());

            Date date = new Date();
            // 维护赛事状态
            BizCompetitionStatusLog competitionStatusLog = new BizCompetitionStatusLog();
            competitionStatusLog.setStatusId(CompetitionLogStatusEnum.CREATED.getCode());
            competitionStatusLog.setStatusName(CompetitionLogStatusEnum.CREATED.getMsg());
            competitionStatusLog.setCompetitionId(bo.getId());
            competitionStatusLog.setCreateBy(LoginHelper.getUsername());
            competitionStatusLog.setCreateTime(date);
            competitionStatusLog.setOperateTime(date);
            competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
            competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
            competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
            competitionStatusLogMapper.insert(competitionStatusLog);

            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(bo.getId())
                .setStatusId(CompetitionLogStatusEnum.CREATED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CREATED.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

        }
        return flag;
    }

    /**
     * 修改赛事信息
     */
    @Override
    public Boolean updateByBo(BizCompetitionInfoBo bo) {
        BizCompetitionInfo update = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean approvalPass(BizCompetitionInfoApprovalBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

      /*  Date date = new Date();
        BizCompetitionStatusLog competitionStatusLog = new BizCompetitionStatusLog();
        competitionStatusLog.setStatusId(CompetitionLogStatusEnum.PASS.getCode());
        competitionStatusLog.setStatusName(CompetitionLogStatusEnum.PASS.getMsg());
        competitionStatusLog.setCompetitionId(bo.getId());
        competitionStatusLog.setCreateBy(LoginHelper.getUsername());
        competitionStatusLog.setCreateTime(date);
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLog.setAuditOpinion(bo.getOpinion());
        competitionStatusLog.setAuditResult(CompetitionLogStatusEnum.PASS.getMsg());
        competitionStatusLog.setOperateTime(date);
        competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
        competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
        competitionStatusLogMapper.insert(competitionStatusLog);*/

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.PASS.getCode());
        baseMapper.updateById(update);

        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.PASS.getCode())
            .setStatusName(CompetitionLogStatusEnum.PASS.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.PASS.getMsg())
            .setAuditOpinion(bo.getOpinion())
        );

        return true;
    }

    @Override
    public Boolean approvalReject(BizCompetitionInfoApprovalBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Date date = new Date();
        // 维护赛事状态
        BizCompetitionStatusLog competitionStatusLog = new BizCompetitionStatusLog();
        competitionStatusLog.setStatusId(CompetitionLogStatusEnum.NOT_PASS.getCode());
        competitionStatusLog.setStatusName(CompetitionLogStatusEnum.NOT_PASS.getMsg());
        competitionStatusLog.setCompetitionId(bo.getId());
        competitionStatusLog.setCreateBy(LoginHelper.getUsername());
        competitionStatusLog.setCreateTime(date);
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLog.setAuditOpinion(bo.getOpinion());
        competitionStatusLog.setAuditResult(CompetitionLogStatusEnum.NOT_PASS.getMsg());
        competitionStatusLog.setOperateTime(date);
        competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
        competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
        competitionStatusLogMapper.insert(competitionStatusLog);

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.REJECTED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);

        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.NOT_PASS.getCode())
            .setStatusName(CompetitionLogStatusEnum.NOT_PASS.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.NOT_PASS.getMsg())
            .setAuditOpinion(bo.getOpinion())
        );

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean invalid(BizCompetitionInfoInvalidBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }


        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);

/*        Date date = new Date();
        // 维护赛事状态
        BizCompetitionStatusLog competitionStatusLog = new BizCompetitionStatusLog();
        competitionStatusLog.setStatusId(CompetitionLogStatusEnum.CANCELED.getCode());
        competitionStatusLog.setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg());
        competitionStatusLog.setCompetitionId(bo.getId());
        competitionStatusLog.setCreateBy(LoginHelper.getUsername());
        competitionStatusLog.setCreateTime(date);
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLog.setAuditOpinion(bo.getReason());
        competitionStatusLog.setAuditResult(CompetitionLogStatusEnum.CANCELED.getMsg());
        competitionStatusLog.setOperateTime(date);
        competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
        competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
        competitionStatusLogMapper.insert(competitionStatusLog);*/

        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.CANCELED.getCode())
             .setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.CANCELED.getMsg())
             .setAuditOpinion(bo.getReason())
        );

        return true;
    }

    @Override
    public List<BizCompetitionInfoVo> queryApiList(ApiCompetiontionReqBo.CompetiontionInfoBo bo) {
        BizCompetitionInfoBo query = new BizCompetitionInfoBo();
        BeanUtil.copyProperties(bo, query);
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(query);
        Long orderType = bo.getOrderType();
        if (orderType == 1L) {
            lqw.orderByDesc(BizCompetitionInfo::getCreateTime);
        } else if (orderType==2L){
            // todo: 热门是什么逻辑
        }
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public List<BizCompetitionInfoVo> relatedCompetitionList() {
        Long userId = LoginHelper.getUserId();
        Set<Long> competitionIds = new HashSet<>();

        // 查询个人参与的竞赛
        List<BizCompetitionApply> personalApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getUserType, CompetitionUserTypeEnum.PERSONAL.getCode())
            .eq(BizCompetitionApply::getUserId, userId)
        );
        competitionIds.addAll(personalApplies.stream()
            .map(BizCompetitionApply::getCompetitionId)
            .collect(Collectors.toSet()));

        // 查询团队参与的竞赛
        List<BizCompetitionTeamUserVo> teamUserList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>()
            .eq(BizCompetitionTeamUser::getUserId, userId));

        if (!teamUserList.isEmpty()) {
            List<Long> teamIds = teamUserList.stream()
                .map(BizCompetitionTeamUserVo::getTeamId)
                .collect(Collectors.toList());

            List<BizCompetitionApply> teamApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getUserType, CompetitionUserTypeEnum.TEAM.getCode())
                .in(BizCompetitionApply::getTeamId, teamIds)
            );
            competitionIds.addAll(teamApplies.stream()
                .map(BizCompetitionApply::getCompetitionId)
                .collect(Collectors.toSet()));
        }

        // 根据竞赛ID查询竞赛信息
        if (competitionIds.isEmpty()) {
            return Collections.emptyList();
        }

        return baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getId, competitionIds)
            .eq(BizCompetitionInfo::getDelFlag, DelFlagEnum.NORMAL.getCode()));
    }

    @Override
    public Boolean teamApply(ApiCompetiontionReqBo.TeamApplyBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long status = bizCompetitionInfoVo.getStatus();
        if (!CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            throw new RuntimeException("非赛事报名时间");
        }
        BizCompetitionApply apply = new BizCompetitionApply();
        apply.setCompetitionId(bo.getCompetitionId());
        apply.setUserType(CompetitionUserTypeEnum.TEAM.getCode());
        apply.setTeamId(bo.getTeamId());
        apply.setApplyTime(new Date());
        apply.setCreateBy(LoginHelper.getUsername());
        apply.setCreateTime(new Date());
        apply.setApplyTime(new Date());
        apply.setApprovalUserId(LoginHelper.getUserId());
        apply.setApprovalStatus(CompetitionApplyApprovalStatusEnum.WAIT.getCode());
        return bizCompetitionApplyMapper.insert(apply)>0;
    }

    @Override
    public Boolean personalApply(ApiCompetiontionReqBo.PersonalApplyBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Long status = bizCompetitionInfoVo.getStatus();
        if (!CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            throw new RuntimeException("非赛事报名时间");
        }
        BizCompetitionApply apply = new BizCompetitionApply();
        apply.setCompetitionId(bo.getCompetitionId());
        apply.setUserType(CompetitionUserTypeEnum.TEAM.getCode());
        apply.setUserId(LoginHelper.getUserId());
        apply.setApplyTime(new Date());
        apply.setCreateBy(LoginHelper.getUsername());
        apply.setCreateTime(new Date());
        apply.setDelFlag(DelFlagEnum.NORMAL.getCode());
        apply.setApprovalUserId(LoginHelper.getUserId());
        apply.setApprovalStatus(CompetitionApplyApprovalStatusEnum.WAIT.getCode());
        return bizCompetitionApplyMapper.insert(apply)>0;
    }

    @Override
    public Boolean collect(ApiCompetiontionReqBo.CollectBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        BizCompetitionCollect add = new BizCompetitionCollect();
        add.setCompetitionId(bo.getCompetitionId());
        add.setCreateBy(LoginHelper.getUsername());
        add.setUserId(LoginHelper.getUserId());
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        return bizCompetitionCollectMapper.insert(add)>0;
    }

    @Override
    public Boolean cancelCollect(ApiCompetiontionReqBo.CancelCollectBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        BizCompetitionCollectVo bizCompetitionCollectVo = bizCompetitionCollectMapper.selectVoById(bo.getId());
        if (bizCompetitionCollectVo == null) {
            throw new RuntimeException("收藏信息不存在");
        }
        BizCompetitionCollect update = new BizCompetitionCollect();
        update.setId(bo.getId());
        update.setDelFlag(DelFlagEnum.DELETED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        return bizCompetitionCollectMapper.updateById(update)>0;
    }

    @Override
    public Boolean publish(BizCompetitionInfoPublishBo bo) {

        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        if (!CompetitionLogStatusEnum.PASS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("未审批通过赛事不能进行发布");
        }

        Date registrationStartTime = bizCompetitionInfoVo.getRegistrationStartTime();
        if (registrationStartTime.before(new Date())) {
            throw new RuntimeException("已经超过赛事开始时间，不能进行发布");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionLogStatusEnum.WAIT_FOR_REGISTRATION.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);

        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.WAIT_FOR_REGISTRATION.getCode())
            .setStatusName(CompetitionLogStatusEnum.WAIT_FOR_REGISTRATION.getMsg())
        );
        return true;
    }

    private void addLog(BizCompetitionStatusLog competitionStatusLog) {
        competitionStatusLog.setCreateBy(LoginHelper.getUsername());
        competitionStatusLog.setCreateTime(new Date());
        competitionStatusLog.setOperateTime(new Date());
        competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
        competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLogMapper.insert(competitionStatusLog);
    }
}
