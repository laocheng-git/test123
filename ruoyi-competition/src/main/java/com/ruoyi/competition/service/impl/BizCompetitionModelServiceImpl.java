package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
import com.ruoyi.competition.service.IBizCompetitionModelService;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collection;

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
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;

    /**
     * 查询模型
     */
    @Override
    public BizCompetitionModelVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型列表
     */
    @Override
    public TableDataInfo<BizCompetitionModelVo> queryPageList(BizCompetitionModelBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionModelVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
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
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionModel> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionModel::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getTeamId() != null, BizCompetitionModel::getTeamId, bo.getTeamId());
        lqw.eq(StringUtils.isNotBlank(bo.getRunFileUrl()), BizCompetitionModel::getRunFileUrl, bo.getRunFileUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getSourceFileUrl()), BizCompetitionModel::getSourceFileUrl, bo.getSourceFileUrl());
        lqw.eq(bo.getUserId() != null, BizCompetitionModel::getUserId, bo.getUserId());
        lqw.eq(bo.getUserType() != null, BizCompetitionModel::getUserType, bo.getUserType());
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

        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setTeamId(bo.getTeamId());
        model.setRunFileUrl(bo.getRunFileUrl());
        model.setSourceFileUrl(bo.getSourceFileUrl());
        model.setUserType(1L);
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
        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setUserId(LoginHelper.getUserId());
        model.setRunFileUrl(bo.getRunFileUrl());
        model.setSourceFileUrl(bo.getSourceFileUrl());
        model.setUserType(0L);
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
}
