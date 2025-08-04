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
import com.ruoyi.competition.domain.bo.BizCompetitionStandardsetInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionStandardsetInfoVo;
import com.ruoyi.competition.domain.BizCompetitionStandardsetInfo;
import com.ruoyi.competition.mapper.BizCompetitionStandardsetInfoMapper;
import com.ruoyi.competition.service.IBizCompetitionStandardsetInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 赛事标准集维护Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionStandardsetInfoServiceImpl implements IBizCompetitionStandardsetInfoService {

    private final BizCompetitionStandardsetInfoMapper baseMapper;

    /**
     * 查询赛事标准集维护
     */
    @Override
    public BizCompetitionStandardsetInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事标准集维护列表
     */
    @Override
    public TableDataInfo<BizCompetitionStandardsetInfoVo> queryPageList(BizCompetitionStandardsetInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionStandardsetInfo> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionStandardsetInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事标准集维护列表
     */
    @Override
    public List<BizCompetitionStandardsetInfoVo> queryList(BizCompetitionStandardsetInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionStandardsetInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionStandardsetInfo> buildQueryWrapper(BizCompetitionStandardsetInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionStandardsetInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionStandardsetInfo::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getUserId() != null, BizCompetitionStandardsetInfo::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), BizCompetitionStandardsetInfo::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getFileType()), BizCompetitionStandardsetInfo::getFileType, bo.getFileType());
        lqw.eq(bo.getUploadTime() != null, BizCompetitionStandardsetInfo::getUploadTime, bo.getUploadTime());
        lqw.eq(bo.getUseFlag() != null, BizCompetitionStandardsetInfo::getUseFlag, bo.getUseFlag());
        return lqw;
    }

    /**
     * 新增赛事标准集维护
     */
    @Override
    public Boolean insertByBo(BizCompetitionStandardsetInfoBo bo) {
        BizCompetitionStandardsetInfo add = BeanUtil.toBean(bo, BizCompetitionStandardsetInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事标准集维护
     */
    @Override
    public Boolean updateByBo(BizCompetitionStandardsetInfoBo bo) {
        BizCompetitionStandardsetInfo update = BeanUtil.toBean(bo, BizCompetitionStandardsetInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionStandardsetInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事标准集维护
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
