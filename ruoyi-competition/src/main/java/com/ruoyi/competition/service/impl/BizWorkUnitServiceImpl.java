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
import com.ruoyi.competition.domain.bo.BizWorkUnitBo;
import com.ruoyi.competition.domain.vo.BizWorkUnitVo;
import com.ruoyi.competition.domain.BizWorkUnit;
import com.ruoyi.competition.mapper.BizWorkUnitMapper;
import com.ruoyi.competition.service.IBizWorkUnitService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 单位信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@RequiredArgsConstructor
@Service
public class BizWorkUnitServiceImpl implements IBizWorkUnitService {

    private final BizWorkUnitMapper baseMapper;

    /**
     * 查询单位信息
     */
    @Override
    public BizWorkUnitVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询单位信息列表
     */
    @Override
    public TableDataInfo<BizWorkUnitVo> queryPageList(BizWorkUnitBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizWorkUnit> lqw = buildQueryWrapper(bo);
        Page<BizWorkUnitVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询单位信息列表
     */
    @Override
    public List<BizWorkUnitVo> queryList(BizWorkUnitBo bo) {
        LambdaQueryWrapper<BizWorkUnit> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizWorkUnit> buildQueryWrapper(BizWorkUnitBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizWorkUnit> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getUnitName()), BizWorkUnit::getUnitName, bo.getUnitName());
        lqw.eq(bo.getLocation() != null, BizWorkUnit::getLocation, bo.getLocation());
        return lqw;
    }

    /**
     * 新增单位信息
     */
    @Override
    public Boolean insertByBo(BizWorkUnitBo bo) {
        BizWorkUnit add = BeanUtil.toBean(bo, BizWorkUnit.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改单位信息
     */
    @Override
    public Boolean updateByBo(BizWorkUnitBo bo) {
        BizWorkUnit update = BeanUtil.toBean(bo, BizWorkUnit.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizWorkUnit entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除单位信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizWorkUnitVo> queryByLocation(Long locationVal) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizWorkUnit>()
            .eq(locationVal!=null,BizWorkUnit::getLocation, locationVal));
    }
}
