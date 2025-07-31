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
import com.ruoyi.competition.domain.bo.BizCommentCollectBo;
import com.ruoyi.competition.domain.vo.BizCommentCollectVo;
import com.ruoyi.competition.domain.BizCommentCollect;
import com.ruoyi.competition.mapper.BizCommentCollectMapper;
import com.ruoyi.competition.service.IBizCommentCollectService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 评论收藏Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCommentCollectServiceImpl implements IBizCommentCollectService {

    private final BizCommentCollectMapper baseMapper;

    /**
     * 查询评论收藏
     */
    @Override
    public BizCommentCollectVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询评论收藏列表
     */
    @Override
    public TableDataInfo<BizCommentCollectVo> queryPageList(BizCommentCollectBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCommentCollect> lqw = buildQueryWrapper(bo);
        Page<BizCommentCollectVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询评论收藏列表
     */
    @Override
    public List<BizCommentCollectVo> queryList(BizCommentCollectBo bo) {
        LambdaQueryWrapper<BizCommentCollect> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCommentCollect> buildQueryWrapper(BizCommentCollectBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCommentCollect> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCommentCollect::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getCommentId() != null, BizCommentCollect::getCommentId, bo.getCommentId());
        return lqw;
    }

    /**
     * 新增评论收藏
     */
    @Override
    public Boolean insertByBo(BizCommentCollectBo bo) {
        BizCommentCollect add = BeanUtil.toBean(bo, BizCommentCollect.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改评论收藏
     */
    @Override
    public Boolean updateByBo(BizCommentCollectBo bo) {
        BizCommentCollect update = BeanUtil.toBean(bo, BizCommentCollect.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCommentCollect entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除评论收藏
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
