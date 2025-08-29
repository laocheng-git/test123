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
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationItemBo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationItemVo;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluationItem;
import com.ruoyi.competition.mapper.BizModelFeedbackEvaluationItemMapper;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationItemService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 模型反馈评价明细Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-27
 */
@RequiredArgsConstructor
@Service
public class BizModelFeedbackEvaluationItemServiceImpl implements IBizModelFeedbackEvaluationItemService {

    private final BizModelFeedbackEvaluationItemMapper baseMapper;

    /**
     * 查询模型反馈评价明细
     */
    @Override
    public BizModelFeedbackEvaluationItemVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型反馈评价明细列表
     */
    @Override
    public TableDataInfo<BizModelFeedbackEvaluationItemVo> queryPageList(BizModelFeedbackEvaluationItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizModelFeedbackEvaluationItem> lqw = buildQueryWrapper(bo);
        Page<BizModelFeedbackEvaluationItemVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型反馈评价明细列表
     */
    @Override
    public List<BizModelFeedbackEvaluationItemVo> queryList(BizModelFeedbackEvaluationItemBo bo) {
        LambdaQueryWrapper<BizModelFeedbackEvaluationItem> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizModelFeedbackEvaluationItem> buildQueryWrapper(BizModelFeedbackEvaluationItemBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizModelFeedbackEvaluationItem> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getEvaluationId() != null, BizModelFeedbackEvaluationItem::getEvaluationId, bo.getEvaluationId());
        lqw.eq(bo.getNodeId() != null, BizModelFeedbackEvaluationItem::getNodeId, bo.getNodeId());
        lqw.like(StringUtils.isNotBlank(bo.getNodeName()), BizModelFeedbackEvaluationItem::getNodeName, bo.getNodeName());
        lqw.eq(bo.getNodeLevel() != null, BizModelFeedbackEvaluationItem::getNodeLevel, bo.getNodeLevel());
        lqw.eq(bo.getParentNodeId() != null, BizModelFeedbackEvaluationItem::getParentNodeId, bo.getParentNodeId());
        lqw.like(bo.getParentNodeName() != null, BizModelFeedbackEvaluationItem::getParentNodeName, bo.getParentNodeName());
        lqw.eq(bo.getSystemScore() != null, BizModelFeedbackEvaluationItem::getSystemScore, bo.getSystemScore());
        lqw.eq(bo.getCheckScore() != null, BizModelFeedbackEvaluationItem::getCheckScore, bo.getCheckScore());
        lqw.eq(bo.getSystemId() != null, BizModelFeedbackEvaluationItem::getSystemId, bo.getSystemId());
        return lqw;
    }

    /**
     * 新增模型反馈评价明细
     */
    @Override
    public Boolean insertByBo(BizModelFeedbackEvaluationItemBo bo) {
        BizModelFeedbackEvaluationItem add = BeanUtil.toBean(bo, BizModelFeedbackEvaluationItem.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型反馈评价明细
     */
    @Override
    public Boolean updateByBo(BizModelFeedbackEvaluationItemBo bo) {
        BizModelFeedbackEvaluationItem update = BeanUtil.toBean(bo, BizModelFeedbackEvaluationItem.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizModelFeedbackEvaluationItem entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型反馈评价明细
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public void saveBatch(List<BizModelFeedbackEvaluationItem> addItemList) {
        baseMapper.insertBatch(addItemList);
    }

    @Override
    public void deleteByEvaluationId(Long evaluationId) {
        baseMapper.delete(new LambdaQueryWrapper<BizModelFeedbackEvaluationItem>().eq(BizModelFeedbackEvaluationItem::getEvaluationId, evaluationId));
    }
}
