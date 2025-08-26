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
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofVo;
import com.ruoyi.competition.domain.NeeSelectionModelInof;
import com.ruoyi.competition.mapper.NeeSelectionModelInofMapper;
import com.ruoyi.competition.service.INeeSelectionModelInofService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 模型遴选数据Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@RequiredArgsConstructor
@Service
public class NeeSelectionModelInofServiceImpl implements INeeSelectionModelInofService {

    private final NeeSelectionModelInofMapper baseMapper;

    /**
     * 查询模型遴选数据
     */
    @Override
    public NeeSelectionModelInofVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型遴选数据列表
     */
    @Override
    public TableDataInfo<NeeSelectionModelInofVo> queryPageList(NeeSelectionModelInofBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeSelectionModelInof> lqw = buildQueryWrapper(bo);
        Page<NeeSelectionModelInofVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型遴选数据列表
     */
    @Override
    public List<NeeSelectionModelInofVo> queryList(NeeSelectionModelInofBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInof> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeSelectionModelInof> buildQueryWrapper(NeeSelectionModelInofBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeSelectionModelInof> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeSelectionModelInof::getDemandId, bo.getDemandId());
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), NeeSelectionModelInof::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getSubUnit()), NeeSelectionModelInof::getSubUnit, bo.getSubUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getSubDept()), NeeSelectionModelInof::getSubDept, bo.getSubDept());
        lqw.eq(StringUtils.isNotBlank(bo.getKeyWords()), NeeSelectionModelInof::getKeyWords, bo.getKeyWords());
        lqw.eq(StringUtils.isNotBlank(bo.getSimilarity()), NeeSelectionModelInof::getSimilarity, bo.getSimilarity());
        lqw.eq(StringUtils.isNotBlank(bo.getFeedbackScore()), NeeSelectionModelInof::getFeedbackScore, bo.getFeedbackScore());
        lqw.eq(bo.getSubTime() != null, NeeSelectionModelInof::getSubTime, bo.getSubTime());
        return lqw;
    }

    /**
     * 新增模型遴选数据
     */
    @Override
    public Boolean insertByBo(NeeSelectionModelInofBo bo) {
        NeeSelectionModelInof add = BeanUtil.toBean(bo, NeeSelectionModelInof.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型遴选数据
     */
    @Override
    public Boolean updateByBo(NeeSelectionModelInofBo bo) {
        NeeSelectionModelInof update = BeanUtil.toBean(bo, NeeSelectionModelInof.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeSelectionModelInof entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型遴选数据
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
