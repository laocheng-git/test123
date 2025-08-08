package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCommentLike;
import com.ruoyi.competition.domain.bo.BizCommentLikeBo;
import com.ruoyi.competition.domain.vo.BizCommentLikeVo;
import com.ruoyi.competition.mapper.BizCommentLikeMapper;
import com.ruoyi.competition.service.IBizCommentLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 评论点赞Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCommentLikeServiceImpl implements IBizCommentLikeService {

    private final BizCommentLikeMapper baseMapper;

    /**
     * 查询评论点赞
     */
    @Override
    public BizCommentLikeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询评论点赞列表
     */
    @Override
    public TableDataInfo<BizCommentLikeVo> queryPageList(BizCommentLikeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCommentLike> lqw = buildQueryWrapper(bo);
        Page<BizCommentLikeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询评论点赞列表
     */
    @Override
    public List<BizCommentLikeVo> queryList(BizCommentLikeBo bo) {
        LambdaQueryWrapper<BizCommentLike> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCommentLike> buildQueryWrapper(BizCommentLikeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCommentLike> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getBizId() != null, BizCommentLike::getBizId, bo.getBizId());
        lqw.eq(bo.getCommentId() != null, BizCommentLike::getCommentId, bo.getCommentId());
        lqw.eq(bo.getBizType()!= null, BizCommentLike::getBizType, bo.getBizType());
        return lqw;
    }

    /**
     * 新增评论点赞
     */
    @Override
    public Boolean insertByBo(BizCommentLikeBo bo) {
        BizCommentLike add = BeanUtil.toBean(bo, BizCommentLike.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改评论点赞
     */
    @Override
    public Boolean updateByBo(BizCommentLikeBo bo) {
        BizCommentLike update = BeanUtil.toBean(bo, BizCommentLike.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCommentLike entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除评论点赞
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
