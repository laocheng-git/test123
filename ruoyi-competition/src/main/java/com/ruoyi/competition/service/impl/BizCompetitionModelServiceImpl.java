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
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
import com.ruoyi.competition.service.*;
import com.ruoyi.system.repository.SysUserRepository;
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
    private final IProxyCompetitionApi proxyCompetitionApi;
    private final SysUserRepository userRepository;
    private final IBizCompetitionTeamService bizCompetitionTeamService;
    private final IBizCompetitionApplyService bizCompetitionApplyService;
    private final IBizCompetitionTeamUserService bizCompetitionTeamUserService;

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
                    record.setCompetitionJson(null);
                    record.setMemberJson(null);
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
        lqw.eq(bo.getCompetitionApplyUserId() != null, BizCompetitionModel::getCompetitionApplyUserId, bo.getCompetitionApplyUserId());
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

        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非赛事提交时间段");
        }

        if (bizCompetitionInfoVo.getSubmitStartTime().getTime()>=System.currentTimeMillis() || bizCompetitionInfoVo.getSubmitEndTime().getTime()<=System.currentTimeMillis()) {
            throw new RuntimeException("非赛事提交时间段");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("队伍不存在");
        }

        List<BizCompetitionApply> bizCompetitionApplies = bizCompetitionApplyService.selectListVoByCompetitionIdAndTeamId(bizCompetitionInfoVo.getId(), bo.getTeamId());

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

        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();

        // todo:根据文件下载地址


        /*Long runFileUrlId = bo.getRunFileUrlId();
        SysOssVo runFileOss = sysOssService.getById(runFileUrlId);
        if (runFileOss == null) {
            throw new RuntimeException("模型运行文件信息不存在");
        }

        Long sourceFileUrlId = bo.getSourceFileUrlId();
        SysOssVo sourceFileOss = sysOssService.getById(sourceFileUrlId);
        if (sourceFileOss == null) {
            throw new RuntimeException("模型源代码文件信息不存在");
        }*/

        TeamInfoVO teamInfoVO = new TeamInfoVO();
        teamInfoVO.setBizCompetitionTeamVo(bizCompetitionTeamVo);
        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserService.selectVoListByTeamId(bo.getTeamId());
        if (bizCompetitionTeamUserVoList.isEmpty()) {
            throw new RuntimeException("队伍成员不存在");
        }
        List<Long> userIdList = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
        List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
        List<BizSysUserVo> sysUserVos = BeanUtil.copyToList(sysUsers, BizSysUserVo.class);
        teamInfoVO.setTeamMemberList(sysUserVos);
        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());

        model.setBizId(bo.getTeamId());

        model.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
