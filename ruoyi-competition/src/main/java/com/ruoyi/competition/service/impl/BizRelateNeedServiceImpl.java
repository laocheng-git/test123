package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizRelateNeedBo;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.domain.BizRelateNeed;
import com.ruoyi.competition.mapper.BizRelateNeedMapper;
import com.ruoyi.competition.service.IBizRelateNeedService;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 赛事关联需求Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@RequiredArgsConstructor
@Service
public class BizRelateNeedServiceImpl implements IBizRelateNeedService {

    private final BizRelateNeedMapper baseMapper;

    /**
     * 查询赛事关联需求
     */
    @Override
    public BizRelateNeedVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事关联需求列表
     */
    @Override
    public TableDataInfo<BizRelateNeedVo> queryPageList(BizRelateNeedBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizRelateNeed> lqw = buildQueryWrapper(bo);
        Page<BizRelateNeedVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事关联需求列表
     */
    @Override
    public List<BizRelateNeedVo> queryList(BizRelateNeedBo bo) {
        LambdaQueryWrapper<BizRelateNeed> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizRelateNeed> buildQueryWrapper(BizRelateNeedBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizRelateNeed> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), BizRelateNeed::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getBelongField()), BizRelateNeed::getBelongField, bo.getBelongField());
        lqw.eq(StringUtils.isNotBlank(bo.getTechnicalClass()), BizRelateNeed::getTechnicalClass, bo.getTechnicalClass());
        lqw.eq(StringUtils.isNotBlank(bo.getKeyWords()), BizRelateNeed::getKeyWords, bo.getKeyWords());
        lqw.eq(StringUtils.isNotBlank(bo.getMindFileUrl()), BizRelateNeed::getMindFileUrl, bo.getMindFileUrl());
        lqw.eq(StringUtils.isNotBlank(bo.getFiles()), BizRelateNeed::getFiles, bo.getFiles());
        lqw.eq(StringUtils.isNotBlank(bo.getNeedDesc()), BizRelateNeed::getNeedDesc, bo.getNeedDesc());
        return lqw;
    }

    /**
     * 新增赛事关联需求
     */
    @Override
    public Boolean insertByBo(BizRelateNeedBo bo) {
        BizRelateNeed add = BeanUtil.toBean(bo, BizRelateNeed.class);
        validEntityBeforeSave(add);

        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事关联需求
     */
    @Override
    public Boolean updateByBo(BizRelateNeedBo bo) {
        BizRelateNeed update = BeanUtil.toBean(bo, BizRelateNeed.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizRelateNeed entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事关联需求
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
