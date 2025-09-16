package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.NeeDeveloperScoreBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperScoreVo;
import com.ruoyi.competition.domain.NeeDeveloperScore;
import com.ruoyi.competition.mapper.NeeDeveloperScoreMapper;
import com.ruoyi.competition.service.INeeDeveloperScoreService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 开发者遴选计算分数Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-16
 */
@RequiredArgsConstructor
@Service
public class NeeDeveloperScoreServiceImpl implements INeeDeveloperScoreService {

    private final NeeDeveloperScoreMapper baseMapper;

    /**
     * 查询开发者遴选计算分数
     */
    @Override
    public NeeDeveloperScoreVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询开发者遴选计算分数列表
     */
    @Override
    public TableDataInfo<NeeDeveloperScoreVo> queryPageList(NeeDeveloperScoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeDeveloperScore> lqw = buildQueryWrapper(bo);
        Page<NeeDeveloperScoreVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询开发者遴选计算分数列表
     */
    @Override
    public List<NeeDeveloperScoreVo> queryList(NeeDeveloperScoreBo bo) {
        LambdaQueryWrapper<NeeDeveloperScore> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeDeveloperScore> buildQueryWrapper(NeeDeveloperScoreBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeDeveloperScore> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, NeeDeveloperScore::getUserId, bo.getUserId());
        lqw.eq(StringUtils.isNotBlank(bo.getLevel2ScoreJson()), NeeDeveloperScore::getLevel2ScoreJson, bo.getLevel2ScoreJson());
        lqw.eq(StringUtils.isNotBlank(bo.getLevel3ScoreJson()), NeeDeveloperScore::getLevel3ScoreJson, bo.getLevel3ScoreJson());
        lqw.eq(bo.getSystemId() != null, NeeDeveloperScore::getSystemId, bo.getSystemId());
        lqw.eq(bo.getBizType() != null, NeeDeveloperScore::getBizType, bo.getBizType());
        lqw.eq(bo.getScore() != null, NeeDeveloperScore::getScore, bo.getScore());
        return lqw;
    }

    /**
     * 新增开发者遴选计算分数
     */
    @Override
    public Boolean insertByBo(NeeDeveloperScoreBo bo) {
        NeeDeveloperScore add = BeanUtil.toBean(bo, NeeDeveloperScore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改开发者遴选计算分数
     */
    @Override
    public Boolean updateByBo(NeeDeveloperScoreBo bo) {
        NeeDeveloperScore update = BeanUtil.toBean(bo, NeeDeveloperScore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeDeveloperScore entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除开发者遴选计算分数
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
