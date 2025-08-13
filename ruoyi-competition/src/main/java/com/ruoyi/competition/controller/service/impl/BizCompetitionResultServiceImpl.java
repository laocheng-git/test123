package com.ruoyi.competition.controller.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.controller.domain.BizCompetitionResult;
import com.ruoyi.competition.controller.domain.bo.BizCompetitionResultBo;
import com.ruoyi.competition.controller.domain.vo.BizCompetitionResultVo;
import com.ruoyi.competition.controller.mapper.BizCompetitionResultMapper;
import com.ruoyi.competition.controller.service.IBizCompetitionResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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
}
