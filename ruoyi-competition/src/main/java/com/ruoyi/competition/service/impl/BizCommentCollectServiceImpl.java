package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.BizCompetitionCollect;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.mapper.BizEcoCommunityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizCommentCollectBo;
import com.ruoyi.competition.domain.vo.BizCommentCollectVo;
import com.ruoyi.competition.domain.BizCommentCollect;
import com.ruoyi.competition.mapper.BizCommentCollectMapper;
import com.ruoyi.competition.service.IBizCommentCollectService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 评论收藏Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizCommentCollectServiceImpl implements IBizCommentCollectService {

    private final BizCommentCollectMapper baseMapper;
    private final BizEcoCommunityMapper bizEcoCommunityMapper;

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

    @Override
    public List<BizEcoCommunityVo> myCollectCommentList() {
        List<BizCommentCollectVo> collectVoList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCommentCollect>().eq(BizCommentCollect::getUserId, LoginHelper.getUserId()));
        if (CollectionUtil.isEmpty(collectVoList)) {
            log.info("用户没有评论");
            return Collections.emptyList();
        }
        List<Long> collect = collectVoList.stream().map(BizCommentCollectVo::getCommentId).collect(Collectors.toList());
        return bizEcoCommunityMapper.selectVoList(new LambdaQueryWrapper<BizEcoCommunity>()
            .in(BizEcoCommunity::getId, collect)
            .orderByDesc(BizEcoCommunity::getCreateTime)
        );
    }
}
