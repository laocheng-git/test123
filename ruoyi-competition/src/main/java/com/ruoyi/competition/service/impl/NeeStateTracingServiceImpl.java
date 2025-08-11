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
import com.ruoyi.competition.domain.bo.NeeStateTracingBo;
import com.ruoyi.competition.domain.vo.NeeStateTracingVo;
import com.ruoyi.competition.domain.NeeStateTracing;
import com.ruoyi.competition.mapper.NeeStateTracingMapper;
import com.ruoyi.competition.service.INeeStateTracingService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求状态追踪Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class NeeStateTracingServiceImpl implements INeeStateTracingService {

    private final NeeStateTracingMapper baseMapper;

    /**
     * 查询需求状态追踪
     */
    @Override
    public NeeStateTracingVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求状态追踪列表
     */
    @Override
    public TableDataInfo<NeeStateTracingVo> queryPageList(NeeStateTracingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeStateTracing> lqw = buildQueryWrapper(bo);
        Page<NeeStateTracingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求状态追踪列表
     */
    @Override
    public List<NeeStateTracingVo> queryList(NeeStateTracingBo bo) {
        LambdaQueryWrapper<NeeStateTracing> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeStateTracing> buildQueryWrapper(NeeStateTracingBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeStateTracing> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeStateTracing::getDemandId, bo.getDemandId());
        lqw.eq(bo.getUserId() != null, NeeStateTracing::getUserId, bo.getUserId());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandState()), NeeStateTracing::getDemandState, bo.getDemandState());
        lqw.eq(StringUtils.isNotBlank(bo.getOperationalOpinion()), NeeStateTracing::getOperationalOpinion, bo.getOperationalOpinion());
        lqw.eq(StringUtils.isNotBlank(bo.getOperationalBy()), NeeStateTracing::getOperationalBy, bo.getOperationalBy());
        lqw.eq(bo.getOperationalDatetime() != null, NeeStateTracing::getOperationalDatetime, bo.getOperationalDatetime());
        return lqw;
    }

    /**
     * 新增需求状态追踪
     */
    @Override
    public Boolean insertByBo(NeeStateTracingBo bo) {
        NeeStateTracing add = BeanUtil.toBean(bo, NeeStateTracing.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求状态追踪
     */
    @Override
    public Boolean updateByBo(NeeStateTracingBo bo) {
        NeeStateTracing update = BeanUtil.toBean(bo, NeeStateTracing.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeStateTracing entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求状态追踪
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
