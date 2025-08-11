package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.DatasetFileTypeEnum;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.mapper.SysOssMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
        Map<String, Object> params = bo.getParams();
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
        BizCompetitionDatasetInfo add = BeanUtil.toBean(bo, BizCompetitionDatasetInfo.class);
        validEntityBeforeSave(add);

        Long ossId = add.getOssId();
        SysOssVo sysOssVo = sysOssMapper.selectVoById(ossId);

        Long lastVersion = this.getLastVersion(bo.getCompetitionId());
        add.setCompetitionId(add.getId())
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setFileName(sysOssVo.getOriginalName())
            .setFileType(DatasetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix()))
            .setUploadTime(new Date())
            .setVersion(lastVersion+1)
            .setRemark(bo.getRemark())
            .setUseFlag(CommonYesOrNoEnum.NO.getCode())
            .setOssId(ossId)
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

    private Long getLastVersion(Long competitionId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId)
            .orderByDesc(BizCompetitionDatasetInfo::getVersion)
            .last("limit 1")
        ).getVersion();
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

    @Override
    public TableDataInfo<BizCompetitionDatasetVo> queryDatasetPageList(BizCompetitionInfoBo bo, PageQuery pageQuery) {
        return null;
    }

    @Override
    public Long queryLastUseVersion(Long competitionId, Long bizType) {
        List<BizCompetitionDatasetInfoVo> bizCompetitionDatasetInfoVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
            .eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId)
            .eq(BizCompetitionDatasetInfo::getDataType, bizType)
            .eq(BizCompetitionDatasetInfo::getUseFlag, CommonYesOrNoEnum.YES.getCode())
        );
        if (CollectionUtil.isNotEmpty(bizCompetitionDatasetInfoVos)) {
            return bizCompetitionDatasetInfoVos.get(0).getVersion();
        }
        return null;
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
        return baseMapper.updateById(applyUpdate)>0;
    }
}
