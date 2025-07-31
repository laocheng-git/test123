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
import com.ruoyi.competition.domain.bo.BizCompetitionTeamApplyBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.BizCompetitionTeamApply;
import com.ruoyi.competition.mapper.BizCompetitionTeamApplyMapper;
import com.ruoyi.competition.service.IBizCompetitionTeamApplyService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 参赛队伍申请信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionTeamApplyServiceImpl implements IBizCompetitionTeamApplyService {

    private final BizCompetitionTeamApplyMapper baseMapper;

    /**
     * 查询参赛队伍申请信息
     */
    @Override
    public BizCompetitionTeamApplyVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询参赛队伍申请信息列表
     */
    @Override
    public TableDataInfo<BizCompetitionTeamApplyVo> queryPageList(BizCompetitionTeamApplyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionTeamApplyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询参赛队伍申请信息列表
     */
    @Override
    public List<BizCompetitionTeamApplyVo> queryList(BizCompetitionTeamApplyBo bo) {
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionTeamApply> buildQueryWrapper(BizCompetitionTeamApplyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionTeamApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getTeamId()), BizCompetitionTeamApply::getTeamId, bo.getTeamId());
        lqw.eq(bo.getUserId() != null, BizCompetitionTeamApply::getUserId, bo.getUserId());
        lqw.eq(bo.getStatus() != null, BizCompetitionTeamApply::getStatus, bo.getStatus());
        lqw.eq(bo.getApplyTime() != null, BizCompetitionTeamApply::getApplyTime, bo.getApplyTime());
        lqw.eq(bo.getApplyStatus() != null, BizCompetitionTeamApply::getApplyStatus, bo.getApplyStatus());
        lqw.eq(bo.getApplyUserId() != null, BizCompetitionTeamApply::getApplyUserId, bo.getApplyUserId());
        return lqw;
    }

    /**
     * 新增参赛队伍申请信息
     */
    @Override
    public Boolean insertByBo(BizCompetitionTeamApplyBo bo) {
        BizCompetitionTeamApply add = BeanUtil.toBean(bo, BizCompetitionTeamApply.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改参赛队伍申请信息
     */
    @Override
    public Boolean updateByBo(BizCompetitionTeamApplyBo bo) {
        BizCompetitionTeamApply update = BeanUtil.toBean(bo, BizCompetitionTeamApply.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionTeamApply entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除参赛队伍申请信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
