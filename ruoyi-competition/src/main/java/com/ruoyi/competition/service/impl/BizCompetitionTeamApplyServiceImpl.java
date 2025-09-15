package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.BizCompetitionTeam;
import com.ruoyi.competition.domain.BizCompetitionTeamApply;
import com.ruoyi.competition.domain.BizCompetitionTeamUser;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamApplyBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.mapper.BizCompetitionTeamApplyMapper;
import com.ruoyi.competition.service.IBizCompetitionTeamApplyService;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import com.ruoyi.competition.service.IBizCompetitionTeamUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 参赛队伍申请信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionTeamApplyServiceImpl implements IBizCompetitionTeamApplyService {

    private final BizCompetitionTeamApplyMapper baseMapper;
    private final IBizCompetitionTeamService bizCompetitionTeamService;
    private final IBizCompetitionTeamUserService bizCompetitionTeamUserService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 查询参赛队伍申请信息
     */
    @Override
    public BizCompetitionTeamApplyVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询参赛队伍申请信息列表
     */
    @Override
    public TableDataInfo<BizCompetitionTeamApplyVo> queryPageList(BizCompetitionTeamApplyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionTeamApplyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询参赛队伍申请信息列表
     */
    @Override
    public List<BizCompetitionTeamApplyVo> queryList(BizCompetitionTeamApplyBo bo) {
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionTeamApply> buildQueryWrapper(BizCompetitionTeamApplyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getTeamId()!=null, BizCompetitionTeamApply::getTeamId, bo.getTeamId());
        lqw.eq(bo.getUserId() != null, BizCompetitionTeamApply::getUserId, bo.getUserId());
        lqw.eq(bo.getStatus() != null, BizCompetitionTeamApply::getStatus, bo.getStatus());
        lqw.eq(bo.getApplyTime() != null, BizCompetitionTeamApply::getApplyTime, bo.getApplyTime());
        return lqw;
    }

    /**
     * 新增参赛队伍申请信息
     */
    @Override
    public Boolean insertByBo(BizCompetitionTeamApplyBo bo) {
        BizCompetitionTeamApply add = BeanUtil.toBean(bo, BizCompetitionTeamApply.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改参赛队伍申请信息
     */
    @Override
    public Boolean updateByBo(BizCompetitionTeamApplyBo bo) {
        BizCompetitionTeamApply update = BeanUtil.toBean(bo, BizCompetitionTeamApply.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionTeamApply entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除参赛队伍申请信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizCompetitionTeamApplyVo> applyList() {

      /*  List<BizCompetitionTeam> bizCompetitionTeams = bizCompetitionTeamService.queryLeadMeList(LoginHelper.getUserId());

        if (CollectionUtil.isEmpty(bizCompetitionTeams)) {
            return Collections.emptyList();
        }
        List<Long> teamIds = bizCompetitionTeams.stream().map(BizCompetitionTeam::getId).collect(Collectors.toList());

        return baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamApply>().eq(BizCompetitionTeamApply::getStatus, 0)
            .in(BizCompetitionTeamApply::getTeamId, teamIds).orderByDesc(BizCompetitionTeamApply::getApplyTime));*/

        List<BizCompetitionTeamApplyVo> bizCompetitionTeamApplyVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamApply>()
            .eq(BizCompetitionTeamApply::getStatus, 0)
            .eq(BizCompetitionTeamApply::getApprovalUserId, LoginHelper.getUserId())
            .orderByDesc(BizCompetitionTeamApply::getApplyTime)
        );
        return bizCompetitionTeamApplyVos;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean applyPass(ApiTeamReqBo.ApplyPassBo bo) {

        BizCompetitionTeamApplyVo bizCompetitionTeamApplyVo = baseMapper.selectVoById(bo.getApplyId());
        if (bizCompetitionTeamApplyVo == null) {
            throw new ValidateParamException("申请不存在");
        }

        // 检查申请是否已经被处理过
        if (!bizCompetitionTeamApplyVo.getStatus().equals(CompetitionApplyApprovalStatusEnum.WAIT.getCode())) {
            throw new ValidateParamException("非审核状态");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(bizCompetitionTeamApplyVo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        // 如果
        if (!bizCompetitionTeamApplyVo.getApprovalUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("没有审批权限");
        }

       /* if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("非队长没有审批权限");
        }*/

        BizCompetitionTeamApply bizCompetitionTeamApply = new BizCompetitionTeamApply();
        bizCompetitionTeamApply.setId(bo.getApplyId());
        bizCompetitionTeamApply.setStatus(TeamApplyStatusEnum.PASS.getCode());
        bizCompetitionTeamApply.setUpdateBy(LoginHelper.getUsername());
        bizCompetitionTeamApply.setUpdateTime(new Date());
        baseMapper.updateById(bizCompetitionTeamApply);

        BizCompetitionTeamUser bizCompetitionTeamUser = new BizCompetitionTeamUser();
        bizCompetitionTeamUser.setTeamId(bizCompetitionTeamApplyVo.getTeamId());
        bizCompetitionTeamUser.setUserId(bizCompetitionTeamApplyVo.getUserId());
        bizCompetitionTeamUser.setCreateBy(LoginHelper.getUsername());
        bizCompetitionTeamUser.setCreateTime(new Date());
        bizCompetitionTeamUser.setLeader(CommonYesOrNoEnum.NO.getCode());
        bizCompetitionTeamUser.setDelFlag(DelFlagEnum.NORMAL.getCode());
        bizCompetitionTeamUserService.insert(bizCompetitionTeamUser);

        BizCompetitionTeam bizCompetitionTeam = new BizCompetitionTeam();
        bizCompetitionTeam.setId(bizCompetitionTeamApplyVo.getTeamId());
        bizCompetitionTeam.setTeamNum(bizCompetitionTeamVo.getTeamNum() + 1);
        bizCompetitionTeamService.updateById(bizCompetitionTeam);

        if (bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            String messageContent = "%s同意你加入%s队伍";
            messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "申请加入队伍结果通知", messageContent, bizCompetitionTeamApplyVo.getUserId(), LoginHelper.getNickName()));
        } else {
            String messageContent = "%s已同意加入%s队伍";
            messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "申请加入队伍结果通知", messageContent, bizCompetitionTeam.getLeaderUserId(), LoginHelper.getNickName()));
        }

        return true;
    }

    /**
     * 申请拒绝
     *
     * @param bo
     * @return
     */
    @Override
    public Boolean applyRefuse(ApiTeamReqBo.ApplyRefuseBo bo) {
        BizCompetitionTeamApplyVo bizCompetitionTeamApplyVo = baseMapper.selectVoById(bo.getApplyId());
        if (bizCompetitionTeamApplyVo == null) {
            throw new ValidateParamException("申请不存在");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(bizCompetitionTeamApplyVo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        if (!bizCompetitionTeamApplyVo.getApprovalUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("没有审批权限");
        }

       /* if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("非队长没有审批权限");
        }*/

        BizCompetitionTeamApply bizCompetitionTeamApply = new BizCompetitionTeamApply();
        bizCompetitionTeamApply.setId(bo.getApplyId());
        bizCompetitionTeamApply.setStatus(CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode());
        bizCompetitionTeamApply.setUpdateBy(LoginHelper.getUsername());
        bizCompetitionTeamApply.setUpdateTime(new Date());
        int result = baseMapper.updateById(bizCompetitionTeamApply);

        if (bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            String messageContent = "%s拒绝你加入%s队伍";
            messageContent = String.format(messageContent, LoginHelper.getUsername(), bizCompetitionTeamVo.getTeamName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(),
                "申请加入队伍结果通知", messageContent, bizCompetitionTeamApplyVo.getUserId(), LoginHelper.getUsername()));
        } else {
            String messageContent = "%s已拒绝加入%s队伍";
            messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "申请加入队伍结果通知", messageContent, bizCompetitionTeamVo.getLeaderUserId(), LoginHelper.getNickName()));
        }
        return result > 0;
    }
}
