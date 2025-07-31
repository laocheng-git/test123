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
import com.ruoyi.competition.domain.bo.BizCompetitionCollectBo;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.BizCompetitionCollect;
import com.ruoyi.competition.mapper.BizCompetitionCollectMapper;
import com.ruoyi.competition.service.IBizCompetitionCollectService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 赛事收藏Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionCollectServiceImpl implements IBizCompetitionCollectService {

    private final BizCompetitionCollectMapper baseMapper;

    /**
     * 查询赛事收藏
     */
    @Override
    public BizCompetitionCollectVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事收藏列表
     */
    @Override
    public TableDataInfo<BizCompetitionCollectVo> queryPageList(BizCompetitionCollectBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionCollect> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionCollectVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事收藏列表
     */
    @Override
    public List<BizCompetitionCollectVo> queryList(BizCompetitionCollectBo bo) {
        LambdaQueryWrapper<BizCompetitionCollect> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionCollect> buildQueryWrapper(BizCompetitionCollectBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionCollect> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionCollect::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getCommentId() != null, BizCompetitionCollect::getCommentId, bo.getCommentId());
        return lqw;
    }

    /**
     * 新增赛事收藏
     */
    @Override
    public Boolean insertByBo(BizCompetitionCollectBo bo) {
        BizCompetitionCollect add = BeanUtil.toBean(bo, BizCompetitionCollect.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事收藏
     */
    @Override
    public Boolean updateByBo(BizCompetitionCollectBo bo) {
        BizCompetitionCollect update = BeanUtil.toBean(bo, BizCompetitionCollect.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionCollect entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事收藏
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
