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
import com.ruoyi.competition.domain.bo.BizDeptBo;
import com.ruoyi.competition.domain.vo.BizDeptVo;
import com.ruoyi.competition.domain.BizDept;
import com.ruoyi.competition.mapper.BizDeptMapper;
import com.ruoyi.competition.service.IBizDeptService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 部门信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@RequiredArgsConstructor
@Service
public class BizDeptServiceImpl implements IBizDeptService {

    private final BizDeptMapper baseMapper;

    /**
     * 查询部门信息
     */
    @Override
    public BizDeptVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询部门信息列表
     */
    @Override
    public TableDataInfo<BizDeptVo> queryPageList(BizDeptBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizDept> lqw = buildQueryWrapper(bo);
        Page<BizDeptVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询部门信息列表
     */
    @Override
    public List<BizDeptVo> queryList(BizDeptBo bo) {
        LambdaQueryWrapper<BizDept> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizDept> buildQueryWrapper(BizDeptBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizDept> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUnitId() != null, BizDept::getUnitId, bo.getUnitId());
        lqw.like(StringUtils.isNotBlank(bo.getDeptName()), BizDept::getDeptName, bo.getDeptName());
        lqw.like(StringUtils.isNotBlank(bo.getUnitName()), BizDept::getUnitName, bo.getUnitName());
        return lqw;
    }

    /**
     * 新增部门信息
     */
    @Override
    public Boolean insertByBo(BizDeptBo bo) {
        BizDept add = BeanUtil.toBean(bo, BizDept.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改部门信息
     */
    @Override
    public Boolean updateByBo(BizDeptBo bo) {
        BizDept update = BeanUtil.toBean(bo, BizDept.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizDept entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除部门信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizDeptVo> queryByUnit(Long unitId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizDept>()
            .eq(unitId!=null,BizDept::getUnitId, unitId));
    }
}
