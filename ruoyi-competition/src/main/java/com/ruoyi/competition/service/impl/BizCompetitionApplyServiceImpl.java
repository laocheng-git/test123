package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.domain.vo.SysUserAvatarVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionApplyBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoApplyApprovalBo;
import com.ruoyi.competition.domain.vo.BizCompetitionApplyVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.TeamInfoVO;
import com.ruoyi.competition.enums.CompetitionApplyApprovalStatusEnum;
import com.ruoyi.competition.enums.CompetitionBizTypeEnum;
import com.ruoyi.competition.enums.CompetitionModelTypeEnum;
import com.ruoyi.competition.enums.CompetitionRemindModuleEnum;
import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.mapper.BizCompetitionApplyMapper;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizCompetitionApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * 参赛报名Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionApplyServiceImpl implements IBizCompetitionApplyService {

    private final BizCompetitionApplyMapper baseMapper;
    private final CompetitionInfoRepository competitionInfoRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 查询参赛报名
     */
    @Override
    public BizCompetitionApplyVo queryById(Long id){
        BizCompetitionApplyVo bizCompetitionApplyVo = baseMapper.selectVoById(id);
        if (bizCompetitionApplyVo == null) {
            return null;
        }
        Long bizType = bizCompetitionApplyVo.getBizType();
        String applyMemberJson = bizCompetitionApplyVo.getApplyMemberJson();
        if (StringUtils.isNotBlank(applyMemberJson)) {
            if (CompetitionBizTypeEnum.PERSONAL.getCode().equals(bizType)) {
                BizSysUserVo sysUser = JsonUtils.parseObject(applyMemberJson, BizSysUserVo.class);
                bizCompetitionApplyVo.setApplyUser(sysUser);
            } else {
                TeamInfoVO teamInfoVO = JsonUtils.parseObject(applyMemberJson, TeamInfoVO.class);
                bizCompetitionApplyVo.setApplyTeamVo(teamInfoVO.getBizCompetitionTeamVo());
                bizCompetitionApplyVo.setTeamMemberList(teamInfoVO.getTeamMemberList());
            }
        }
        bizCompetitionApplyVo.setCompetitionJson(null);
        bizCompetitionApplyVo.setApplyMemberJson( null);
        return bizCompetitionApplyVo;
    }

    /**
     * 查询参赛报名列表
     */
    @Override
    public TableDataInfo<BizCompetitionApplyVo> queryPageList(BizCompetitionApplyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionApply> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionApplyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if (result!= null && result.getTotal()>0) {
            result.getRecords().forEach(vo -> {
                String jsonStr = vo.getCompetitionJson();
                if (StringUtils.isNotBlank(jsonStr)) {
                    BizCompetitionInfoVo bizCompetitionInfoVo = JsonUtils.parseObject(jsonStr, BizCompetitionInfoVo.class);
                    vo.setCompetitionTypeName(bizCompetitionInfoVo.getTypeName());
                    vo.setDevLanguage(bizCompetitionInfoVo.getDevLanguage());
                    vo.setNeedName(bizCompetitionInfoVo.getNeedName());
                    vo.setModelTypeName(bizCompetitionInfoVo.getModelTypeName());
                    vo.setTypeName(bizCompetitionInfoVo.getTypeName());
                    vo.setPublishScopeName(bizCompetitionInfoVo.getPublishScopeName());
                    vo.setCompetitionJson(null);
                }
                vo.setApplyMemberJson( null);
            });
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询参赛报名列表
     */
    @Override
    public List<BizCompetitionApplyVo> queryList(BizCompetitionApplyBo bo) {
        LambdaQueryWrapper<BizCompetitionApply> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionApply> buildQueryWrapper(BizCompetitionApplyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getBizId() != null, BizCompetitionApply::getBizId, bo.getBizId());
        lqw.eq(bo.getBizType() != null, BizCompetitionApply::getBizType, bo.getBizType());
        lqw.eq(bo.getApplyTime() != null, BizCompetitionApply::getApplyTime, bo.getApplyTime());
        lqw.eq(bo.getApprovalUserId() != null, BizCompetitionApply::getApprovalUserId, bo.getApprovalUserId());
        lqw.eq(bo.getApprovalStatus() != null, BizCompetitionApply::getApprovalStatus, bo.getApprovalStatus());
        lqw.eq(StringUtils.isNotBlank(bo.getApprovalOpinion()), BizCompetitionApply::getApprovalOpinion, bo.getApprovalOpinion());
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionApply::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getLeaderId() != null, BizCompetitionApply::getLeaderId, bo.getLeaderId());
        lqw.eq(bo.getCompetitionCreateId() != null, BizCompetitionApply::getCompetitionCreateId, bo.getCompetitionCreateId());
        lqw.eq(StringUtils.isNotBlank(bo.getTeamMember()), BizCompetitionApply::getTeamMember, bo.getTeamMember());
        lqw.like(StringUtils.isNotBlank(bo.getBizName()), BizCompetitionApply::getBizName, bo.getBizName());
        lqw.like(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionApply::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getCompetitionTypeId() != null, BizCompetitionApply::getCompetitionTypeId, bo.getCompetitionTypeId());

        lqw.orderByDesc(BizCompetitionApply::getCreateTime);
        return lqw;
    }

    /**
     * 新增参赛报名
     */
    @Override
    public Boolean insertByBo(BizCompetitionApplyBo bo) {
        BizCompetitionApply add = BeanUtil.toBean(bo, BizCompetitionApply.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改参赛报名
     */
    @Override
    public Boolean updateByBo(BizCompetitionApplyBo bo) {
        BizCompetitionApply update = BeanUtil.toBean(bo, BizCompetitionApply.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionApply entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除参赛报名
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
    public Boolean approvalPass(BizCompetitionInfoApplyApprovalBo bo) {
        String ids = bo.getIds();
        String[] idArr = ids.split(",");
        List<BizCompetitionApplyVo> list = new ArrayList<>();
        for (String id : idArr) {
            BizCompetitionApplyVo bizCompetitionApply = baseMapper.selectVoById(Long.valueOf(id));
            if (bizCompetitionApply == null) {
                throw new ValidateParamException(id+"赛事报名信息不存在");
            }
            list.add(bizCompetitionApply);
        }

        List<BizCompetitionApply> updateList = new ArrayList<>();
        for (String id : idArr) {
            BizCompetitionApply update = new BizCompetitionApply();
            update.setId(Long.valueOf(id));
            update.setApprovalStatus(CompetitionApplyApprovalStatusEnum.PASS.getCode());
            update.setApprovalTime(new Date());
            update.setApprovalUserId(LoginHelper.getUserId());
            update.setApprovalUserName(LoginHelper.getUsername());
            update.setApprovalOpinion(bo.getOpinion());
            update.setApplyTime(new Date());
            update.setUpdateBy(LoginHelper.getUsername());
            update.setUpdateTime(new Date());
            updateList.add(update);
        }
        boolean result = baseMapper.updateBatchById(updateList);

        // 报名通过后修改赛事报名人数
        this.increApplyNum(list);

        if (result && CollectionUtil.isNotEmpty(list)) {
            for (BizCompetitionApplyVo applyVo : list) {
                String content = "%s赛事报名审核通过";
                content = String.format(content, applyVo.getCompetitionName());
                eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.COMPETITION_INFO.getCode(), "报名结果通知",content, applyVo.getApplyUserId(), LoginHelper.getUsername()));
            }
        }
        return result;
    }

    private void increApplyNum(List<BizCompetitionApplyVo> list) {
       ForkJoinPool.commonPool().execute(()->{
        Map<Long, List<BizCompetitionApplyVo>> map = list.stream().collect(Collectors.groupingBy(BizCompetitionApplyVo::getCompetitionId));
        for (Map.Entry<Long, List<BizCompetitionApplyVo>> entry : map.entrySet()) {
            Long key = entry.getKey();
            BizCompetitionInfo competitionInfo = competitionInfoRepository.selectById(key);
            Long modelTypeId = competitionInfo.getModelTypeId();
            String applyPassMemberAvatar = competitionInfo.getApplyPassMemberAvatar();
            List<SysUserAvatarVo> sysUserAvatarVos = new ArrayList<>();
            if (StringUtils.isNotBlank(applyPassMemberAvatar)) {
                sysUserAvatarVos = JsonUtils.parseArray(applyPassMemberAvatar, SysUserAvatarVo.class);
            }
            Long incTeamNum = 0L;
            Long incMemberNum = 0L;
            BizCompetitionInfo comUpdate = new BizCompetitionInfo();
            comUpdate.setId(competitionInfo.getId());
            List<BizCompetitionApplyVo> applyList = entry.getValue();
            for (BizCompetitionApplyVo bizCompetitionApply : applyList) {
                String applyMemberJson = bizCompetitionApply.getApplyMemberJson();
                // 个人
                if (CompetitionModelTypeEnum.PERSONAL.getCode().equals(modelTypeId)) {
                    incMemberNum += 1L;
                    if (sysUserAvatarVos.size()<5) {
                        int remainNum = 5-sysUserAvatarVos.size();
                        if (remainNum>=1) {
                            BizSysUserVo sysUserVo = JsonUtils.parseObject(applyMemberJson, BizSysUserVo.class);
                            SysUserAvatarVo sysUserAvatarVo = BeanUtil.copyProperties(sysUserVo, SysUserAvatarVo.class);
                            sysUserAvatarVos.add(sysUserAvatarVo);
                        }
                    }
                } // 队伍
                else if(CompetitionModelTypeEnum.TEAM.getCode().equals(modelTypeId)) {
                    incTeamNum += 1L;
                    TeamInfoVO teamInfoVO = JsonUtils.parseObject(applyMemberJson, TeamInfoVO.class);
                    List<BizSysUserVo> sysUserVos = teamInfoVO.getTeamMemberList();
                    incMemberNum += sysUserVos.size();
                    List<SysUserAvatarVo> sysUserAvatarList = BeanUtil.copyToList(sysUserVos, SysUserAvatarVo.class);
                    if (sysUserAvatarVos.size()<5) {
                        int remainNum = 5-sysUserAvatarVos.size();
                        if (sysUserAvatarList.size()>=remainNum) {
                            List<SysUserAvatarVo> avatarVoList = sysUserAvatarList.subList(0, remainNum);
                            sysUserAvatarVos.addAll(avatarVoList);
                        } else {
                            sysUserAvatarVos.addAll(sysUserAvatarList);
                        }

                    }
                }
            }
            comUpdate.setApplyPassMemberAvatar(JsonUtils.toJsonString(sysUserAvatarVos));
            comUpdate.setApplyPassTeamNum(competitionInfo.getApplyPassTeamNum() == null ? incTeamNum : competitionInfo.getApplyPassTeamNum() + incTeamNum);
            comUpdate.setApplyPassMemberNum(competitionInfo.getApplyPassMemberNum() == null ? incMemberNum : competitionInfo.getApplyPassMemberNum() + incMemberNum);
            competitionInfoRepository.updateById(comUpdate);
        }

       });

    }

    @Override
    public Boolean approvalReject(BizCompetitionInfoApplyApprovalBo bo) {
        String ids = bo.getIds();
        String[] idArr = ids.split(",");
        List<BizCompetitionApplyVo> list = new ArrayList<>();
        for (String id : idArr) {
            BizCompetitionApplyVo bizCompetitionApply = baseMapper.selectVoById(Long.valueOf(id));
            if (bizCompetitionApply == null) {
                throw new ValidateParamException(id+"赛事报名信息不存在");
            }
            list.add(bizCompetitionApply);
        }

        List<BizCompetitionApply> updateList = new ArrayList<>();
        for (String id : idArr) {
            BizCompetitionApply update = new BizCompetitionApply();
            update.setId(Long.valueOf(id));
            update.setApprovalStatus(CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode());
            update.setApprovalUserId(LoginHelper.getUserId());
            update.setApprovalUserName(LoginHelper.getUsername());
            update.setApprovalOpinion(bo.getOpinion());
            update.setApprovalTime(new Date());
            update.setUpdateBy(LoginHelper.getUsername());
            update.setUpdateTime(new Date());
            updateList.add(update);
        }
        boolean result = baseMapper.updateBatchById(updateList);
        if (result && CollectionUtil.isNotEmpty(list)) {
            for (BizCompetitionApplyVo applyVo : list) {
                String content = "%s赛事报名审核未通过";
                content = String.format(content, applyVo.getCompetitionName());
                eventPublisher.publishEvent(new LogEvent(this,CompetitionRemindModuleEnum.COMPETITION_INFO.getCode(),
                    "报名结果通知",content, applyVo.getApplyUserId(), LoginHelper.getUsername()));
            }
        }

        return result;
    }

    @Override
    public List<BizCompetitionApply> selectListByCompetitionIdAndUserId(Long competitionId, Long userId) {
        return baseMapper.selectList(new LambdaQueryWrapper<>(BizCompetitionApply.class)
            .eq(BizCompetitionApply::getCompetitionId, competitionId)
            .eq(BizCompetitionApply::getBizId, userId)
        );
    }

    @Override
    public List<BizCompetitionApply> selectListVoByCompetitionIdAndTeamId(Long competitionId, Long teamId) {
        return  baseMapper.selectList(new LambdaQueryWrapper<>(BizCompetitionApply.class)
            .eq(BizCompetitionApply::getCompetitionId, competitionId)
            .eq(BizCompetitionApply::getBizId, teamId)
        );
    }

    @Override
    public BizCompetitionApply selectLastByCompetitionIdAndBizId(Long competitionId, Long bizType, Long bizId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<>(BizCompetitionApply.class)
            .eq(BizCompetitionApply::getCompetitionId, competitionId)
            .eq(BizCompetitionApply::getBizType, bizType)
            .eq(BizCompetitionApply::getBizId, bizId)
            .orderByDesc(BizCompetitionApply::getId)
            .last("limit 1")
        );
    }
}
