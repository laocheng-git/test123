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
import com.ruoyi.competition.domain.bo.BizCompetitionApplyBo;
import com.ruoyi.competition.domain.vo.BizCompetitionApplyVo;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.mapper.BizCompetitionApplyMapper;
import com.ruoyi.competition.service.IBizCompetitionApplyService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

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

    /**
     * 查询参赛报名
     */
    @Override
    public BizCompetitionApplyVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询参赛报名列表
     */
    @Override
    public TableDataInfo<BizCompetitionApplyVo> queryPageList(BizCompetitionApplyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionApply> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionApplyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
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
        lqw.eq(bo.getTeamId() != null, BizCompetitionApply::getTeamId, bo.getTeamId());
        lqw.eq(bo.getUserId() != null, BizCompetitionApply::getUserId, bo.getUserId());
        lqw.eq(bo.getUserType() != null, BizCompetitionApply::getUserType, bo.getUserType());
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
}
