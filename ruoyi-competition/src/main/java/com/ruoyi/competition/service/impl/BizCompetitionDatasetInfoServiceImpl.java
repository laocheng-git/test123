package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.bo.CompetitionDatasetInfoBatchAddBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.CompetitionDataSetTypeEnum;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import com.ruoyi.competition.strategy.dataset.DatasetHandler;
import com.ruoyi.competition.strategy.dataset.DatasetHandlerHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * 赛事数据集维护Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionDatasetInfoServiceImpl implements IBizCompetitionDatasetInfoService {

    private final BizCompetitionDatasetInfoMapper baseMapper;
    private final CompetitionInfoRepository competitionInfoRepository;

    /**
     * 查询赛事数据集维护
     */
    @Override
    public BizCompetitionDatasetInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事数据集维护列表
     */
    @Override
    public TableDataInfo<BizCompetitionDatasetInfoVo> queryPageList(BizCompetitionDatasetInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionDatasetInfo> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionDatasetInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事数据集维护列表
     */
    @Override
    public List<BizCompetitionDatasetInfoVo> queryList(BizCompetitionDatasetInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionDatasetInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionDatasetInfo> buildQueryWrapper(BizCompetitionDatasetInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionDatasetInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getBizId() != null, BizCompetitionDatasetInfo::getBizId, bo.getBizId());
        lqw.eq(bo.getUserId() != null, BizCompetitionDatasetInfo::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), BizCompetitionDatasetInfo::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getFileType()), BizCompetitionDatasetInfo::getFileType, bo.getFileType());
        lqw.eq(bo.getUploadTime() != null, BizCompetitionDatasetInfo::getUploadTime, bo.getUploadTime());
        lqw.eq(bo.getUseFlag() != null, BizCompetitionDatasetInfo::getUseFlag, bo.getUseFlag());
        lqw.eq(bo.getDataType() != null, BizCompetitionDatasetInfo::getDataType, bo.getDataType());
        return lqw;
    }

    /**
     * 新增赛事数据集维护
     */
    @Override
    public Boolean insertByBo(BizCompetitionDatasetInfoBo bo) {

        DatasetHandler fetch = DatasetHandlerHolder.fetch(CompetitionDataSetTypeEnum.getNameByCode(bo.getDataType()));
        return fetch.insertData(bo);
    }

    /**
     * 修改赛事数据集维护
     */
    @Override
    public Boolean updateByBo(BizCompetitionDatasetInfoBo bo) {
        BizCompetitionDatasetInfo update = BeanUtil.toBean(bo, BizCompetitionDatasetInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionDatasetInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事数据集维护
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean apply(Long id) {
        BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo = baseMapper.selectVoById(id);
        if (bizCompetitionDatasetInfoVo == null) {
            throw new ValidateParamException("赛事数据集不存在");
        }

        Long dataType = bizCompetitionDatasetInfoVo.getDataType();
        String dataSetTypeName = CompetitionDataSetTypeEnum.getNameByCode(dataType);
        DatasetHandler fetch = DatasetHandlerHolder.fetch(dataSetTypeName);
        return fetch.apply(bizCompetitionDatasetInfoVo);
    }

    @Override
    public Boolean deleteById(Long id) {
        BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo = baseMapper.selectVoById(id);
        if (bizCompetitionDatasetInfoVo == null) {
            throw new ValidateParamException("赛事数据集不存在");
        }

        Long competitionId = bizCompetitionDatasetInfoVo.getBizId();
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new ValidateParamException("赛事信息不存在");
        }
        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("非赛事申请人");
        }

        Long useFlag = bizCompetitionDatasetInfoVo.getUseFlag();
        if (useFlag == 1L) {
            throw new ValidateParamException("赛事数据集正在应用中，不允许删除");
        }
        return baseMapper.deleteById(id)>0;
    }



    @Override
    public Boolean batchInsert(CompetitionDatasetInfoBatchAddBo batchAddBo) {
        Long competitionId = batchAddBo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new ValidateParamException("赛事信息不存在");
        }

        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("非赛事申请人");
        }

        this.insertByBo(new BizCompetitionDatasetInfoBo().setBizId(batchAddBo.getCompetitionId())
            .setDataType(CompetitionDataSetTypeEnum.DATASET.getCode())
            .setOssId(batchAddBo.getDatasetOssId())
            .setOssUrl(batchAddBo.getDatasetOssUrl())
            .setRemark(batchAddBo.getDatasetRemark())
        );

        this.insertByBo(new BizCompetitionDatasetInfoBo().setBizId(batchAddBo.getCompetitionId())
            .setDataType(CompetitionDataSetTypeEnum.STANDARD.getCode())
            .setOssId(batchAddBo.getStandardOssId())
            .setOssUrl(batchAddBo.getStandardOssUrl())
            .setRemark(batchAddBo.getStandardRemark())
        );

        return true;
    }

    @Override
    public BizCompetitionDatasetInfo getUseOneDataset(Long competitionId, CompetitionDataSetTypeEnum dataSetTypeEnum) {
        BizCompetitionDatasetInfo datasetInfo = baseMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getBizId, competitionId)
            .eq(BizCompetitionDatasetInfo::getDataType, dataSetTypeEnum.getCode())
            .eq(BizCompetitionDatasetInfo::getUseFlag, CommonYesOrNoEnum.YES.getCode())
            .last("limit 1")
        );
        return datasetInfo;
    }

    @Override
    public Boolean insert(BizCompetitionDatasetInfo bizCompetitionDatasetInfo) {
        return baseMapper.insert(bizCompetitionDatasetInfo)>0;
    }

    @Override
    public List<BizCompetitionDatasetInfo> queryRelateList(Long competitionId, CompetitionDataSetTypeEnum competitionDataSetTypeEnum) {
        return  baseMapper.selectList(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getDataType, competitionDataSetTypeEnum.getCode())
            .eq(BizCompetitionDatasetInfo::getBizId, competitionId));
    }
}
