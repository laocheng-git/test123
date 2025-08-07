package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionPersonResult;
import com.ruoyi.competition.domain.bo.BizCompetitionPersonResultBo;
import com.ruoyi.competition.domain.vo.BizCompetitionPersonResultVo;
import com.ruoyi.competition.mapper.BizCompetitionPersonResultMapper;
import com.ruoyi.competition.service.IBizCompetitionPersonResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 赛事个人结果Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionPersonResultServiceImpl implements IBizCompetitionPersonResultService {

    private final BizCompetitionPersonResultMapper baseMapper;

    /**
     * 查询赛事个人结果
     */
    @Override
    public BizCompetitionPersonResultVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事个人结果列表
     */
    @Override
    public TableDataInfo<BizCompetitionPersonResultVo> queryPageList(BizCompetitionPersonResultBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionPersonResult> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionPersonResultVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事个人结果列表
     */
    @Override
    public List<BizCompetitionPersonResultVo> queryList(BizCompetitionPersonResultBo bo) {
        LambdaQueryWrapper<BizCompetitionPersonResult> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionPersonResult> buildQueryWrapper(BizCompetitionPersonResultBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionPersonResult> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, BizCompetitionPersonResult::getUserId, bo.getUserId());
        lqw.eq(bo.getApplyTime() != null, BizCompetitionPersonResult::getApplyTime, bo.getApplyTime());
        lqw.eq(bo.getApplyStatus() != null, BizCompetitionPersonResult::getApplyStatus, bo.getApplyStatus());
        lqw.eq(bo.getApplyUserId() != null, BizCompetitionPersonResult::getApplyUserId, bo.getApplyUserId());
        lqw.eq(bo.getSubmitTime() != null, BizCompetitionPersonResult::getSubmitTime, bo.getSubmitTime());
        lqw.eq(bo.getTopScore() != null, BizCompetitionPersonResult::getTopScore, bo.getTopScore());
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionPersonResult::getCompetitionId, bo.getCompetitionId());

        lqw.orderByDesc(BizCompetitionPersonResult::getRankNum);
        return lqw;
    }

    /**
     * 新增赛事个人结果
     */
    @Override
    public Boolean insertByBo(BizCompetitionPersonResultBo bo) {
        BizCompetitionPersonResult add = BeanUtil.toBean(bo, BizCompetitionPersonResult.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事个人结果
     */
    @Override
    public Boolean updateByBo(BizCompetitionPersonResultBo bo) {
        BizCompetitionPersonResult update = BeanUtil.toBean(bo, BizCompetitionPersonResult.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionPersonResult entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事个人结果
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
