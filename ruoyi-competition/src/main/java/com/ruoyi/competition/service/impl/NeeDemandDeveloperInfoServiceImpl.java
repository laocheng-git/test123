package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.NeeDemandDeveloperInfo;
import com.ruoyi.competition.domain.bo.NeeDemandDeveloperInfoBo;
import com.ruoyi.competition.domain.vo.NeeDemandDeveloperInfoVo;
import com.ruoyi.competition.mapper.NeeDemandDeveloperInfoMapper;
import com.ruoyi.competition.service.INeeDemandDeveloperInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 需求开发者信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@RequiredArgsConstructor
@Service
public class NeeDemandDeveloperInfoServiceImpl implements INeeDemandDeveloperInfoService {

    private final NeeDemandDeveloperInfoMapper baseMapper;

    /**
     * 查询需求开发者信息
     */
    @Override
    public NeeDemandDeveloperInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求开发者信息列表
     */
    @Override
    public TableDataInfo<NeeDemandDeveloperInfoVo> queryPageList(NeeDemandDeveloperInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeDemandDeveloperInfo> lqw = buildQueryWrapper(bo);
        Page<NeeDemandDeveloperInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求开发者信息列表
     */
    @Override
    public List<NeeDemandDeveloperInfoVo> queryList(NeeDemandDeveloperInfoBo bo) {
        LambdaQueryWrapper<NeeDemandDeveloperInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeDemandDeveloperInfo> buildQueryWrapper(NeeDemandDeveloperInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeDemandDeveloperInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getDevelopName()), NeeDemandDeveloperInfo::getDevelopName, bo.getDevelopName());
        lqw.eq(StringUtils.isNotBlank(bo.getDevelopUnit()), NeeDemandDeveloperInfo::getDevelopUnit, bo.getDevelopUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getDevelopDepartment()), NeeDemandDeveloperInfo::getDevelopDepartment, bo.getDevelopDepartment());
        lqw.eq(StringUtils.isNotBlank(bo.getAbilityEvaluation()), NeeDemandDeveloperInfo::getAbilityEvaluation, bo.getAbilityEvaluation());
        lqw.eq(StringUtils.isNotBlank(bo.getContactInformation()), NeeDemandDeveloperInfo::getContactInformation, bo.getContactInformation());
        return lqw;
    }

    /**
     * 新增需求开发者信息
     */
    @Override
    public Boolean insertByBo(NeeDemandDeveloperInfoBo bo) {
        NeeDemandDeveloperInfo add = BeanUtil.toBean(bo, NeeDemandDeveloperInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求开发者信息
     */
    @Override
    public Boolean updateByBo(NeeDemandDeveloperInfoBo bo) {
        NeeDemandDeveloperInfo update = BeanUtil.toBean(bo, NeeDemandDeveloperInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeDemandDeveloperInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求开发者信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
