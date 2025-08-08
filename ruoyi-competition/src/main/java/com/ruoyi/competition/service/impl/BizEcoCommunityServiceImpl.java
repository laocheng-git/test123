package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCommentLike;
import com.ruoyi.competition.domain.BizCompetitionCollect;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.domain.bo.api.ApiCommentReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.CollectTypeEnum;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.EcoBizTypeEnum;
import com.ruoyi.competition.mapper.BizCommentLikeMapper;
import com.ruoyi.competition.mapper.BizCompetitionCollectMapper;
import com.ruoyi.competition.mapper.BizCompetitionInfoMapper;
import com.ruoyi.competition.mapper.BizEcoCommunityMapper;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizCommentLikeMapper bizCommentLikeMapper;
    private final BizCompetitionCollectMapper bizCompetitionCollectMapper;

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
        lqw.eq(bo.getParentId() != null, BizEcoCommunity::getParentId, bo.getParentId());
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

    @Override
    public TableDataInfo<ApiCommunityTreeVo> treeList(Long competitionId, PageQuery pageQuery) {
        TableDataInfo<ApiCommunityTreeVo> resultTableDataInfo = new TableDataInfo<>();

        BizEcoCommunityBo bo = new BizEcoCommunityBo();
        bo.setCompetitionId(competitionId);
        bo.setLevelNum(1L);
        LambdaQueryWrapper<BizEcoCommunity> lqw = buildQueryWrapper(bo);
        Page<BizEcoCommunityVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        TableDataInfo<BizEcoCommunityVo> build = TableDataInfo.build(result);
        resultTableDataInfo.setTotal(build.getTotal());
        resultTableDataInfo.setCode(build.getCode());
        resultTableDataInfo.setMsg(build.getMsg());
        List<BizEcoCommunityVo> rows = build.getRows();
        List<ApiCommunityTreeVo> treeList = rows.stream().map(vo -> {
            ApiCommunityTreeVo treeVo = new ApiCommunityTreeVo();
            BeanUtil.copyProperties(vo, treeVo);
            treeVo.setChildrenList(baseMapper.selectVoList(new LambdaQueryWrapper<BizEcoCommunity>().eq(BizEcoCommunity::getParentId, vo.getId())));
            return treeVo;
        }).collect(Collectors.toList());
        resultTableDataInfo.setRows(treeList);
        return resultTableDataInfo;
    }

    @Override
    public Boolean addComment(ApiCommentReqBo.AddCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        Long parentId = bo.getParentId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        if (bo.getParentId()!=null) {
            BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(bo.getParentId());
            if (bizEcoCommunityVo == null) {
                throw new RuntimeException("评论信息不存在");
            }

            if (bizEcoCommunityVo.getLevelNum() == 2L) {
                throw new RuntimeException("暂不支持二级信息评论");
            }
        }

        BizEcoCommunityBo addBo = new BizEcoCommunityBo();
        addBo.setCommentContent(bo.getContent());
        addBo.setCompetitionId(competitionId);

        BizEcoCommunity add = BeanUtil.toBean(addBo, BizEcoCommunity.class);
        add.setParentId(parentId);
        add.setLevelNum(parentId == null? 1L:2L);
        add.setCommentTime(new Date());
        add.setCommentUserId(LoginHelper.getUserId());
        add.setLikeNum(0L);
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        return baseMapper.insert(add)>0;
    }

    @Override
    public Boolean collectComment(ApiCommentReqBo.CollectCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(bo.getId());
        if (bizEcoCommunityVo == null) {
            throw new RuntimeException("评论信息不存在");
        }

        BizCompetitionCollect add = new BizCompetitionCollect();
        add.setBizId(bo.getId());
        add.setBizType(CollectTypeEnum.COMMENT.getCode());
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        return bizCompetitionCollectMapper.insert(add)>0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean likeComment(ApiCommentReqBo.LikeCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoMapper.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(bo.getId());
        if (bizEcoCommunityVo == null) {
            throw new RuntimeException("评论信息不存在");
        }

        BizCommentLike add = new BizCommentLike();
        add.setBizId(competitionId);
        add.setBizType(EcoBizTypeEnum.COMPETITION.getCode());
        add.setCommentId(bo.getId());
        add.setCreateBy(LoginHelper.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        int insertResult = bizCommentLikeMapper.insert(add);

        BizEcoCommunity bizEcoCommunity = new BizEcoCommunity();
        bizEcoCommunity.setId(bizEcoCommunityVo.getId());
        bizEcoCommunity.setLikeNum(bizEcoCommunityVo.getLikeNum()+1);
        bizEcoCommunity.setUpdateTime(new Date());
        bizEcoCommunity.setUpdateBy(LoginHelper.getUsername());
        baseMapper.updateById(bizEcoCommunity);

        return insertResult>0;
    }

    @Override
    public Boolean cancelCollectComment(ApiCommentReqBo.CollectCommentBo bo) {
        BizCompetitionCollectVo bizCommentCollectVo = bizCompetitionCollectMapper.selectVoById(bo.getId());
        if (bizCommentCollectVo == null) {
            throw new RuntimeException("收藏信息不存在");
        }

        BizCompetitionCollect delete = new BizCompetitionCollect();
        delete.setId(bo.getId());
        delete.setDelFlag(DelFlagEnum.DELETED.getCode());
        delete.setUpdateTime(new Date());
        delete.setUpdateBy(LoginHelper.getUsername());
        return bizCompetitionCollectMapper.updateById(delete)>0;
    }

    @Override
    public Boolean cancelLikeComment(ApiCommentReqBo.LikeCommentBo bo) {

        BizCommentLikeVo bizCommentLikeVo = bizCommentLikeMapper.selectVoById(bo.getId());
        if (bizCommentLikeVo == null) {
            throw new RuntimeException("点赞信息不存在");
        }

        BizCommentLike delete = new BizCommentLike();
        delete.setId(bo.getId());
        delete.setDelFlag(DelFlagEnum.DELETED.getCode());
        delete.setUpdateTime(new Date());
        delete.setUpdateBy(LoginHelper.getUsername());
        return bizCommentLikeMapper.updateById(delete)>0;
    }
}
