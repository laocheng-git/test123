package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.PersonalHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.TeamHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.BizCompetitionApplyMapper;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
import com.ruoyi.competition.mapper.BizCompetitionTeamMapper;
import com.ruoyi.competition.service.IBizCompetitionModelService;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 模型Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionModelServiceImpl implements IBizCompetitionModelService {

    private final BizCompetitionModelMapper baseMapper;
    private final SysUserMapper sysUserMapper;
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final BizCompetitionTeamMapper bizCompetitionTeamMapper;

    /**
     * 查询模型
     */
    @Override
    public BizCompetitionModelVo queryById(Long id){
        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        if (bizCompetitionModelVo == null) {
            throw new RuntimeException("模型不存在");
        }
        Long bizType = bizCompetitionModelVo.getBizType();
        String memberJson = bizCompetitionModelVo.getMemberJson();
        if (StringUtils.isNotBlank(memberJson)) {
            if (CompetitionBizTypeEnum.PERSONAL.getCode().equals(bizType)) {
                BizSysUserVo sysUser = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                bizCompetitionModelVo.setSubmitPersonData(sysUser);
            } else {
                TeamInfoVO teamInfoVO = JsonUtils.parseObject(memberJson, TeamInfoVO.class);
                bizCompetitionModelVo.setSubmitTeamData(teamInfoVO.getBizCompetitionTeamVo());
                bizCompetitionModelVo.setTeamMemberList(teamInfoVO.getTeamMemberList());
            }
        }
        bizCompetitionModelVo.setCompetitionJson(null);
        bizCompetitionModelVo.setMemberJson( null);
        return bizCompetitionModelVo;
    }

    /**
     * 查询模型列表
     */
    @Override
    public TableDataInfo<BizCompetitionModelVo> queryPageList(BizCompetitionModelBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionModelVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if (result != null && result.getTotal()>0) {
            for (BizCompetitionModelVo record : result.getRecords()) {
                String competitionJson = record.getCompetitionJson();
                if (StringUtils.isNotBlank(competitionJson)) {
                    BizCompetitionInfoVo competitionInfoVo = JsonUtils.parseObject(competitionJson, BizCompetitionInfoVo.class);
                    record.setModelTypeName(competitionInfoVo.getModelTypeName());
                    record.setTypeName(competitionInfoVo.getTypeName());
                }
            }
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型列表
     */
    @Override
    public List<BizCompetitionModelVo> queryList(BizCompetitionModelBo bo) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionModel> buildQueryWrapper(BizCompetitionModelBo bo) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionModel::getCompetitionId, bo.getCompetitionId());
        lqw.eq(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionModel::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getCompetitionTypeId()!=null, BizCompetitionModel::getCompetitionTypeId, bo.getCompetitionTypeId());
        lqw.eq(bo.getBizId() != null, BizCompetitionModel::getBizId, bo.getBizId());
        lqw.eq(bo.getBizType() != null, BizCompetitionModel::getBizType, bo.getBizType());
        lqw.like(StringUtils.isNotBlank(bo.getBizName()), BizCompetitionModel::getBizName, bo.getBizName());
        lqw.eq(bo.getSubmitTime() != null, BizCompetitionModel::getSubmitTime, bo.getSubmitTime());
        lqw.eq(bo.getScore() != null, BizCompetitionModel::getScore, bo.getScore());
        return lqw;
    }

    /**
     * 新增模型
     */
    @Override
    public Boolean insertByBo(BizCompetitionModelBo bo) {
        BizCompetitionModel add = BeanUtil.toBean(bo, BizCompetitionModel.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型
     */
    @Override
    public Boolean updateByBo(BizCompetitionModelBo bo) {
        BizCompetitionModel update = BeanUtil.toBean(bo, BizCompetitionModel.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionModel entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Boolean submitTeamModel(ApiUserReqBo.SubmitTeamModelBo bo) {

        // todo: 提交到第三方

        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非赛事提交时间段");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamMapper.selectVoById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("队伍不存在");
        }

        List<BizCompetitionApply> bizCompetitionApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<>(BizCompetitionApply.class)
            .eq(BizCompetitionApply::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionApply::getBizId, bo.getTeamId())
        );
        if (bizCompetitionApplies.isEmpty()) {
            throw new RuntimeException("未报名");
        }
        BizCompetitionApply bizCompetitionApply = bizCompetitionApplies.get(0);
        if (!CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
            throw new RuntimeException("报名未通过审核");
        }

        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new RuntimeException("只有队长可以提交");
        }


        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setId(bo.getTeamId());
        model.setRunFileUrl(bo.getRunFileUrl());
        model.setSourceFileUrl(bo.getSourceFileUrl());
        model.setBizType(1L);
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());

        return baseMapper.insert(model)>0;
    }

    @Override
    public Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非赛事提交时间段");
        }

        List<BizCompetitionApply> bizCompetitionApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<>(BizCompetitionApply.class)
            .eq(BizCompetitionApply::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionApply::getBizId, LoginHelper.getUserId())
        );
        if (bizCompetitionApplies.isEmpty()) {
            throw new RuntimeException("未报名");
        }
        BizCompetitionApply bizCompetitionApply = bizCompetitionApplies.get(0);
        if (!CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
            throw new RuntimeException("报名未通过审核");
        }


        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setBizId(LoginHelper.getUserId());
        model.setRunFileUrl(bo.getRunFileUrl());
        model.setSourceFileUrl(bo.getSourceFileUrl());
        model.setBizType(0L);
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());

        return baseMapper.insert(model)>0;
    }

    @Override
    public List<BizCompetitionModelVo> queryScoreList(ApiUserReqBo.ScoreBo bo) {
        return null;
    }

    @Override
    public BizCompetitionTeamModelVo teamDetail(Long id) {

        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        Long teamId = bizCompetitionModelVo.getBizId();
        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamMapper.selectVoById(teamId);

        BizCompetitionApply bizCompetitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getCompetitionId, bizCompetitionModelVo.getCompetitionId())
            .eq(BizCompetitionApply::getBizId, teamId)
            .last("limit 1"));

        String teamMember = bizCompetitionApply.getTeamMember();
        List<Long> teamMemberIdList = Arrays.stream(teamMember.split(",")).map(Long::parseLong).collect(Collectors.toList());
        List<SysUser> sysUsers = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>().in(SysUser::getUserId, teamMemberIdList));
        BizCompetitionTeamModelVo detail = new BizCompetitionTeamModelVo();
        detail.setTeamId(teamId);
        detail.setTeamName(bizCompetitionTeamVo.getTeamName());
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
//        detail.setTeamVo(bizCompetitionTeamVo);
        detail.setTeamUserVos(sysUsers);
        return detail;
    }

    @Override
    public BizCompetitionPersonalModelVo personalDetail(Long id) {
        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        Long userId = bizCompetitionModelVo.getBizId();
        BizCompetitionPersonalModelVo detail = new BizCompetitionPersonalModelVo();
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        detail.setSysUserVo(sysUser);
        return detail;
    }

    @Override
    public List<CompetitionTeamHighScoreModelVo> getTeamHighScoreList(TeamHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        String teamName = bo.getTeamName();
        Long status = bizCompetitionInfoVo.getStatus();
        //todo:校验过了公布结束时间
        List<BizCompetitionModelVo> bizCompetitionModelList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
                                                                        .eq(BizCompetitionModel::getCompetitionId, bo.getCompetitionId())
                                                                        .like(StringUtils.isNotBlank(teamName),BizCompetitionModel::getBizName, teamName)
                                                                        .eq(BizCompetitionModel::getBizType, bizCompetitionInfoVo.getModelTypeId()));

        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            // 空集合
            return Collections.emptyList();
        }
        // 获取每个人的最高分， 并给最后结果从高到底排序
        if (CompetitionModelTypeEnum.PERSONAL.getCode().equals(bizCompetitionInfoVo.getModelTypeId())) {
            Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按teamId分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            return teamHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionTeamHighScoreModelVo vo = new CompetitionTeamHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    // 可以在这里添加团队信息等其他字段
                    return vo;
                })
                .sorted(Comparator.comparing(CompetitionTeamHighScoreModelVo::getScore).reversed()) // 按分数降序排序
                .collect(Collectors.toList());
        } else if (CompetitionModelTypeEnum.TEAM.getCode().equals(bizCompetitionInfoVo.getModelTypeId())) {
            Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按teamId分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore().compareTo(model2.getScore())>0 ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            return teamHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionTeamHighScoreModelVo vo = new CompetitionTeamHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    vo.setTeamId(model.getBizId());
                    vo.setTeamName(model.getBizName());
                    // 可以在这里添加团队信息等其他字段
                    return vo;
                })
                .sorted((team1, team2) -> Double.compare(team2.getScore(), team1.getScore()))
                .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    @Override
    public List<CompetitionPersonalHighScoreModelVo> getPersonalHighScoreList(PersonalHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        String userName = bo.getUserName();
        String workPlace = bo.getWorkPlace();
        String deptName = bo.getDeptName();
        Long status = bizCompetitionInfoVo.getStatus();
        //todo:校验过了公布结束时间

        List<SysUser> sysUsers = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
            .like(StringUtils.isNotBlank(userName),SysUser::getUserName, userName)
            .eq(StringUtils.isNotBlank(workPlace),SysUser::getWorkPlace, workPlace)
            .eq(StringUtils.isNotBlank(deptName),SysUser::getDeptName, deptName));
        List<Long> userIdList = sysUsers.stream().map(SysUser::getUserId).collect(Collectors.toList());
        List<BizCompetitionModelVo> bizCompetitionModelList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
            .eq(BizCompetitionModel::getCompetitionId, bo.getCompetitionId())
            .in(BizCompetitionModel::getBizId, userIdList)
            .eq(BizCompetitionModel::getBizType, bizCompetitionInfoVo.getModelTypeId()));

        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            // 空集合
            return Collections.emptyList();
        }
        // 获取每个人的最高分， 并给最后结果从高到底排序
        if (CompetitionModelTypeEnum.PERSONAL.getCode().equals(bizCompetitionInfoVo.getModelTypeId())) {
            Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按teamId分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            return teamHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionPersonalHighScoreModelVo vo = new CompetitionPersonalHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    // 可以在这里添加团队信息等其他字段
                    return vo;
                })
                .sorted(Comparator.comparing(CompetitionPersonalHighScoreModelVo::getScore).reversed()) // 按分数降序排序
                .collect(Collectors.toList());
        } else if (CompetitionModelTypeEnum.TEAM.getCode().equals(bizCompetitionInfoVo.getModelTypeId())) {
            Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
                .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
                .collect(Collectors.toMap(
                    BizCompetitionModelVo::getBizId, // 按teamId分组
                    Function.identity(), // 保存实体
                    (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
                ));
            // 转换为CompetitionHighScoreModelVo并按分数降序排序
            return teamHighestScoreMap.values().stream()
                .map(model -> {
                    CompetitionPersonalHighScoreModelVo vo = new CompetitionPersonalHighScoreModelVo();
                    BeanUtils.copyProperties(model, vo);
                    // 可以在这里添加团队信息等其他字段
                    SysUser sysUser = sysUserMapper.selectUserById(vo.getUserId());
                    if (sysUser != null) {
                        vo.setSex(sysUser.getSex());
                        vo.setWorkPlace(sysUser.getWorkPlace());
                        vo.setDeptName(sysUser.getDeptName());
                    }

                    return vo;
                })
                .sorted(Comparator.comparing(CompetitionPersonalHighScoreModelVo::getScore).reversed()) // 按分数降序排序
                .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
