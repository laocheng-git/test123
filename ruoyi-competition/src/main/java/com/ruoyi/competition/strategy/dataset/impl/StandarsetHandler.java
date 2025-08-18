package com.ruoyi.competition.strategy.dataset.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.strategy.dataset.AbstractDatasetHandler;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.mapper.SysOssMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.Date;

@RequiredArgsConstructor
@Slf4j
@Component("standarsetHandler")
public class StandarsetHandler  extends AbstractDatasetHandler {

    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizCompetitionDatasetInfoMapper baseMapper;
    private final SysOssMapper sysOssMapper;
    @Override
    public String getBizType() {
        return CompetitionDataSetTypeEnum.STANDARD.getName();
    }

    @Override
    public Boolean insertData(BizCompetitionDatasetInfoBo bo) {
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
        if (CompetitionDataSetTypeEnum.STANDARD == dataSetTypeEnum) {
            if (!Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode()
            ).contains(status)) {
                throw new RuntimeException("该赛事状态不能进行标准集");
            }

        }

        BizCompetitionDatasetInfo add = BeanUtil.toBean(bo, BizCompetitionDatasetInfo.class);

        Long ossId = add.getOssId();
        SysOssVo sysOssVo = sysOssMapper.selectVoById(ossId);
        if (sysOssVo == null) {
            throw new RuntimeException("文件信息不存在");
        }
        String fileType = null;
        if (dataSetTypeEnum == CompetitionDataSetTypeEnum.STANDARD) {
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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean apply(BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo) {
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

       return bizCompetitionInfoMapper.updateById(new BizCompetitionInfo().setId(bizCompetitionDatasetInfoVo.getCompetitionId())
                .setStandardOssVersion(bizCompetitionDatasetInfoVo.getVersion())
            )>0;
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
}
