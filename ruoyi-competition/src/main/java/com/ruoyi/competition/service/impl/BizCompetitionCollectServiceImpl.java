package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.competition.domain.BizCompetitionCollect;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.domain.bo.BizCompetitionCollectBo;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.enums.CollectTypeEnum;
import com.ruoyi.competition.mapper.BizCompetitionCollectMapper;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.mapper.BizEcoCommunityMapper;
import com.ruoyi.competition.service.IBizCompetitionCollectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 赛事收藏Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizCompetitionCollectServiceImpl implements IBizCompetitionCollectService {

    private final BizCompetitionCollectMapper baseMapper;
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizEcoCommunityMapper bizEcoCommunityMapper;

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
        lqw.eq(bo.getBizType() != null, BizCompetitionCollect::getBizType, bo.getBizType());
        lqw.eq(bo.getBizId() != null, BizCompetitionCollect::getBizId, bo.getBizId());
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

    @Override
    public List<BizCompetitionInfoVo> myCollectCompetitionList(Long bizType) {
        List<BizCompetitionCollectVo> bizCompetitionCollectVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionCollect>()
            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMPETITION.getCode())
            .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId()));
        if (CollectionUtil.isEmpty(bizCompetitionCollectVos)) {
            log.info("用户没有收藏赛事");
            return Collections.emptyList();
        }
       /* List<Long> collect = bizCompetitionCollectVos.stream().map(BizCompetitionCollectVo::getBizId).collect(Collectors.toList());
        return bizCompetitionInfoMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getId, collect)
            .orderByDesc(BizCompetitionInfo::getCreateTime)
        );*/
        return bizCompetitionCollectVos.stream().map(item-> {
            String bizContentJson = item.getBizContentJson();
            return JsonUtils.parseObject(bizContentJson, BizCompetitionInfoVo.class);
        }).collect(Collectors.toList());
    }

    @Override
    public List<BizEcoCommunityVo> myCollectCommentList(Long bizType) {
        List<BizCompetitionCollectVo> bizCompetitionCollectVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionCollect>()
            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode())
            .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId()));
        if (CollectionUtil.isEmpty(bizCompetitionCollectVos)) {
            log.info("用户没有收藏评论");
            return Collections.emptyList();
        }
        List<Long> collect = bizCompetitionCollectVos.stream().map(BizCompetitionCollectVo::getBizId).collect(Collectors.toList());
        return bizEcoCommunityMapper.selectVoList(new LambdaQueryWrapper<BizEcoCommunity>()
            .in(BizEcoCommunity::getId, collect)
            .orderByDesc(BizEcoCommunity::getCreateTime)
        );
    }
}
