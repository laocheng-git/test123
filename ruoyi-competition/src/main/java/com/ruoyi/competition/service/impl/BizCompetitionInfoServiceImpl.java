package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.BizCompetitionStatusLog;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionInfoBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoApprovalBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoInvalidBo;
import com.ruoyi.competition.enums.CompetitionInfoApprovalStatusEnum;
import com.ruoyi.competition.enums.CompetitionLogStatusEnum;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.mapper.BizCompetitionStatusLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.service.IBizCompetitionInfoService;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collection;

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
    private final BizCompetitionStatusLogMapper competitionStatusLogMapper;

    /**
     * 查询赛事信息
     */
    @Override
    public BizCompetitionInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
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

    @Override
    public Boolean approvalPass(BizCompetitionInfoApprovalBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Date date = new Date();
        // 维护赛事状态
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
        competitionStatusLogMapper.insert(competitionStatusLog);

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.PASS.getCode());
        return baseMapper.updateById(update)>0;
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
        return baseMapper.updateById(update)>0;
    }

    @Override
    public Boolean invalid(BizCompetitionInfoInvalidBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = baseMapper.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Date date = new Date();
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
        competitionStatusLogMapper.insert(competitionStatusLog);

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        return baseMapper.updateById(update)>0;
    }

    @Override
    public List<BizCompetitionInfoVo> queryApiList(ApiCompetiontionInfoBo bo) {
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
        return null;
    }
}
