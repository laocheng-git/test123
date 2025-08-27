package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizIndicatorSystemItem;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemItemBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.mapper.BizIndicatorSystemItemMapper;
import com.ruoyi.competition.service.IBizIndicatorSystemItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 指标体系明细Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@RequiredArgsConstructor
@Service
public class BizIndicatorSystemItemServiceImpl implements IBizIndicatorSystemItemService {

    private final BizIndicatorSystemItemMapper baseMapper;

    /**
     * 查询指标体系明细
     */
    @Override
    public BizIndicatorSystemItemVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询指标体系明细列表
     */
    @Override
    public TableDataInfo<BizIndicatorSystemItemVo> queryPageList(BizIndicatorSystemItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizIndicatorSystemItem> lqw = buildQueryWrapper(bo);
        Page<BizIndicatorSystemItemVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询指标体系明细列表
     */
    @Override
    public List<BizIndicatorSystemItemVo> queryList(BizIndicatorSystemItemBo bo) {
        LambdaQueryWrapper<BizIndicatorSystemItem> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizIndicatorSystemItem> buildQueryWrapper(BizIndicatorSystemItemBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizIndicatorSystemItem> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getSystemId() != null, BizIndicatorSystemItem::getSystemId, bo.getSystemId());
        lqw.like(StringUtils.isNotBlank(bo.getNodeName()), BizIndicatorSystemItem::getNodeName, bo.getNodeName());
        lqw.eq(bo.getNodeLevel() != null, BizIndicatorSystemItem::getNodeLevel, bo.getNodeLevel());
        lqw.eq(bo.getNodeParent() != null, BizIndicatorSystemItem::getNodeParent, bo.getNodeParent());
        lqw.eq(bo.getIndicatorWeight() != null, BizIndicatorSystemItem::getIndicatorWeight, bo.getIndicatorWeight());
        lqw.eq(bo.getCalcMethod() != null, BizIndicatorSystemItem::getCalcMethod, bo.getCalcMethod());
        lqw.eq(bo.getOperatorId() != null, BizIndicatorSystemItem::getOperatorId, bo.getOperatorId());
        return lqw;
    }

    /**
     * 新增指标体系明细
     */
    @Override
    public Boolean insertByBo(BizIndicatorSystemItemBo bo) {
        BizIndicatorSystemItem add = BeanUtil.toBean(bo, BizIndicatorSystemItem.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改指标体系明细
     */
    @Override
    public Boolean updateByBo(BizIndicatorSystemItemBo bo) {
        BizIndicatorSystemItem update = BeanUtil.toBean(bo, BizIndicatorSystemItem.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizIndicatorSystemItem entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除指标体系明细
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizIndicatorSystemItemVo> queryListBySystemId(Long systemId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>()
            .eq(BizIndicatorSystemItem::getSystemId, systemId));
    }
}
