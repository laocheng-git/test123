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
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.mapper.BizCompetitionDatasetInfoMapper;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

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
        return lqw;
    }

    /**
     * 新增赛事数据集维护
     */
    @Override
    public Boolean insertByBo(BizCompetitionDatasetInfoBo bo) {
        BizCompetitionDatasetInfo add = BeanUtil.toBean(bo, BizCompetitionDatasetInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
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
}
