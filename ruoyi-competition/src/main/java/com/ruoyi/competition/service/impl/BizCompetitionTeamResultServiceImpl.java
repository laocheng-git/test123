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
import com.ruoyi.competition.domain.bo.BizCompetitionTeamResultBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamResultVo;
import com.ruoyi.competition.domain.BizCompetitionTeamResult;
import com.ruoyi.competition.mapper.BizCompetitionTeamResultMapper;
import com.ruoyi.competition.service.IBizCompetitionTeamResultService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 赛事团队结果Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionTeamResultServiceImpl implements IBizCompetitionTeamResultService {

    private final BizCompetitionTeamResultMapper baseMapper;

    /**
     * 查询赛事团队结果
     */
    @Override
    public BizCompetitionTeamResultVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事团队结果列表
     */
    @Override
    public TableDataInfo<BizCompetitionTeamResultVo> queryPageList(BizCompetitionTeamResultBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionTeamResult> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionTeamResultVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事团队结果列表
     */
    @Override
    public List<BizCompetitionTeamResultVo> queryList(BizCompetitionTeamResultBo bo) {
        LambdaQueryWrapper<BizCompetitionTeamResult> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionTeamResult> buildQueryWrapper(BizCompetitionTeamResultBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionTeamResult> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getTeamId()), BizCompetitionTeamResult::getTeamId, bo.getTeamId());
        lqw.eq(bo.getSubmitTime() != null, BizCompetitionTeamResult::getSubmitTime, bo.getSubmitTime());
        lqw.eq(StringUtils.isNotBlank(bo.getModelCode()), BizCompetitionTeamResult::getModelCode, bo.getModelCode());
        lqw.eq(bo.getTopScore() != null, BizCompetitionTeamResult::getTopScore, bo.getTopScore());
        return lqw;
    }

    /**
     * 新增赛事团队结果
     */
    @Override
    public Boolean insertByBo(BizCompetitionTeamResultBo bo) {
        BizCompetitionTeamResult add = BeanUtil.toBean(bo, BizCompetitionTeamResult.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事团队结果
     */
    @Override
    public Boolean updateByBo(BizCompetitionTeamResultBo bo) {
        BizCompetitionTeamResult update = BeanUtil.toBean(bo, BizCompetitionTeamResult.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionTeamResult entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事团队结果
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
