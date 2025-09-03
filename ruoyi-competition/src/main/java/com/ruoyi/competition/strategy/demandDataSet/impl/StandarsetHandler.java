package com.ruoyi.competition.strategy.demandDataSet.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.NeeDataSet;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.NeeDataSetMapper;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.strategy.demandDataSet.AbstractDatasetHandler;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.service.ISysOssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Date;

/**
 * 需求数据集处理
 * @author czz
 */
@RequiredArgsConstructor
@Slf4j
@Component("DemandStandarsetHandler")
public class StandarsetHandler extends AbstractDatasetHandler {

    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final NeeDataSetMapper neeDataSetMapper;
    private final ISysOssService sysOssService;
    @Override
    public String getBizType() {
        return CompetitionDataSetTypeEnum.DEMANDSTANDARD.getName();
    }

    @Override
    public Boolean insertData(NeeDataSetBo bo) {
        Long demandId = bo.getDemandId();
        NeeProcedureInfoVo neeProcedureInfoVo = neeProcedureInfoMapper.selectVoById(demandId);
        if (neeProcedureInfoVo == null) {
            throw new RuntimeException("需求信息不存在");
        }

        Long applyUserId = neeProcedureInfoVo.getUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非需求提起人");
        }

        Long status = neeProcedureInfoVo.getDemandCheckState();
        //在“待反馈”、“待核对”、“待确认”、“待审批”、“待下发”状态下都可上传及应用数据集
        if (!Arrays.asList(NeedStatusEnum.WAIT_FEEDBACK.getCode(),
            NeedStatusEnum.WAIT_CHECK.getCode(),
            NeedStatusEnum.WAIT_CONFIRM.getCode(),
            NeedStatusEnum.WAIT_APPROVE.getCode(),
            NeedStatusEnum.WAIT_ISSUE.getCode()
        ).contains(status)) {
            throw new RuntimeException("该需求状态不能进行操标准集");
        }

        NeeDataSet add = BeanUtil.toBean(bo, NeeDataSet.class);

        Long ossId = add.getOssId();
        SysOssVo sysOssVo = sysOssService.getById(ossId);
        if (sysOssVo == null) {
            throw new RuntimeException("文件信息不存在");
        }
        String fileType = StandardsetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix());
        if (fileType == null) {
            throw new RuntimeException("文件类型不符合标准集要求");
        }

        Long lastVersion = getLastVersion(demandId, bo.getFileClass());
        add.setDemandId(demandId)
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setFileName(sysOssVo.getOriginalName())
            .setFileType(fileType)
            .setUploadTime(new Date())
            .setRemark(bo.getRemark())
            .setUseFlag(CommonYesOrNoEnum.NO.getCode())
            .setOssId(ossId)
            .setVersion(lastVersion+1)
            .setFileClass(bo.getFileClass())
            .setOssUrl(sysOssVo.getUrl())
            .setUserId(LoginHelper.getUserId());
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());

        boolean flag = neeDataSetMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean apply(NeeDataSetVo neeDataSetVo) {
        Long useFlag = neeDataSetVo.getUseFlag();
        if (useFlag == 1L) {
            throw new RuntimeException("需求标准集正在应用中");
        }

        Long demandId = neeDataSetVo.getDemandId();
        NeeProcedureInfoVo neeProcedureInfoVo = neeProcedureInfoMapper.selectVoById(demandId);
        if (neeProcedureInfoVo == null) {
            throw new RuntimeException("需求信息不存在");
        }
        Long applyUserId = neeProcedureInfoVo.getUserId();
        if (!applyUserId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("非需求提起人");
        }
        NeeDataSet neeDataSet = neeDataSetMapper.selectOne(new LambdaQueryWrapper<NeeDataSet>()
            .eq(NeeDataSet::getDemandId, neeDataSetVo.getDemandId())
            .eq(NeeDataSet::getFileClass, neeDataSetVo.getFileClass())
            .eq(NeeDataSet::getUseFlag, 1L)
            .last("limit 1")
        );
        if (neeDataSet != null) {
            NeeDataSet update = new NeeDataSet();
            update.setId(neeDataSet.getId());
            update.setUseFlag(0L);
            update.setUpdateBy(LoginHelper.getUsername());
            update.setUploadTime(new Date());
            neeDataSetMapper.updateById(update);
        }

        NeeDataSet applyUpdate = new NeeDataSet();
        applyUpdate.setId(neeDataSetVo.getId());
        applyUpdate.setUseFlag(1L);
        applyUpdate.setUpdateBy(LoginHelper.getUsername());
        applyUpdate.setUploadTime(new Date());
        neeDataSetMapper.updateById(applyUpdate);

        return neeProcedureInfoMapper.updateById(new NeeProcedureInfo().setId(neeDataSetVo.getDemandId())
            .setStandardOssVersion(neeDataSetVo.getVersion())
            .setStandardSetId(neeDataSetVo.getOssId())
            .setStandardSetName(neeDataSetVo.getFileName())
            .setStandardSetUrl(neeDataSetVo.getOssUrl())
        )>0;
    }

    private Long getLastVersion(Long competitionId, Long dataType) {
        NeeDataSet neeDataSet = neeDataSetMapper.selectOne(new LambdaQueryWrapper<NeeDataSet>()
            .eq(NeeDataSet::getDemandId, competitionId)
            .eq(NeeDataSet::getFileClass, dataType)
            .orderByDesc(NeeDataSet::getVersion)
            .last("limit 1")
        );
        return neeDataSet == null?0L:neeDataSet.getVersion();
    }
}
