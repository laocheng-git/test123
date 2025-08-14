package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.bo.CompetitionDatasetInfoBatchAddBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.mapper.SysOssMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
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
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final SysOssMapper sysOssMapper;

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
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionDatasetInfo::getCompetitionId, bo.getCompetitionId());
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
        CompetitionDataSetTypeEnum dataSetTypeEnum = CompetitionDataSetTypeEnum.getByCode(bo.getDataType());
        if (dataSetTypeEnum == null) {
            throw new RuntimeException("数据集类型不存在");
        }
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非赛事申请人");
        }

        Long status = bizCompetitionInfoVo.getStatus();
        if (CompetitionDataSetTypeEnum.DATASET == dataSetTypeEnum) {
            if (!Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode()
            ).contains(status)) {
                throw new RuntimeException("该赛事状态不能进行操数据集");
            }
        } else if (CompetitionDataSetTypeEnum.STANDARD == dataSetTypeEnum) {
            if (!Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode()
            ).contains(status)) {
                throw new RuntimeException("该赛事状态不能进行标准集");
            }

        }


        BizCompetitionDatasetInfo add = BeanUtil.toBean(bo, BizCompetitionDatasetInfo.class);
        validEntityBeforeSave(add);

        Long ossId = add.getOssId();
        SysOssVo sysOssVo = sysOssMapper.selectVoById(ossId);
        if (sysOssVo == null) {
            throw new RuntimeException("文件信息不存在");
        }
        String fileType = null;
        if (dataSetTypeEnum == CompetitionDataSetTypeEnum.DATASET) {
            fileType = DatasetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix());
            if (fileType == null) {
                throw new RuntimeException("文件类型不符合数据集要求");
            }
        } else if (dataSetTypeEnum == CompetitionDataSetTypeEnum.STANDARD) {
            fileType = StandardsetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix());
            if (fileType == null) {
                throw new RuntimeException("文件类型不符合标准集要求");
            }
        }


        Long lastVersion = getLastVersion(competitionId, bo.getDataType());
        add.setCompetitionId(competitionId)
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setFileName(sysOssVo.getOriginalName())
            .setFileType(fileType)
            .setUploadTime(new Date())
            .setRemark(bo.getRemark())
            .setUseFlag(CommonYesOrNoEnum.NO.getCode())
            .setOssId(ossId)
            .setVersion(lastVersion+1)
            .setDataType(bo.getDataType())
            .setOssUrl(sysOssVo.getUrl())
            .setUserId(LoginHelper.getUserId());
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());

        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    private Long getLastVersion(Long competitionId, Long dataType) {
        BizCompetitionDatasetInfo bizCompetitionDatasetInfo = baseMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId)
            .eq(BizCompetitionDatasetInfo::getDataType, dataType)
            .orderByDesc(BizCompetitionDatasetInfo::getVersion)
            .last("limit 1")
        );
        return bizCompetitionDatasetInfo == null?0L:bizCompetitionDatasetInfo.getVersion();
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
            throw new RuntimeException("赛事数据集不存在");
        }
        Long useFlag = bizCompetitionDatasetInfoVo.getUseFlag();
        if (useFlag == 1L) {
            throw new RuntimeException("赛事数据集正在应用中");
        }

        Long competitionId = bizCompetitionDatasetInfoVo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非赛事申请人");
        }
        BizCompetitionDatasetInfo useDataSet = baseMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
                .eq(BizCompetitionDatasetInfo::getCompetitionId, bizCompetitionDatasetInfoVo.getCompetitionId())
                .eq(BizCompetitionDatasetInfo::getDataType, bizCompetitionDatasetInfoVo.getDataType())
            .eq(BizCompetitionDatasetInfo::getUseFlag, 1L)
            .last("limit 1")
        );
        if (useDataSet != null) {
            BizCompetitionDatasetInfo update = new BizCompetitionDatasetInfo();
            update.setId(useDataSet.getId());
            update.setUseFlag(0L);
            update.setUpdateBy(LoginHelper.getUsername());
            update.setUploadTime(new Date());
            baseMapper.updateById(update);
        }

        BizCompetitionDatasetInfo applyUpdate = new BizCompetitionDatasetInfo();
        applyUpdate.setId(bizCompetitionDatasetInfoVo.getId());
        applyUpdate.setUseFlag(1L);
        applyUpdate.setUpdateBy(LoginHelper.getUsername());
        applyUpdate.setUploadTime(new Date());
        baseMapper.updateById(applyUpdate);

        if (CompetitionDataSetTypeEnum.DATASET.getCode().equals(bizCompetitionDatasetInfoVo.getDataType())) {
            bizCompetitionInfoMapper.updateById(new BizCompetitionInfo().setId(bizCompetitionDatasetInfoVo.getCompetitionId())
                    .setDatasetOssVersion(bizCompetitionDatasetInfoVo.getVersion())
            );
        } else if (CompetitionDataSetTypeEnum.STANDARD.getCode().equals(bizCompetitionDatasetInfoVo.getDataType())) {
            bizCompetitionInfoMapper.updateById(new BizCompetitionInfo().setId(bizCompetitionDatasetInfoVo.getCompetitionId())
                    .setStandardOssVersion(bizCompetitionDatasetInfoVo.getVersion())
            );
        }

        return true;
    }

    @Override
    public Boolean deleteById(Long id) {
        BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo = baseMapper.selectVoById(id);
        if (bizCompetitionDatasetInfoVo == null) {
            throw new RuntimeException("赛事数据集不存在");
        }

        Long competitionId = bizCompetitionDatasetInfoVo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非赛事申请人");
        }

        Long useFlag = bizCompetitionDatasetInfoVo.getUseFlag();
        if (useFlag == 1L) {
            throw new RuntimeException("赛事数据集正在应用中，不允许删除");
        }
        return baseMapper.deleteById(id)>0;
    }



    @Override
    public Boolean batchInsert(CompetitionDatasetInfoBatchAddBo batchAddBo) {
        Long competitionId = batchAddBo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long applyUserId = bizCompetitionInfoVo.getApplyUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非赛事申请人");
        }

        this.insertByBo(new BizCompetitionDatasetInfoBo().setCompetitionId(batchAddBo.getCompetitionId())
            .setDataType(CompetitionDataSetTypeEnum.DATASET.getCode())
            .setOssId(batchAddBo.getDatasetOssId())
            .setOssUrl(batchAddBo.getDatasetOssUrl())
            .setRemark(batchAddBo.getDatasetRemark())
        );

        this.insertByBo(new BizCompetitionDatasetInfoBo().setCompetitionId(batchAddBo.getCompetitionId())
            .setDataType(CompetitionDataSetTypeEnum.STANDARD.getCode())
            .setOssId(batchAddBo.getStandardOssId())
            .setOssUrl(batchAddBo.getStandardOssUrl())
            .setRemark(batchAddBo.getStandardRemark())
        );

        return true;
    }
}
