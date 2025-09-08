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
import com.ruoyi.competition.domain.bo.ModIndicatorInfoBo;
import com.ruoyi.competition.domain.vo.ModIndicatorInfoVo;
import com.ruoyi.competition.domain.ModIndicatorInfo;
import com.ruoyi.competition.mapper.ModIndicatorInfoMapper;
import com.ruoyi.competition.service.IModIndicatorInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 模型遴选指标Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@RequiredArgsConstructor
@Service
public class ModIndicatorInfoServiceImpl implements IModIndicatorInfoService {

    private final ModIndicatorInfoMapper baseMapper;

    /**
     * 查询模型遴选指标
     */
    @Override
    public ModIndicatorInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型遴选指标列表
     */
    @Override
    public TableDataInfo<ModIndicatorInfoVo> queryPageList(ModIndicatorInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ModIndicatorInfo> lqw = buildQueryWrapper(bo);
        Page<ModIndicatorInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型遴选指标列表
     */
    @Override
    public List<ModIndicatorInfoVo> queryList(ModIndicatorInfoBo bo) {
        LambdaQueryWrapper<ModIndicatorInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ModIndicatorInfo> buildQueryWrapper(ModIndicatorInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ModIndicatorInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getIndicatorSystemId() != null, ModIndicatorInfo::getIndicatorSystemId, bo.getIndicatorSystemId());
        lqw.like(StringUtils.isNotBlank(bo.getIndicatorName()), ModIndicatorInfo::getIndicatorName, bo.getIndicatorName());
        lqw.eq(bo.getIndicatorWeight() != null, ModIndicatorInfo::getIndicatorWeight, bo.getIndicatorWeight());
        lqw.eq(StringUtils.isNotBlank(bo.getCalculationMethod()), ModIndicatorInfo::getCalculationMethod, bo.getCalculationMethod());
        return lqw;
    }

    /**
     * 新增模型遴选指标
     */
    @Override
    public Boolean insertByBo(ModIndicatorInfoBo bo) {
        ModIndicatorInfo add = BeanUtil.toBean(bo, ModIndicatorInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型遴选指标
     */
    @Override
    public Boolean updateByBo(ModIndicatorInfoBo bo) {
        ModIndicatorInfo update = BeanUtil.toBean(bo, ModIndicatorInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ModIndicatorInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型遴选指标
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
