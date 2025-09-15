package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysTeamUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.BizCompetitionTeam;
import com.ruoyi.competition.domain.BizCompetitionTeamApply;
import com.ruoyi.competition.domain.BizCompetitionTeamUser;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import com.ruoyi.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 参赛队伍Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizCompetitionTeamServiceImpl implements IBizCompetitionTeamService {

    private final SysUserRepository userRepository;
    private final BizCompetitionTeamMapper baseMapper;
    private final CompetitionInfoRepository competitionInfoRepository;
    private final BizCompetitionTeamUserMapper bizCompetitionTeamUserMapper;
    private final BizCompetitionTeamApplyMapper bizCompetitionTeamApplyMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final BizCompetitionModelMapper bizCompetitionModelMapper;

    private final ApplicationEventPublisher eventPublisher;

    /**
     * 查询参赛队伍
     */
    @Override
    public BizCompetitionTeamVo queryById(Long id){
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(id);
        return bizCompetitionTeamVo;
    }

    /**
     * 查询参赛队伍
     */
    @Override
    public BizCompetitionTeamVo queryApiById(Long id){
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(id);
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }
        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>()
//            .eq(BizCompetitionTeamUser::getLeader, 0L)
            .eq(BizCompetitionTeamUser::getTeamId, id));
        if (CollectionUtil.isEmpty(bizCompetitionTeamUserVoList)) {
            return bizCompetitionTeamVo;
        }
        List<Long> userIdList = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
        List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
        List<BizSysTeamUserVo> sysUserVos = BeanUtil.copyToList(sysUsers, BizSysTeamUserVo.class);
        this.addTeamUserId(sysUserVos,  bizCompetitionTeamUserVoList, LoginHelper.getUserId());

        bizCompetitionTeamVo.setTeamMemberList(sysUserVos);
        return bizCompetitionTeamVo;
    }

    private void addTeamUserId(List<BizSysTeamUserVo> sysUserVos, List<BizCompetitionTeamUserVo> list, Long userId) {
        log.info("userId----------------------{}", userId );
        for (BizSysTeamUserVo sysUserVo : sysUserVos) {
            BizCompetitionTeamUserVo bizCompetitionTeamUserVo = list.stream().filter(item -> item.getUserId().equals(sysUserVo.getUserId())).findFirst().orElse(null);
            sysUserVo.setTeamUserId(bizCompetitionTeamUserVo!=null?bizCompetitionTeamUserVo.getId():null);
            log.info("bizCompetitionTeamUserVo.getUserId()----------------------{}", bizCompetitionTeamUserVo.getUserId() );
            sysUserVo.setIsSelf(bizCompetitionTeamUserVo.getUserId().equals(userId));
        }
    }

    /**
     * 查询参赛队伍列表
     */
    @Override
    public TableDataInfo<BizCompetitionTeamVo> queryPageList(BizCompetitionTeamBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionTeam> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionTeamVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询参赛队伍列表
     */
    @Override
    public List<BizCompetitionTeamVo> queryList(BizCompetitionTeamBo bo) {
        LambdaQueryWrapper<BizCompetitionTeam> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionTeam> buildQueryWrapper(BizCompetitionTeamBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionTeam> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getTeamName()), BizCompetitionTeam::getTeamName, bo.getTeamName());
        lqw.eq(StringUtils.isNotBlank(bo.getTeamDesc()), BizCompetitionTeam::getTeamDesc, bo.getTeamDesc());
        return lqw;
    }

    /**
     * 新增参赛队伍
     */
    @Override
    public Boolean insertByBo(BizCompetitionTeamBo bo) {
        BizCompetitionTeam add = BeanUtil.toBean(bo, BizCompetitionTeam.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改参赛队伍
     */
    @Override
    public Boolean updateByBo(BizCompetitionTeamBo bo) {
        BizCompetitionTeam update = BeanUtil.toBean(bo, BizCompetitionTeam.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionTeam entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除参赛队伍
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
    public Boolean createTeam(ApiTeamReqBo.CreateBo createBo) {
        Long inviteNum = 0L;
        String userIds = createBo.getUserIds();
        Set<Long> longSet = new HashSet<Long>();
        if (StringUtils.isNotBlank(userIds)) {
            longSet = Arrays.stream(userIds.split(","))
                .filter(Objects::nonNull)                // 过滤 null
                .filter(s -> s.matches("\\d+"))          // 只保留纯数字
                .map(Long::valueOf)
                .collect(Collectors.toSet());
            if (longSet != null && !longSet.isEmpty()) {
                for (Long userId : longSet) {
                    SysUser sysUser = userRepository.selectById(userId);
                    if (sysUser==null) {
                        throw new ValidateParamException("用户【"+userId+"】不存在");
                    }

                    if (userId.equals(LoginHelper.getUserId())) {
                        throw new ValidateParamException("不能邀请自己加入");
                    }
                    inviteNum++;
                }
            }
        }

        Long count = baseMapper.selectCount(new LambdaQueryWrapper<BizCompetitionTeam>()
                            .eq(BizCompetitionTeam::getTeamName, createBo.getName()));
        if (count>0) {
            throw new ValidateParamException("队伍名称已存在");
        }

        BizCompetitionTeam addBo = new BizCompetitionTeam();
        addBo.setTeamName(createBo.getName());
        addBo.setTeamDesc(createBo.getDesc());
        addBo.setLeaderUserId(LoginHelper.getUserId());
        addBo.setLeaderUserName(LoginHelper.getNickName());
        addBo.setCreateBy(LoginHelper.getUsername());
        addBo.setCreateTime(new Date());
        addBo.setDelFlag(DelFlagEnum.NORMAL.getCode());
        addBo.setTeamNum(1L);
        baseMapper.insert(addBo);

        Long teamId = addBo.getId();
        List<BizCompetitionTeamApply> teamApplyList = new ArrayList<BizCompetitionTeamApply>();
        if (longSet != null && !longSet.isEmpty()) {
            for (Long userId : longSet) {
                SysUser sysUser = userRepository.selectById(userId);
              /*  BizCompetitionTeamUser teamUser = new BizCompetitionTeamUser();
                teamUser.setTeamId(teamId);
                teamUser.setTeamName(addBo.getTeamName());
                teamUser.setUserId(userId);
                teamUser.setUserName(sysUser.getNickName());
                teamUser.setCreateBy(LoginHelper.getUsername());
                teamUser.setCreateTime(new Date());
                teamUser.setDelFlag(DelFlagEnum.NORMAL.getCode());
                teamUser.setLeader(CommonYesOrNoEnum.NO.getCode());
                teamUsers.add(teamUser);*/

                BizCompetitionTeamApply teamApply = new BizCompetitionTeamApply();
                teamApply.setTeamId(teamId);
                teamApply.setTeamName(addBo.getTeamName());
                teamApply.setUserId(userId);
                teamApply.setUserName(sysUser.getNickName());
                teamApply.setCreateBy(LoginHelper.getUsername());
                teamApply.setCreateTime(new Date());
                teamApply.setDelFlag(DelFlagEnum.NORMAL.getCode());
                teamApply.setStatus(TeamApplyStatusEnum.WAIT.getCode());
                teamApply.setApprovalUserId(userId);
                teamApplyList.add(teamApply);
            }
        }
        if (CollectionUtil.isNotEmpty(teamApplyList)) {
            bizCompetitionTeamApplyMapper.insertBatch(teamApplyList);
        }

        BizCompetitionTeamUser leadUser = new BizCompetitionTeamUser();
        leadUser.setTeamId(teamId);
        leadUser.setTeamName(createBo.getName());
        leadUser.setUserId(LoginHelper.getUserId());
        leadUser.setUserName(LoginHelper.getNickName());
        leadUser.setCreateBy(LoginHelper.getUsername());
        leadUser.setCreateTime(new Date());
        leadUser.setDelFlag(DelFlagEnum.NORMAL.getCode());
        leadUser.setLeader(CommonYesOrNoEnum.YES.getCode());

        int addResult = bizCompetitionTeamUserMapper.insert(leadUser);
        if (addResult>0) {
            for (Long userId : longSet) {
                String messageContent = "%s邀请你加入%s队伍";
                messageContent = String.format(messageContent, LoginHelper.getUsername(), createBo.getName());
                eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "队伍邀请通知", messageContent, userId, LoginHelper.getUsername()));
            }
        }
        return addResult>0;
    }

    @Override
    public Boolean join(ApiTeamReqBo.JoinBo joinBo) {

        Long count = baseMapper.selectCount(new LambdaQueryWrapper<BizCompetitionTeam>()
            .eq(BizCompetitionTeam::getTeamName, joinBo.getName()));
        if (count == 0) {
            throw new ValidateParamException("队伍不存在");
        }
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionTeam>()
            .eq(BizCompetitionTeam::getTeamName, joinBo.getName())
            .last("limit 1")
        );
        boolean checkFlag = this.validateRelateCompetition(bizCompetitionTeamVo.getId(), CompetitionBizTypeEnum.TEAM.getCode(), true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛不可加入");
        }
        Long teamId = bizCompetitionTeamVo.getId();
        Long aLong = bizCompetitionTeamUserMapper.selectCount(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, teamId)
            .eq(BizCompetitionTeamUser::getUserId, LoginHelper.getUserId()));
        if (aLong > 0) {
            throw new ValidateParamException("已经在该队伍中");
        }
        BizCompetitionTeamApplyVo bizCompetitionTeamApplyVo = bizCompetitionTeamApplyMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionTeamApply>()
            .eq(BizCompetitionTeamApply::getTeamId, teamId)
            .eq(BizCompetitionTeamApply::getUserId, LoginHelper.getUserId())
            .orderByDesc(BizCompetitionTeamApply::getApplyTime)
            .last("limit 1"));
        if (bizCompetitionTeamApplyVo !=null && bizCompetitionTeamApplyVo.getStatus() == 0) {
            throw new ValidateParamException("已存在申请信息，无需重复申请");
        }

        BizCompetitionTeamApply addBo = new BizCompetitionTeamApply();
        addBo.setTeamId(teamId);
        addBo.setTeamName(bizCompetitionTeamVo.getTeamName());
        addBo.setApplyTime(new Date());
        addBo.setUserId(LoginHelper.getUserId());
        addBo.setApprovalUserId(bizCompetitionTeamVo.getLeaderUserId());
        addBo.setCreateBy(LoginHelper.getUsername());
        addBo.setCreateTime(new Date());
        addBo.setStatus(TeamApplyStatusEnum.WAIT.getCode());
        addBo.setUserName(LoginHelper.getNickName());
        addBo.setDelFlag(DelFlagEnum.NORMAL.getCode());
        return bizCompetitionTeamApplyMapper.insert(addBo) > 0;
    }

    /**
     * 解散队伍
     * @param dismissBo
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean dismiss(ApiTeamReqBo.DismissBo dismissBo) {
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(dismissBo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("没有权限解散队伍");
        }

        // 校验业务对应的相关赛事,是否有申请通过且未结束的;如果存在则不允许操作
        boolean checkFlag = this.validateRelateCompetition(dismissBo.getTeamId(), CompetitionBizTypeEnum.TEAM.getCode(), true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛,不允许解散队伍");
        }

        // 如果存在报名审核中的赛事，则直接删除
        this.delApprovalApplyCompetition(dismissBo.getTeamId());

        baseMapper.deleteById(dismissBo.getTeamId());


        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, dismissBo.getTeamId()));
        if (CollectionUtil.isNotEmpty(bizCompetitionTeamUserVoList)) {
            List<Long> userIds = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
            bizCompetitionTeamUserMapper.deleteBatchIds(userIds);

            for (Long userId : userIds) {
                // 自己无需通知
                if (userId.equals(LoginHelper.getUserId())) {
                    continue;
                }
                String messageContent = "%s解散了%s队伍";
                messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
                eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "队伍解散通知", messageContent, userId, LoginHelper.getUsername()));
            }
        }



        return true;
    }

    /**
     * 删除待审批数据
     * @param teamId
     */
    private void delApprovalApplyCompetition(Long teamId) {
        bizCompetitionApplyMapper.delete(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizId, teamId)
            .eq(BizCompetitionApply::getBizType, CompetitionBizTypeEnum.TEAM.getCode())
            .in(BizCompetitionApply::getApprovalStatus, Arrays.asList(CompetitionApplyApprovalStatusEnum.WAIT.getCode()))
            .eq(BizCompetitionApply::getDelFlag, DelFlagEnum.NORMAL.getCode()));
    }

    /**
     * 校验业务对应的相关赛事,是否有申请通过且未结束的;如果存在则不允许操作
     * @param bizId
     * @param bizType
     * @param ingFlag  是否包含审核中 false 不包含, true 包含
     */
    private boolean validateRelateCompetition(Long bizId, Long bizType, boolean ingFlag) {
        List<BizCompetitionApplyVo> bizCompetitionApplyVoList = new ArrayList<>();
        if (ingFlag) {
            bizCompetitionApplyVoList = bizCompetitionApplyMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getBizId, bizId)
                .eq(BizCompetitionApply::getBizType, bizType)
                .in(BizCompetitionApply::getApprovalStatus, Arrays.asList(CompetitionApplyApprovalStatusEnum.WAIT.getCode(), CompetitionApplyApprovalStatusEnum.PASS.getCode()))
                .eq(BizCompetitionApply::getDelFlag, DelFlagEnum.NORMAL.getCode()));
            if (CollectionUtil.isEmpty(bizCompetitionApplyVoList)) {
                return true;
            }
        } else {
            // 申请通过赛事
            bizCompetitionApplyVoList = bizCompetitionApplyMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getBizId, bizId)
                .eq(BizCompetitionApply::getBizType, bizType)
                .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
                .eq(BizCompetitionApply::getDelFlag, DelFlagEnum.NORMAL.getCode()));
            if (CollectionUtil.isEmpty(bizCompetitionApplyVoList)) {
                return true;
            }
        }

        if (CollectionUtil.isNotEmpty(bizCompetitionApplyVoList)) {
            List<Long> competitionIdList = bizCompetitionApplyVoList.stream().map(BizCompetitionApplyVo::getCompetitionId).collect(Collectors.toList());
            List<Long> notStatusList = Arrays.asList(CompetitionStatusEnum.CANCELED.getCode(),
                            CompetitionStatusEnum.FINISH.getCode(),
                            CompetitionStatusEnum.INVALID.getCode()
            );
            long runningCount = competitionInfoRepository.selectCountByIdsAndModelType(competitionIdList, bizType, notStatusList);
            if (runningCount > 0) {
                return false;
            }
        }

        return true;
    }


    /**
     * 移除队员
     *
     * @param bo
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean removeUser(ApiTeamReqBo.RemoveUserBo bo) {
        BizCompetitionTeamUserVo bizCompetitionTeamUserVo = bizCompetitionTeamUserMapper.selectVoById(bo.getTeamUserId());
        if (bizCompetitionTeamUserVo == null) {
            throw new ValidateParamException("队员不存在");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("没有权限移除队员");
        }

        if (bo.getTeamUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("不能移除自己");
        }

        boolean checkFlag = this.validateRelateCompetition(bo.getTeamId(), CompetitionBizTypeEnum.TEAM.getCode(), true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛,不允许移除队员");
        }
        boolean flag = bizCompetitionTeamUserMapper.deleteById(bo.getTeamUserId())>0;

        BizCompetitionTeam bizCompetitionTeam = new BizCompetitionTeam();
        bizCompetitionTeam.setId(bo.getTeamId());
        bizCompetitionTeam.setTeamNum(bizCompetitionTeamVo.getTeamNum() - 1);
        baseMapper.updateById(bizCompetitionTeam);

        String messageContent = "%s将你从%s队伍中移除";
        messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
        eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "移除退伍成员", messageContent, bizCompetitionTeamUserVo.getUserId(), LoginHelper.getUsername()));
        return flag;
    }

    @Override
    public List<BizCompetitionTeamVo> myTeamList() {

        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVos = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>()
            .eq(BizCompetitionTeamUser::getUserId, LoginHelper.getUserId()));

        if (CollectionUtil.isEmpty(bizCompetitionTeamUserVos)) {
            return Collections.emptyList();
        }
        List<Long> teamIds = bizCompetitionTeamUserVos.stream().map(BizCompetitionTeamUserVo::getTeamId).collect(Collectors.toList());
        List<BizCompetitionTeamVo> bizCompetitionTeamVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeam>().in(BizCompetitionTeam::getId, teamIds).orderByDesc(BizCompetitionTeam::getCreateTime));
        if (!CollectionUtil.isEmpty(bizCompetitionTeamVos)) {
            bizCompetitionTeamVos.stream().forEach(item-> {
                // 设置是否队长
                item.setIsLeader(item.getLeaderUserId().equals(LoginHelper.getUserId())?1L:0L);
            });
        }
        return bizCompetitionTeamVos;
    }

    /**
     * 移交队长
     * @param bo
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean transferLeader(ApiTeamReqBo.TransferLeaderBo bo) {

        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        boolean checkFlag = this.validateRelateCompetition(bo.getTeamId(), CompetitionBizTypeEnum.TEAM.getCode(),  true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛,不允许移交队长操作");
        }

        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("没有权限移交队长");
        }

        BizCompetitionTeamUser competitionTeamUser = bizCompetitionTeamUserMapper.selectById(bo.getUserId());
        if (competitionTeamUser == null) {
            throw new ValidateParamException("用户不存在");
        }
        if (!competitionTeamUser.getTeamId().equals(bo.getTeamId())) {
            throw new ValidateParamException("用户并不在该队伍");
        }


        if (competitionTeamUser == null) {
            throw new ValidateParamException("用户不存在");
        }

        if(competitionTeamUser.getUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("不能移交队长给自己");
        }
        SysUser sysUser = userRepository.selectById(competitionTeamUser.getUserId());
        if (sysUser == null) {
            throw new ValidateParamException("用户不存在");
        }

        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVos = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>()
            .eq(BizCompetitionTeamUser::getTeamId, bo.getTeamId()));
        if (CollectionUtil.isEmpty(bizCompetitionTeamUserVos)) {
            throw new ValidateParamException("队伍没有队员");
        }

        BizCompetitionTeam bizCompetitionTeam = new BizCompetitionTeam();
        bizCompetitionTeam.setId(bo.getTeamId());
        bizCompetitionTeam.setLeaderUserId(competitionTeamUser.getUserId());
        bizCompetitionTeam.setLeaderUserName(sysUser.getNickName());
        bizCompetitionTeam.setUpdateTime(new Date());
        bizCompetitionTeam.setUpdateBy(LoginHelper.getUsername());
        baseMapper.updateById(bizCompetitionTeam);


        BizCompetitionTeamUserVo bizCompetitionTeamUserVo = bizCompetitionTeamUserVos.stream()
            .filter(item -> item.getUserId().equals(LoginHelper.getUserId())).findFirst().orElse(null);
        if (bizCompetitionTeamUserVo != null) {
            BizCompetitionTeamUser bizCompetitionTeamUser = new BizCompetitionTeamUser();
            bizCompetitionTeamUser.setId(bizCompetitionTeamUserVo.getId());
            bizCompetitionTeamUser.setLeader(0L);
            bizCompetitionTeamUser.setUpdateTime(new Date());
            bizCompetitionTeamUser.setUpdateBy(LoginHelper.getUsername());
            bizCompetitionTeamUserMapper.updateById(bizCompetitionTeamUser);
        }

        BizCompetitionTeamUserVo bizCompetitionTeamUserVo2 = bizCompetitionTeamUserVos.stream()
                .filter(item -> item.getId().equals(bo.getUserId())).findFirst().orElse(null);
        if (bizCompetitionTeamUserVo2 != null) {
            BizCompetitionTeamUser bizCompetitionTeamUser = new BizCompetitionTeamUser();
            bizCompetitionTeamUser.setId(bizCompetitionTeamUserVo2.getId());
            bizCompetitionTeamUser.setLeader(1L);
            bizCompetitionTeamUser.setUpdateTime(new Date());
            bizCompetitionTeamUser.setUpdateBy(LoginHelper.getUsername());
            bizCompetitionTeamUserMapper.updateById(bizCompetitionTeamUser);
        }

        String messageContent = "%s成为%s队伍的队长";
        messageContent = String.format(messageContent, sysUser.getUserName(), bizCompetitionTeamVo.getTeamName());
        eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "队长移交通知", messageContent, competitionTeamUser.getUserId(), LoginHelper.getUsername()));

        // 移交队长后，将历史申请消息进行删除，新增申请通知新的队长
        List<BizCompetitionTeamApply> bizCompetitionTeamApplies = bizCompetitionTeamApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionTeamApply>()
            .eq(BizCompetitionTeamApply::getUserId, LoginHelper.getUserId())
            .eq(BizCompetitionTeamApply::getStatus, CompetitionApplyApprovalStatusEnum.WAIT.getCode())
        );

        if (CollectionUtil.isNotEmpty(bizCompetitionTeamApplies)) {
            List<BizCompetitionTeamApply> newApplyList = BeanUtil.copyToList(bizCompetitionTeamApplies, BizCompetitionTeamApply.class);
            List<Long> delIdList = bizCompetitionTeamApplies.stream().map(BizCompetitionTeamApply::getId).collect(Collectors.toList());
            bizCompetitionTeamApplyMapper.deleteBatchIds(delIdList);

            for (BizCompetitionTeamApply bizCompetitionTeamApply : newApplyList) {
                bizCompetitionTeamApply.setStatus(CompetitionApplyApprovalStatusEnum.WAIT.getCode());
                bizCompetitionTeamApply.setUserId(bo.getUserId());
                bizCompetitionTeamApply.setId(null);
                bizCompetitionTeamApplyMapper.insert(bizCompetitionTeamApply);
            }
        }

        return true;
    }

    @Override
    public CompetitionTeamDetailVo getDetailInfo(Long modelId,Long competitionId, Long teamId) {
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("队伍不存在");
        }
        BizCompetitionModelVo modelVo = bizCompetitionModelMapper.selectVoById(modelId);
        if (modelVo == null) {
            throw new RuntimeException("参赛作品不存在");
        }
        CompetitionTeamDetailVo detailVo = new CompetitionTeamDetailVo();
        BeanUtil.copyProperties(bizCompetitionTeamVo,detailVo);

        BizCompetitionApply competitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizId, teamId)
            .eq(BizCompetitionApply::getCompetitionId, competitionId).last("limit 1"));

        String teamMember = competitionApply.getTeamMember();
        if (StringUtils.isEmpty(teamMember)) {
            return detailVo;
        }
        List<Long> teamMemberIdList = Arrays.stream(teamMember.split(",")).map(Long::parseLong).collect(Collectors.toList());
        detailVo.setTeamMembers(userRepository.selectUserListByIds(teamMemberIdList));
        detailVo.setModel(modelVo);
        return detailVo;
    }

    @Override
    public CompetitionTeamDetailVo getApiDetailInfo(Long competitionId, Long teamId) {
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("队伍不存在");
        }

        CompetitionTeamDetailVo detailVo = new CompetitionTeamDetailVo();
        BeanUtil.copyProperties(bizCompetitionTeamVo,detailVo);

        BizCompetitionApply competitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizId, teamId)
            .eq(BizCompetitionApply::getCompetitionId, competitionId).last("limit 1"));

        String teamMember = competitionApply.getTeamMember();
        if (StringUtils.isEmpty(teamMember)) {
            return detailVo;
        }
        List<Long> teamMemberIdList = Arrays.stream(teamMember.split(",")).map(Long::parseLong).collect(Collectors.toList());
        detailVo.setTeamMembers(userRepository.selectUserListByIds(teamMemberIdList));
        return detailVo;
    }

    @Override
    public List<BizCompetitionTeamVo> myLeaderTeamList() {
        List<BizCompetitionTeamVo> bizCompetitionTeamVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeam>()
            .eq(BizCompetitionTeam::getLeaderUserId, LoginHelper.getUserId())
            .orderByDesc(BizCompetitionTeam::getCreateTime));
        return bizCompetitionTeamVos;
    }

    @Override
    public List<BizCompetitionTeam> queryLeadMeList(Long userId) {
        return  baseMapper.selectList(new LambdaQueryWrapper<BizCompetitionTeam>()
            .eq(BizCompetitionTeam::getLeaderUserId, userId));
    }

    @Override
    public Boolean updateById(BizCompetitionTeam bizCompetitionTeam) {
        return baseMapper.updateById(bizCompetitionTeam)>0;
    }

    /**
     * 退出队伍
     * @param quitBo
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean quit(ApiTeamReqBo.QuitBo quitBo) {
        Long teamId = quitBo.getTeamId();
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        if (bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("身为队长不能退出队伍");
        }

        // 校验是否团队成员
        List<BizCompetitionTeamUserVo> teamUserVos = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, teamId)
            .eq(BizCompetitionTeamUser::getUserId, LoginHelper.getUserId()));
        if(CollectionUtil.isEmpty(teamUserVos)) {
            throw new ValidateParamException("您不是该队伍的成员");
        }

        boolean checkFlag = this.validateRelateCompetition(quitBo.getTeamId(), CompetitionBizTypeEnum.TEAM.getCode(), true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛,不允许退出队伍操作");
        }

        Long teamUserId = teamUserVos.get(0).getId();
        bizCompetitionTeamUserMapper.deleteById(teamUserId);

        // 队伍人数进行减1操作
        BizCompetitionTeam bizCompetitionTeam = new BizCompetitionTeam();
        bizCompetitionTeam.setId(teamId);
        bizCompetitionTeam.setTeamNum(bizCompetitionTeamVo.getTeamNum() - 1);
        baseMapper.updateById(bizCompetitionTeam);

        String messageContent = "%s已退出%s队伍";
        messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
        eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "成员退出通知", messageContent, bizCompetitionTeamVo.getLeaderUserId(), LoginHelper.getUsername()));
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean inviteUser(ApiTeamReqBo.InviteUserBo bo) {
        Long teamId = bo.getTeamId();
        String userIds = bo.getUserIds();
        BizCompetitionTeamVo bizCompetitionTeamVo = baseMapper.selectVoById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        boolean checkFlag = this.validateRelateCompetition(teamId, CompetitionBizTypeEnum.TEAM.getCode(), true);
        if (!checkFlag) {
            throw new ValidateParamException("团队存在关联比赛,不允许邀请用户操作");
        }
        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("您不是该队伍的队长");
        }
        Set<Long> longSet = Arrays.stream(userIds.split(","))
            .filter(Objects::nonNull)                // 过滤 null
            .filter(s -> s.matches("\\d+"))          // 只保留纯数字
            .map(Long::valueOf)
            .collect(Collectors.toSet());
        if (longSet.equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("不能邀请自己");
        }
        Map<Long, String> userNameMap = new HashMap<>();
        for (Long aLong : longSet) {
            SysUser sysUser = userRepository.selectById(aLong);
            if (sysUser == null) {
                throw new ValidateParamException("用户不存在");
            }
            userNameMap.put(aLong, sysUser.getNickName());
        }
        BizCompetitionTeamUserVo teamUserVo = bizCompetitionTeamUserMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, teamId)
            .in(BizCompetitionTeamUser::getUserId, longSet)
            .last("limit 1")
        );
        if (teamUserVo != null) {
            throw new ValidateParamException("存在用户已加入该队伍，无需再次邀请加入");
        }

        BizCompetitionTeamApplyVo teamApplyVo = bizCompetitionTeamApplyMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionTeamApply>()
                            .eq(BizCompetitionTeamApply::getTeamId, teamId)
                            .in(BizCompetitionTeamApply::getStatus, Arrays.asList(TeamApplyStatusEnum.WAIT.getCode(), TeamApplyStatusEnum.PASS.getCode()))
                            .in(BizCompetitionTeamApply::getUserId, longSet)
                            .last("limit 1")
        );
        if (teamApplyVo != null) {
            throw new ValidateParamException("存在用户已申请加入该队伍，无需再次邀请加入");
        }

      /*  for (Long aLong : longSet) {
            BizCompetitionTeamUser teamUser = new BizCompetitionTeamUser();
            teamUser.setTeamId(teamId);
            teamUser.setTeamName(bizCompetitionTeamVo.getTeamName());
            teamUser.setUserId(aLong);
            teamUser.setUserName(userNameMap.get(aLong));
            teamUser.setCreateBy(LoginHelper.getUsername());
            teamUser.setCreateTime(new Date());
            teamUser.setDelFlag(DelFlagEnum.NORMAL.getCode());
            teamUser.setLeader(CommonYesOrNoEnum.NO.getCode());
            bizCompetitionTeamUserMapper.insert(teamUser);
        }*/

        List<BizCompetitionTeamApply> applyList = new ArrayList<>();
        for (Long aLong : longSet) {
            BizCompetitionTeamApply teamApply = new BizCompetitionTeamApply();
            teamApply.setTeamId(teamId);
            teamApply.setTeamName(bizCompetitionTeamVo.getTeamName());
            teamApply.setUserId(aLong);
            teamApply.setApprovalUserId(aLong);
            teamApply.setUserName(userNameMap.get(aLong));
            teamApply.setCreateBy(LoginHelper.getUsername());
            teamApply.setCreateTime(new Date());
            teamApply.setDelFlag(DelFlagEnum.NORMAL.getCode());
            teamApply.setStatus(TeamApplyStatusEnum.WAIT.getCode());
            applyList.add(teamApply);
        }

        if (CollectionUtil.isNotEmpty(applyList)) {
            bizCompetitionTeamApplyMapper.insertBatch(applyList);
        }

     /*   BizCompetitionTeam bizCompetitionTeam = new BizCompetitionTeam();
        bizCompetitionTeam.setId(teamId);
        bizCompetitionTeam.setTeamNum(bizCompetitionTeamVo.getTeamNum() + longSet.size());
        boolean result = baseMapper.updateById(bizCompetitionTeam)>0;
*/
        for (Long aLong : longSet) {
            String messageContent = "%s邀请你加入%s队伍";
            messageContent = String.format(messageContent, LoginHelper.getNickName(), bizCompetitionTeamVo.getTeamName());
            eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.PERSONAL_TEAM_INFO.getCode(), "队伍邀请通知", messageContent, aLong, LoginHelper.getUsername()));
        }

        return true;
    }
}
