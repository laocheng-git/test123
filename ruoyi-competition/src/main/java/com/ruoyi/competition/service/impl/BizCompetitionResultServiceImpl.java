package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionResult;
import com.ruoyi.competition.domain.BizCompetitionTeamUser;
import com.ruoyi.competition.domain.bo.BizCompetitionResultBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.CompetitionModelTypeEnum;
import com.ruoyi.competition.mapper.BizCompetitionResultMapper;
import com.ruoyi.competition.mapper.BizCompetitionTeamUserMapper;
import com.ruoyi.competition.service.IBizCompetitionResultService;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import com.ruoyi.competition.service.IProxyCompetitionApi;
import com.ruoyi.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 赛事公布结果Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionResultServiceImpl implements IBizCompetitionResultService {

    private final BizCompetitionResultMapper baseMapper;
    private final SysUserRepository userRepository;
    private final IProxyCompetitionApi proxyCompetitionApi;
    private final IBizCompetitionTeamService bizCompetitionTeamService;
    private final BizCompetitionTeamUserMapper bizCompetitionTeamUserMapper;

    /**
     * 查询赛事公布结果
     */
    @Override
    public BizCompetitionResultVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事公布结果列表
     */
    @Override
    public TableDataInfo<BizCompetitionResultVo> queryPageList(BizCompetitionResultBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionResult> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionResultVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事公布结果列表
     */
    @Override
    public List<BizCompetitionResultVo> queryList(BizCompetitionResultBo bo) {
        LambdaQueryWrapper<BizCompetitionResult> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionResult> buildQueryWrapper(BizCompetitionResultBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionResult> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getBizId()), BizCompetitionResult::getBizId, bo.getBizId());
        lqw.eq(bo.getSubmitTime() != null, BizCompetitionResult::getSubmitTime, bo.getSubmitTime());
        lqw.eq(bo.getModelId() != null, BizCompetitionResult::getModelId, bo.getModelId());
        lqw.eq(bo.getTopScore() != null, BizCompetitionResult::getTopScore, bo.getTopScore());
        lqw.eq(bo.getRankNum() != null, BizCompetitionResult::getRankNum, bo.getRankNum());
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionResult::getCompetitionId, bo.getCompetitionId());
        lqw.like(StringUtils.isNotBlank(bo.getBizName()), BizCompetitionResult::getBizName, bo.getBizName());
        lqw.eq(bo.getBizType() != null, BizCompetitionResult::getBizType, bo.getBizType());
        return lqw;
    }

    /**
     * 新增赛事公布结果
     */
    @Override
    public Boolean insertByBo(BizCompetitionResultBo bo) {
        BizCompetitionResult add = BeanUtil.toBean(bo, BizCompetitionResult.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事公布结果
     */
    @Override
    public Boolean updateByBo(BizCompetitionResultBo bo) {
        BizCompetitionResult update = BeanUtil.toBean(bo, BizCompetitionResult.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionResult entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事公布结果
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizCompetitionResultVo> getResultList(Long competitionId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionResult>().eq(BizCompetitionResult::getCompetitionId, competitionId).orderByAsc(BizCompetitionResult::getRankNum));
    }

    @Override
    public List<BizCompetitionTeamResultVo> getTeamResult(Long competitionId) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        if(!CompetitionModelTypeEnum.TEAM.getCode().equals(bizCompetitionInfoVo.getModelTypeId())){
            throw new ValidateParamException("非团队赛事");
        }
        List<BizCompetitionResultVo> bizCompetitionResultVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionResult>().eq(BizCompetitionResult::getCompetitionId, competitionId));
        List<BizCompetitionTeamResultVo> resultVoList = bizCompetitionResultVos.stream().map(item -> {
            // todo: 需要存库 取json串数据
            BizCompetitionTeamResultVo resultVo = BeanUtil.copyProperties(item, BizCompetitionTeamResultVo.class);
            Long bizId = item.getBizId();
            BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(bizId);
            resultVo.setTeamVo(bizCompetitionTeamVo);

            List<BizCompetitionTeamUser> bizCompetitionTeamUsers = bizCompetitionTeamUserMapper.selectList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, bizId));
            List<Long> userIdList = bizCompetitionTeamUsers.stream().map(BizCompetitionTeamUser::getUserId).collect(Collectors.toList());
            List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
            List<BizSysUserVo> sysUserVos = BeanUtil.copyToList(sysUsers, BizSysUserVo.class);
            resultVo.setMemberList(sysUserVos);
            resultVo.setTeamId(item.getBizId());
            resultVo.setTeamName(item.getBizName());
            return resultVo;
        }).collect(Collectors.toList());
        return resultVoList;
    }

    @Override
    public List<BizCompetitionPersonResultVo> getPersonalResult(Long competitionId) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        if(!CompetitionModelTypeEnum.PERSONAL.getCode().equals(bizCompetitionInfoVo.getModelTypeId())){
            throw new ValidateParamException("非个人赛事");
        }
        List<BizCompetitionResultVo> bizCompetitionResultVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionResult>().eq(BizCompetitionResult::getCompetitionId, competitionId));
        List<BizCompetitionPersonResultVo> resultVoList = bizCompetitionResultVos.stream().map(item-> {
            BizCompetitionPersonResultVo personResultVo = BeanUtil.copyProperties(item, BizCompetitionPersonResultVo.class);
            Long bizId = item.getBizId();
            SysUser sysUser = userRepository.selectById(bizId);
            if (sysUser!=null) {
                BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);
                personResultVo.setUserId(bizId);
                personResultVo.setUserName(item.getBizName());
                personResultVo.setSex(sysUserVo.getSex());
                personResultVo.setWorkPlace(sysUserVo.getWorkPlace());
                personResultVo.setDeptName(sysUserVo.getDeptName());
                personResultVo.setSubmitTime(item.getSubmitTime());
            }
            return personResultVo;
        }).collect(Collectors.toList());
        return resultVoList;
    }
}
