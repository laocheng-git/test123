package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.NeeDataSet;
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.enums.CompetitionDataSetTypeEnum;
import com.ruoyi.competition.mapper.NeeDataSetMapper;
import com.ruoyi.competition.service.INeeDataSetService;
import com.ruoyi.competition.strategy.demandDataSet.DatasetHandler;
import com.ruoyi.competition.strategy.demandDataSet.DatasetHandlerHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 需求数据集Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-23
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
        lqw.eq(bo.getDemandId() != null, NeeDataSet::getDemandId, bo.getDemandId());
        lqw.eq(bo.getUserId() != null, NeeDataSet::getUserId, bo.getUserId());
        lqw.eq(bo.getOssId() != null, NeeDataSet::getOssId, bo.getOssId());
        lqw.eq(StringUtils.isNotBlank(bo.getOssUrl()), NeeDataSet::getOssUrl, bo.getOssUrl());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), NeeDataSet::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getFileType()), NeeDataSet::getFileType, bo.getFileType());
        lqw.eq(bo.getUploadTime() != null, NeeDataSet::getUploadTime, bo.getUploadTime());
        lqw.eq(bo.getFileClass() != null, NeeDataSet::getFileClass, bo.getFileClass());
        lqw.eq(bo.getUseFlag() != null, NeeDataSet::getUseFlag, bo.getUseFlag());
        return lqw;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean apply(Long id) {
        NeeDataSetVo neeDataSetVo = baseMapper.selectVoById(id);
        Long dataType = neeDataSetVo.getFileClass();
        String dataSetTypeName = CompetitionDataSetTypeEnum.getNameByCode(dataType);
        DatasetHandler fetch = DatasetHandlerHolder.fetch(dataSetTypeName);
        return fetch.apply(neeDataSetVo);
    }

    /**
     * 新增需求数据集
     */
    @Override
    public Boolean insertByBo(NeeDataSetBo bo) {
        DatasetHandler fetch = DatasetHandlerHolder.fetch(CompetitionDataSetTypeEnum.getNameByCode(bo.getFileClass()));
        return fetch.insertData(bo);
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
            ids.forEach(item -> {
                NeeDataSetVo neeDataSetVo = baseMapper.selectVoById(item);
                if (neeDataSetVo == null) {
                    throw new ValidateParamException("数据信息不存在，请重新选择。");
                }
                if (neeDataSetVo.getUseFlag() == 1L) {
                    throw new ValidateParamException("数据信息应用中，请重新选择。");
                }
            });
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