//        model.setRunFileId(runFileUrlId);
//        model.setRunFileName(runFileOss.getOriginalName());
//        model.setRunFileUrl(runFileOss.getUrl());
//        model.setSourceFileId(sourceFileUrlId);
//        model.setSourceFileName(sourceFileOss.getOriginalName());
//        model.setSourceFileUrl(sourceFileOss.getUrl());
        model.setModelFileUrl(modelFileUrl);
        model.setModelFileUserName(userName);
        model.setModelFilePassword(password);
        model.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        model.setBizName(bizCompetitionTeamVo.getTeamName());

        model.setBizType(CompetitionBizTypeEnum.TEAM.getCode());
        // todo: 随机打分
        double randomValue = 80 + (Math.random() * 20);
        model.setScore(randomValue);
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());
        model.setCompetitionApplyUserId(bizCompetitionInfoVo.getApplyUserId());
        model.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        model.setMemberJson(JsonUtils.toJsonString(teamInfoVO));
        return baseMapper.insert(model)>0;
    }

    @Override
    public Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非赛事提交时间段");
        }

        if (bizCompetitionInfoVo.getSubmitStartTime().getTime()>=System.currentTimeMillis()
                        || bizCompetitionInfoVo.getSubmitEndTime().getTime()<=System.currentTimeMillis()) {
            throw new RuntimeException("非赛事提交时间段");
        }

        List<BizCompetitionApply> bizCompetitionApplies = bizCompetitionApplyService.selectListByCompetitionIdAndUserId(bo.getCompetitionId(), LoginHelper.getUserId());

        if (bizCompetitionApplies.isEmpty()) {
            throw new RuntimeException("未报名");
        }
        BizCompetitionApply bizCompetitionApply = bizCompetitionApplies.get(0);
        if (!CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
            throw new RuntimeException("报名未通过审核");
        }

        Long userId = LoginHelper.getUserId();
        SysUser sysUser = userRepository.selectById(userId);
        if (sysUser == null) {
            throw new RuntimeException("用户不存在");
        }

        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();

        // todo:根据文件下载地址

      /*  Long runFileUrlId = bo.getRunFileUrlId();
        SysOssVo runFileOss = sysOssService.getById(runFileUrlId);
        if (runFileOss == null) {
            throw new RuntimeException("模型运行文件信息不存在");
        }

        Long sourceFileUrlId = bo.getSourceFileUrlId();
        SysOssVo sourceFileOss = sysOssService.getById(sourceFileUrlId);
        if (sourceFileOss == null) {
            throw new RuntimeException("模型源代码文件信息不存在");
        }*/

        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);

        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setBizId(LoginHelper.getUserId());

        model.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
      /*  model.setRunFileId(runFileUrlId);
        model.setRunFileName(runFileOss.getOriginalName());
        model.setRunFileUrl(runFileOss.getUrl());
        model.setSourceFileId(sourceFileUrlId);
        model.setSourceFileName(sourceFileOss.getOriginalName());
        model.setSourceFileUrl(sourceFileOss.getUrl());*/
        model.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        model.setBizName(LoginHelper.getUsername());

        model.setModelFileUrl(modelFileUrl);
        model.setModelFileUserName(userName);
        model.setModelFilePassword(password);

        // todo: 随机打分
        double randomValue = 80 + (Math.random() * 20);
        model.setScore(randomValue);
        model.setBizType(CompetitionBizTypeEnum.PERSONAL.getCode());
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());
        model.setCompetitionApplyUserId(bizCompetitionInfoVo.getApplyUserId());
        model.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        model.setMemberJson(JsonUtils.toJsonString(sysUserVo));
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
        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("队伍不存在");
        }
        String memberJson = bizCompetitionModelVo.getMemberJson();
        TeamInfoVO memberVos = JsonUtils.parseObject(memberJson, TeamInfoVO.class);
        BizCompetitionTeamModelVo detail = new BizCompetitionTeamModelVo();
        detail.setTeamId(teamId);
        detail.setTeamName(bizCompetitionTeamVo.getTeamName());
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
        detail.setTeamVo(memberVos.getBizCompetitionTeamVo());
        detail.setTeamUserVos(memberVos.getTeamMemberList());
        return detail;
    }

    @Override
    public BizCompetitionPersonalModelVo personalDetail(Long id) {
        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        String memberJson = bizCompetitionModelVo.getMemberJson();
        BizSysUserVo bizSysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
        BizCompetitionPersonalModelVo detail = new BizCompetitionPersonalModelVo();
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
        detail.setSysUserVo(bizSysUserVo);
        return detail;
    }

    @Override
    public List<CompetitionTeamHighScoreModelVo> getTeamHighScoreList(TeamHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        String teamName = bo.getTeamName();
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
                vo.setModelId(model.getId());
                return vo;
            })
            .sorted((team1, team2) -> Double.compare(team2.getScore(), team1.getScore()))
            .collect(Collectors.toList());
    }

    @Override
    public List<CompetitionPersonalHighScoreModelVo> getPersonalHighScoreList(PersonalHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new RuntimeException("赛事信息不存在");
        }
        String userName = bo.getUserName();
        String workPlace = bo.getWorkPlace();
        String deptName = bo.getDeptName();
        Long status = bizCompetitionInfoVo.getStatus();
        //todo:校验过了公布结束时间

        List<BizCompetitionModelVo> bizCompetitionModelList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
            .eq(BizCompetitionModel::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionModel::getBizType, bizCompetitionInfoVo.getModelTypeId()));


        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            // 空集合
            return Collections.emptyList();
        }
        List<BizCompetitionModelVo> competitionModelList = new ArrayList<>();
        if (StringUtils.isBlank(userName)) {
            competitionModelList = bizCompetitionModelList;
        } else {
            for (BizCompetitionModelVo bizCompetitionModelVo : bizCompetitionModelList) {
                String memberJson = bizCompetitionModelVo.getMemberJson();
                BizSysUserVo sysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                if (sysUserVo !=null && sysUserVo.getUserName().contains(userName)) {
                    competitionModelList.add(bizCompetitionModelVo);
                }
            }
        }

        // 获取每个人的最高分， 并给最后结果从高到底排序
        Map<Long, BizCompetitionModelVo> personHighestScoreMap = competitionModelList.stream()
            .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
            .collect(Collectors.toMap(
                BizCompetitionModelVo::getBizId, // 按personId分组
                Function.identity(), // 保存实体
                (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
            ));
        // 转换为CompetitionHighScoreModelVo并按分数降序排序
        return personHighestScoreMap.values().stream()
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

    }
}
