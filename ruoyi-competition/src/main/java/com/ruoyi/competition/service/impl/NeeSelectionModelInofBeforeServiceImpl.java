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
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofBeforeVo;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import com.ruoyi.competition.service.INeeSelectionModelInofBeforeService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 模型遴选数据(前）Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@RequiredArgsConstructor
@Service
public class NeeSelectionModelInofBeforeServiceImpl implements INeeSelectionModelInofBeforeService {

    private final NeeSelectionModelInofBeforeMapper baseMapper;

    /**
     * 查询模型遴选数据(前）
     */
    @Override
    public NeeSelectionModelInofBeforeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型遴选数据(前）列表
     */
    @Override
    public TableDataInfo<NeeSelectionModelInofBeforeVo> queryPageList(NeeSelectionModelInofBeforeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        Page<NeeSelectionModelInofBeforeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型遴选数据(前）列表
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> queryList(NeeSelectionModelInofBeforeBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeSelectionModelInofBefore> buildQueryWrapper(NeeSelectionModelInofBeforeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeSelectionModelInofBefore::getDemandId, bo.getDemandId());
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), NeeSelectionModelInofBefore::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getSubUnit()), NeeSelectionModelInofBefore::getSubUnit, bo.getSubUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getSubDept()), NeeSelectionModelInofBefore::getSubDept, bo.getSubDept());
        lqw.like(StringUtils.isNotBlank(bo.getKeyWords()), NeeSelectionModelInofBefore::getKeyWords, bo.getKeyWords());
        lqw.eq(StringUtils.isNotBlank(bo.getSimilarity()), NeeSelectionModelInofBefore::getSimilarity, bo.getSimilarity());
        lqw.eq(StringUtils.isNotBlank(bo.getFeedbackScore()), NeeSelectionModelInofBefore::getFeedbackScore, bo.getFeedbackScore());
        lqw.eq(bo.getSubTime() != null, NeeSelectionModelInofBefore::getSubTime, bo.getSubTime());
        lqw.eq(bo.getModelId() != null, NeeSelectionModelInofBefore::getModelId, bo.getModelId());
        lqw.eq(bo.getTaskScene() != null, NeeSelectionModelInofBefore::getTaskScene, bo.getTaskScene());
        lqw.eq(bo.getTaskDirection() != null, NeeSelectionModelInofBefore::getTaskDirection, bo.getTaskDirection());
        return lqw;
    }

    /**
     * 新增模型遴选数据(前）
     */
    @Override
    public Boolean insertByBo(NeeSelectionModelInofBeforeBo bo) {
        NeeSelectionModelInofBefore add = BeanUtil.toBean(bo, NeeSelectionModelInofBefore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型遴选数据(前）
     */
    @Override
    public Boolean updateByBo(NeeSelectionModelInofBeforeBo bo) {
        NeeSelectionModelInofBefore update = BeanUtil.toBean(bo, NeeSelectionModelInofBefore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeSelectionModelInofBefore entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型遴选数据(前）
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
