package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.bo.*;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamUserVo;
import com.ruoyi.competition.domain.vo.DataOssVO;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.mapper.SysDictDataMapper;
import com.ruoyi.system.mapper.SysOssMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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
    private final BizCompetitionApplyMapper competitionApplyMapper;
    private final BizCompetitionCollectMapper bizCompetitionCollectMapper;
    private final BizEcoCommunityMapper ecoCommunityMapper;
    private final SysOssMapper sysOssMapper;
    private final BizCompetitionDatasetInfoMapper datasetInfoMapper;
    private final BizCompetitionStandardsetInfoMapper standardsetInfoMapper;
    private final SysDictDataMapper sysDictDataMapper;

    /**
     * 查询赛事信息
     */
    @Override
    public BizCompetitionInfoVo queryById(Long id){
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(id);

        BizCompetitionDatasetInfo datasetInfo = datasetInfoMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
                                        .eq(BizCompetitionDatasetInfo::getCompetitionId, id)
                                        .eq(BizCompetitionDatasetInfo::getUseFlag, CommonYesOrNoEnum.YES.getCode())
                                        .last("limit 1")
        );
        BizCompetitionStandardsetInfo standardsetInfo = standardsetInfoMapper.selectOne(new LambdaQueryWrapper<BizCompetitionStandardsetInfo>()
                                        .eq(BizCompetitionStandardsetInfo::getCompetitionId, id)
                                        .eq(BizCompetitionStandardsetInfo::getUseFlag, CommonYesOrNoEnum.YES.getCode())
                                        .last("limit 1")
        );
        bizCompetitionInfoVo.setDatasetOssUrl(datasetInfo!=null?datasetInfo.getOssUrl():null);
        bizCompetitionInfoVo.setDatasetOssName(datasetInfo!=null?datasetInfo.getFileName():null);
        bizCompetitionInfoVo.setStandardOssUrl(standardsetInfo!=null?standardsetInfo.getOssUrl():null);
        bizCompetitionInfoVo.setStandardOssName(standardsetInfo!=null?standardsetInfo.getFileName():null);

        return bizCompetitionInfoVo;
    }

    /**
     * 查询赛事信息列表
     */
    @Override
    public TableDataInfo<BizCompetitionInfoVo> queryPageList(BizCompetitionInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if(result!=null && result.getTotal()>0 ) {
            for (BizCompetitionInfoVo record : result.getRecords()) {
                Long status = record.getStatus();
                if (status< CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode()) {
                    continue;
                }
                Long modelTypeId = record.getModelTypeId();
                record.setCollectNum(bizCompetitionCollectMapper.selectCount(new LambdaQueryWrapper<BizCompetitionCollect>().eq(BizCompetitionCollect::getCompetitionId, record.getId())));
                record.setCommentNum(ecoCommunityMapper.selectCount(new LambdaQueryWrapper<BizEcoCommunity>().eq(BizEcoCommunity::getCompetitionId, record.getId())));
                List<BizCompetitionApply> bizCompetitionApplyList = competitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>().eq(BizCompetitionApply::getCompetitionId, record.getId()).last("limit 1"));
                if (CompetitionModelTypeEnum.PERSONAL.getCode().equals(modelTypeId)) {
                    record.setApplyTeamNum(0L);
                    record.setApplyUserNum(Long.valueOf(bizCompetitionApplyList.size()));
                } else if(CompetitionModelTypeEnum.TEAM.getCode().equals(modelTypeId)) {
                    List<Long> teamIdList = bizCompetitionApplyList.stream().map(BizCompetitionApply::getTeamId).collect(Collectors.toList());
                    record.setApplyTeamNum(Long.valueOf(bizCompetitionApplyList.size()));
                    Long teamUserNum = bizCompetitionTeamUserMapper.selectCount(new LambdaQueryWrapper<BizCompetitionTeamUser>().in(BizCompetitionTeamUser::getTeamId, teamIdList));
                    record.setApplyUserNum(teamUserNum);
                }
            }
        }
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
        LambdaQueryWrapper<BizCompetitionInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionInfo::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getTypeId() != null, BizCompetitionInfo::getTypeId, bo.getTypeId());
        lqw.eq(StringUtils.isNotBlank(bo.getTeamUnit()), BizCompetitionInfo::getTeamUnit, bo.getTeamUnit());
        lqw.eq(bo.getTeamNum() != null, BizCompetitionInfo::getTeamNum, bo.getTeamNum());
        lqw.eq(bo.getPublishScopeId() != null, BizCompetitionInfo::getPublishScopeId, bo.getPublishScopeId());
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
        lqw.eq(bo.getSubmitSourceCode() != null, BizCompetitionInfo::getSubmitSourceCode, bo.getSubmitSourceCode());
        lqw.eq(StringUtils.isNotBlank(bo.getSourceCodeSubmissionInstructions()), BizCompetitionInfo::getSourceCodeSubmissionInstructions, bo.getSourceCodeSubmissionInstructions());
        lqw.eq(bo.getSubmitCompetitionInformation() != null, BizCompetitionInfo::getSubmitCompetitionInformation, bo.getSubmitCompetitionInformation());
        lqw.eq(StringUtils.isNotBlank(bo.getSubmitCompetitionInformationInstructions()), BizCompetitionInfo::getSubmitCompetitionInformationInstructions, bo.getSubmitCompetitionInformationInstructions());
        lqw.eq(bo.getStatus() != null, BizCompetitionInfo::getStatus, bo.getStatus());
        lqw.eq(bo.getApplyUserId() != null, BizCompetitionInfo::getApplyUserId, bo.getApplyUserId());
        return lqw;
    }

    /**
     * 新增赛事信息
     */
    @Override
    public Long insertByBo(BizCompetitionInfoBo bo) {

        BizCompetitionInfo add = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(add);
        add.setCreateBy(LoginHelper.getUsername());
        add.setApplyUserId(LoginHelper.getUserId());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setApprovalStatus(CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode()); // 待审核
        add.setStatus(CompetitionStatusEnum.APPROVAL_ING.getCode()); // 审核中
        add.setViewNum(0L);
        add.setCollectNum(0L);

        List<DataOssVO> dataOssList = bo.getDataOssList();
        if (CollectionUtil.isNotEmpty(dataOssList)) {
            DataOssVO dataOssVO = dataOssList.get(0);
            add.setDataOssName(dataOssVO.getName());
            add.setDataOssId(dataOssVO.getOssId());
        }
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            Long datasetOssId = bo.getDatasetOss();
            Long standardOssId = bo.getStandardOss();

            SysOssVo datasetSysOssVo = sysOssMapper.selectVoById(datasetOssId);
            SysOssVo standardSysOssVo = sysOssMapper.selectVoById(standardOssId);


            BizCompetitionDatasetInfo bizCompetitionDatasetInfo = new BizCompetitionDatasetInfo()
                                                    .setCompetitionId(add.getId())
                                                    .setDelFlag(DelFlagEnum.NORMAL.getCode())
                                                    .setFileName(datasetSysOssVo.getOriginalName())
                                                    .setFileType(DatasetFileTypeEnum.getValueByCode(datasetSysOssVo.getFileSuffix()))
                                                    .setUploadTime(new Date())
                                                    .setVersion(1L)
                                                    .setUseFlag(CommonYesOrNoEnum.YES.getCode())
                                                    .setOssId(datasetOssId)
                                                    .setOssUrl(datasetSysOssVo.getUrl())
                                                    .setUserId(LoginHelper.getUserId());
            bizCompetitionDatasetInfo.setCreateBy(LoginHelper.getUsername());
            bizCompetitionDatasetInfo.setCreateTime(new Date());
            datasetInfoMapper.insert(bizCompetitionDatasetInfo);

            BizCompetitionStandardsetInfo  bizCompetitionStandardsetInfo = new BizCompetitionStandardsetInfo()
                                                                                .setCompetitionId(add.getId())
                                                                                .setDelFlag(DelFlagEnum.NORMAL.getCode())
                                                                                .setFileName(standardSysOssVo.getOriginalName())
                                                                                .setFileType(DatasetFileTypeEnum.getValueByCode(standardSysOssVo.getFileSuffix()))
                                                                                .setUploadTime(new Date())
                                                                                .setVersion(1L)
                                                                                .setUseFlag(CommonYesOrNoEnum.YES.getCode())
                                                                                .setOssId(standardOssId)
                                                                                .setOssUrl(standardSysOssVo.getUrl())
                                                                                .setUserId(LoginHelper.getUserId());
            bizCompetitionStandardsetInfo.setCreateBy(LoginHelper.getUsername());
            bizCompetitionStandardsetInfo.setCreateTime(new Date());
            standardsetInfoMapper.insert(bizCompetitionStandardsetInfo);

            Long id = add.getId();

            // 维护赛事状态
            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.CREATED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CREATED.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .setStatusName(CompetitionLogStatusEnum.APPROVAL_ING.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

        }
        return add.getId();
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
        BizCompetitionInfoVo bizCompetitionInfoVo = this.getCompetitionInfoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("赛事已开始报名,不能废弃赛事");
        }

        if (!CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非即将报名状态，不能进行作废赛事");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.INVALID.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);


        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.INVALID.getCode())
             .setStatusName(CompetitionLogStatusEnum.INVALID.getMsg())
        );

        return true;
    }

    private BizCompetitionInfoVo getCompetitionInfoById(Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(id);
        if (bizCompetitionInfoVo==null){
            return null;
        }
        // 处理报名
        Long status = bizCompetitionInfoVo.getStatus();
        Date registrationStartTime = bizCompetitionInfoVo.getRegistrationStartTime();
        Date registrationEndTime = bizCompetitionInfoVo.getRegistrationEndTime();
        if (CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode().equals(status)) {
            if (registrationStartTime.compareTo(new Date())<=0) {
                bizCompetitionInfoVo.setStatus(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode());

                BizCompetitionInfo competitionInfoUpdate = new BizCompetitionInfo();
                competitionInfoUpdate.setId(id);
                competitionInfoUpdate.setStatus(bizCompetitionInfoVo.getStatus());
                baseMapper.updateById(competitionInfoUpdate);

                this.addLog(new BizCompetitionStatusLog()
                        .setCompetitionId(id)
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode())
                        .setStatusName(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getMsg())
                        .setBusinessTime(registrationStartTime)
                );
            }
        } else  if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            if (registrationEndTime.compareTo(new Date())<=0) {
                bizCompetitionInfoVo.setStatus(CompetitionStatusEnum.REGISTRATION_ENDED.getCode());

                BizCompetitionInfo competitionInfoUpdate = new BizCompetitionInfo();
                competitionInfoUpdate.setId(id);
                competitionInfoUpdate.setStatus(bizCompetitionInfoVo.getStatus());
                baseMapper.updateById(competitionInfoUpdate);

                this.addLog(new BizCompetitionStatusLog()
                    .setCompetitionId(id)
                    .setStatusId(CompetitionLogStatusEnum.REGISTRATION_ENDED.getCode())
                    .setStatusName(CompetitionLogStatusEnum.REGISTRATION_ENDED.getMsg())
                    .setBusinessTime(registrationEndTime)
                );
            }
        }
        return bizCompetitionInfoVo;
    }

    @Override
    public TableDataInfo<BizCompetitionInfoVo> queryApiList(ApiCompetiontionReqBo.CompetiontionInfoBo bo, PageQuery pageQuery) {
        BizCompetitionInfoBo query = new BizCompetitionInfoBo();
        BeanUtil.copyProperties(bo, query);

        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(query);
        Long orderType = bo.getOrderType();
        if (ApiCompetitionOrderTypeEnum.PUBLISH_TIME.getCode().equals(orderType)) {
            lqw.orderByDesc(BizCompetitionInfo::getCreateTime);
        } else if (ApiCompetitionOrderTypeEnum.HOT.getCode().equals(orderType)) {
            lqw.orderByDesc(BizCompetitionInfo::getCollectNum);
        }
        lqw.ge(BizCompetitionInfo::getStatus,CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode());
        Page<BizCompetitionInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<BizCompetitionInfoVo> relatedCompetitionList() {
        Long userId = LoginHelper.getUserId();
        Set<Long> competitionIds = new HashSet<>();

        // 查询个人参与的竞赛
        List<BizCompetitionApply> personalApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getUserType, CompetitionModelTypeEnum.PERSONAL.getCode())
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
                .eq(BizCompetitionApply::getUserType, CompetitionModelTypeEnum.TEAM.getCode())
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
        apply.setUserType(CompetitionModelTypeEnum.TEAM.getCode());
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
        apply.setUserType(CompetitionModelTypeEnum.TEAM.getCode());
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
        update.setStatus(CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode());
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

    @Override
    public Boolean revoke(BizCompetitionInfoRevokeBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode().equals(approvalStatus)) {
            throw new RuntimeException("非审核中状态，不能进行撤销");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);


        this.addLog(new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.CANCELED.getCode())
            .setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.CANCELED.getMsg())
            .setAuditOpinion(bo.getReason())
        );

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean cancel(BizCompetitionInfoCancelBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("非审核通过状态，不能进行取消");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        baseMapper.updateById(update);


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
    public Boolean view(Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(id);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(id);
        update.setViewNum(bizCompetitionInfoVo.getViewNum() + 1);
        return baseMapper.updateById(update)>0;
    }

    @Override
    public Long reSubmit(BizCompetitionInfoReSubmitBo bo) {
        BizCompetitionInfo add = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(add);
        add.setCreateBy(LoginHelper.getUsername());
        add.setApplyUserId(LoginHelper.getUserId());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setApprovalStatus(CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode()); // 待审核
        add.setStatus(CompetitionStatusEnum.APPROVAL_ING.getCode()); // 审核中
        add.setViewNum(0L);
        add.setCollectNum(0L);

        List<DataOssVO> dataOssList = bo.getDataOssList();
        if (CollectionUtil.isNotEmpty(dataOssList)) {
            DataOssVO dataOssVO = dataOssList.get(0);
            add.setDataOssName(dataOssVO.getName());
            add.setDataOssId(dataOssVO.getOssId());
        }
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {

            // 复制标准集和数据集
            Long competitionId = bo.getCompetitionId();
            List<BizCompetitionDatasetInfo> datasetInfoList= datasetInfoMapper.selectList(new LambdaQueryWrapper<BizCompetitionDatasetInfo>().eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId));
            List<BizCompetitionStandardsetInfo> standardsetInfoList = standardsetInfoMapper.selectList(new LambdaQueryWrapper<BizCompetitionStandardsetInfo>().eq(BizCompetitionStandardsetInfo::getCompetitionId, competitionId));
            for (BizCompetitionDatasetInfo item : datasetInfoList) {
                item.setCompetitionId(add.getId());
                datasetInfoMapper.insert(item);
            }
            for (BizCompetitionStandardsetInfo item : standardsetInfoList) {
                item.setCompetitionId(add.getId());
                standardsetInfoMapper.insert(item);
            }

            Long datasetOssId = bo.getDatasetOss();
            Long standardOssId = bo.getStandardOss();

            if (!datasetInfoList.stream().map(BizCompetitionDatasetInfo::getOssId).collect(Collectors.toList()).contains(datasetOssId)) {
                LambdaUpdateWrapper<BizCompetitionDatasetInfo> updateWrapper = new LambdaUpdateWrapper<BizCompetitionDatasetInfo>()
                    .set(BizCompetitionDatasetInfo::getUseFlag, CommonYesOrNoEnum.NO.getCode())
                    .eq(BizCompetitionDatasetInfo::getCompetitionId, add.getId())
                    .eq(BizCompetitionDatasetInfo::getDelFlag, DelFlagEnum.NORMAL.getCode());
                datasetInfoMapper.update(null, updateWrapper);
                // 获取最大版本号
                Long maxVersion = datasetInfoList.stream()
                    .map(BizCompetitionDatasetInfo::getVersion)
                    .max(Comparator.naturalOrder())
                    .orElse(0L);
                SysOssVo datasetSysOssVo = sysOssMapper.selectVoById(datasetOssId);
                BizCompetitionDatasetInfo bizCompetitionDatasetInfo = new BizCompetitionDatasetInfo()
                    .setCompetitionId(add.getId())
                    .setDelFlag(DelFlagEnum.NORMAL.getCode())
                    .setFileName(datasetSysOssVo.getOriginalName())
                    .setFileType(DatasetFileTypeEnum.getValueByCode(datasetSysOssVo.getFileSuffix()))
                    .setUploadTime(new Date())
                    .setVersion(maxVersion+1)
                    .setUseFlag(CommonYesOrNoEnum.YES.getCode())
                    .setOssId(datasetOssId)
                    .setOssUrl(datasetSysOssVo.getUrl())
                    .setUserId(LoginHelper.getUserId());
                bizCompetitionDatasetInfo.setCreateBy(LoginHelper.getUsername());
                bizCompetitionDatasetInfo.setCreateTime(new Date());
                datasetInfoMapper.insert(bizCompetitionDatasetInfo);
            }

            if (!standardsetInfoList.stream().map(BizCompetitionStandardsetInfo::getOssId).collect(Collectors.toList()).contains(standardOssId)) {
                LambdaUpdateWrapper<BizCompetitionStandardsetInfo> updateWrapper = new LambdaUpdateWrapper<BizCompetitionStandardsetInfo>()
                    .set(BizCompetitionStandardsetInfo::getUseFlag, CommonYesOrNoEnum.NO.getCode())
                    .eq(BizCompetitionStandardsetInfo::getCompetitionId, add.getId())
                    .eq(BizCompetitionStandardsetInfo::getDelFlag, DelFlagEnum.NORMAL.getCode());
                standardsetInfoMapper.update(null, updateWrapper);
                SysOssVo standardSysOssVo = sysOssMapper.selectVoById(standardOssId);
                // 获取最大版本号
                Long maxVersion = standardsetInfoList.stream()
                    .map(BizCompetitionStandardsetInfo::getVersion)
                    .max(Comparator.naturalOrder())
                    .orElse(0L);
                BizCompetitionStandardsetInfo  bizCompetitionStandardsetInfo = new BizCompetitionStandardsetInfo()
                    .setCompetitionId(add.getId())
                    .setDelFlag(DelFlagEnum.NORMAL.getCode())
                    .setFileName(standardSysOssVo.getOriginalName())
                    .setFileType(DatasetFileTypeEnum.getValueByCode(standardSysOssVo.getFileSuffix()))
                    .setUploadTime(new Date())
                    .setVersion(maxVersion+1)
                    .setUseFlag(CommonYesOrNoEnum.YES.getCode())
                    .setOssId(standardOssId)
                    .setOssUrl(standardSysOssVo.getUrl())
                    .setUserId(LoginHelper.getUserId());
                bizCompetitionStandardsetInfo.setCreateBy(LoginHelper.getUsername());
                bizCompetitionStandardsetInfo.setCreateTime(new Date());
                standardsetInfoMapper.insert(bizCompetitionStandardsetInfo);
            }

            Long id = add.getId();
            // 维护赛事状态
            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.CREATED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CREATED.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

            this.addLog(new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .setStatusName(CompetitionLogStatusEnum.APPROVAL_ING.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

        }
        return add.getId();
    }

    private void addLog(BizCompetitionStatusLog competitionStatusLog) {
        competitionStatusLog.setCreateBy(LoginHelper.getUsername());
        competitionStatusLog.setCreateTime(new Date());
        competitionStatusLog.setOperateTime(new Date());
        competitionStatusLog.setOperateUserId(LoginHelper.getUserId());
        competitionStatusLog.setOperateUserName(LoginHelper.getUsername());
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLogMapper.insert(competitionStatusLog);

        // 当审批通过时，将审批中的状态修改为已删除
        if (CompetitionLogStatusEnum.PASS.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.NOT_PASS.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.INVALID.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.CANCELED.getCode().equals(competitionStatusLog.getStatusId())
        ) {
            LambdaUpdateWrapper<BizCompetitionStatusLog> updateWrapper = new LambdaUpdateWrapper<BizCompetitionStatusLog>()
                .set(BizCompetitionStatusLog::getDelFlag, DelFlagEnum.DELETED.getCode())
                .eq(BizCompetitionStatusLog::getCompetitionId, competitionStatusLog.getCompetitionId())
                .eq(BizCompetitionStatusLog::getStatusId, CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .eq(BizCompetitionStatusLog::getDelFlag, DelFlagEnum.NORMAL.getCode());
            competitionStatusLogMapper.update(null, updateWrapper);
        }
    }
}
