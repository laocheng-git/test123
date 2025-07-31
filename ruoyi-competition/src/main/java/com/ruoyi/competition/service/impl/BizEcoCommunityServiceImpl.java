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
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.mapper.BizEcoCommunityMapper;
import com.ruoyi.competition.service.IBizEcoCommunityService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 生态社区Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizEcoCommunityServiceImpl implements IBizEcoCommunityService {

    private final BizEcoCommunityMapper baseMapper;

    /**
     * 查询生态社区
     */
    @Override
    public BizEcoCommunityVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询生态社区列表
     */
    @Override
    public TableDataInfo<BizEcoCommunityVo> queryPageList(BizEcoCommunityBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizEcoCommunity> lqw = buildQueryWrapper(bo);
        Page<BizEcoCommunityVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询生态社区列表
     */
    @Override
    public List<BizEcoCommunityVo> queryList(BizEcoCommunityBo bo) {
        LambdaQueryWrapper<BizEcoCommunity> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizEcoCommunity> buildQueryWrapper(BizEcoCommunityBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizEcoCommunity> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizEcoCommunity::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getCommentUserId() != null, BizEcoCommunity::getCommentUserId, bo.getCommentUserId());
        lqw.eq(bo.getCommentTime() != null, BizEcoCommunity::getCommentTime, bo.getCommentTime());
        lqw.eq(StringUtils.isNotBlank(bo.getCommentContent()), BizEcoCommunity::getCommentContent, bo.getCommentContent());
        lqw.eq(bo.getLikeNum() != null, BizEcoCommunity::getLikeNum, bo.getLikeNum());
        lqw.eq(bo.getRelCommentId() != null, BizEcoCommunity::getRelCommentId, bo.getRelCommentId());
        return lqw;
    }

    /**
     * 新增生态社区
     */
    @Override
    public Boolean insertByBo(BizEcoCommunityBo bo) {
        BizEcoCommunity add = BeanUtil.toBean(bo, BizEcoCommunity.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改生态社区
     */
    @Override
    public Boolean updateByBo(BizEcoCommunityBo bo) {
        BizEcoCommunity update = BeanUtil.toBean(bo, BizEcoCommunity.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizEcoCommunity entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除生态社区
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
