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
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.domain.NeeDataSet;
import com.ruoyi.competition.mapper.NeeDataSetMapper;
import com.ruoyi.competition.service.INeeDataSetService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求数据集Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class NeeDataSetServiceImpl implements INeeDataSetService {

    private final NeeDataSetMapper baseMapper;

    /**
     * 查询需求数据集
     */
    @Override
    public NeeDataSetVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求数据集列表
     */
    @Override
    public TableDataInfo<NeeDataSetVo> queryPageList(NeeDataSetBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeDataSet> lqw = buildQueryWrapper(bo);
        Page<NeeDataSetVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求数据集列表
     */
    @Override
    public List<NeeDataSetVo> queryList(NeeDataSetBo bo) {
        LambdaQueryWrapper<NeeDataSet> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeDataSet> buildQueryWrapper(NeeDataSetBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeDataSet> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, NeeDataSet::getCompetitionId, bo.getCompetitionId());
        lqw.eq(StringUtils.isNotBlank(bo.getCompetitionType()), NeeDataSet::getCompetitionType, bo.getCompetitionType());
        lqw.eq(bo.getDataSetId() != null, NeeDataSet::getDataSetId, bo.getDataSetId());
        lqw.eq(bo.getStandardSetId() != null, NeeDataSet::getStandardSetId, bo.getStandardSetId());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), NeeDataSet::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getDataFormat()), NeeDataSet::getDataFormat, bo.getDataFormat());
        lqw.eq(StringUtils.isNotBlank(bo.getDataSetState()), NeeDataSet::getDataSetState, bo.getDataSetState());
        lqw.eq(StringUtils.isNotBlank(bo.getRemark1()), NeeDataSet::getRemark1, bo.getRemark1());
        lqw.eq(StringUtils.isNotBlank(bo.getRemark2()), NeeDataSet::getRemark2, bo.getRemark2());
        return lqw;
    }

    /**
     * 新增需求数据集
     */
    @Override
    public Boolean insertByBo(NeeDataSetBo bo) {
        NeeDataSet add = BeanUtil.toBean(bo, NeeDataSet.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求数据集
     */
    @Override
    public Boolean updateByBo(NeeDataSetBo bo) {
        NeeDataSet update = BeanUtil.toBean(bo, NeeDataSet.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeDataSet entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求数据集
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
