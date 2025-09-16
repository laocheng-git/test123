package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.domain.bo.api.ApiCommentReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.CollectTypeEnum;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.EcoBizTypeEnum;
import com.ruoyi.competition.mapper.BizCommentLikeMapper;
import com.ruoyi.competition.mapper.BizCompetitionCollectMapper;
import com.ruoyi.competition.mapper.BizEcoCommunityMapper;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import com.ruoyi.competition.service.IProxyCompetitionApi;
import com.ruoyi.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * 生态社区Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizEcoCommunityServiceImpl implements IBizEcoCommunityService {

    private final BizEcoCommunityMapper baseMapper;
    private final SysUserRepository userRepository;
    private final BizCommentLikeMapper bizCommentLikeMapper;
    private final BizCompetitionCollectMapper bizCompetitionCollectMapper;
    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final IProxyCompetitionApi proxyCompetitionApi;
    private final CompetitionInfoRepository competitionInfoRepository;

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
        LambdaQueryWrapper<BizEcoCommunity> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getBizId() != null, BizEcoCommunity::getBizId, bo.getBizId());
        lqw.eq(bo.getBizType() != null, BizEcoCommunity::getBizType, bo.getBizType());
        lqw.eq(bo.getCommentUserId() != null, BizEcoCommunity::getCommentUserId, bo.getCommentUserId());
        lqw.eq(bo.getCommentTime() != null, BizEcoCommunity::getCommentTime, bo.getCommentTime());
        lqw.eq(StringUtils.isNotBlank(bo.getCommentContent()), BizEcoCommunity::getCommentContent, bo.getCommentContent());
        lqw.eq(bo.getLikeNum() != null, BizEcoCommunity::getLikeNum, bo.getLikeNum());
        lqw.eq(bo.getParentId() != null, BizEcoCommunity::getParentId, bo.getParentId());
        lqw.eq(bo.getLevelNum() != null, BizEcoCommunity::getLevelNum, bo.getLevelNum());

        lqw.orderByDesc(BizEcoCommunity::getCreateTime);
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
        bo.setBizId(competitionId);
        bo.setBizType(EcoBizTypeEnum.COMPETITION_COMMENT.getCode());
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
            String childCommentJson = vo.getChildCommentJson();
            if (StringUtils.isNotBlank(childCommentJson)) {
                List<BizEcoCommunityVo> childCommentList = JsonUtils.parseArray(childCommentJson, BizEcoCommunityVo.class);

                for (BizEcoCommunityVo bizEcoCommunityVo : childCommentList) {
                    BizCompetitionCollect competitionCollect = bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>()
                        .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
                        .eq(BizCompetitionCollect::getBizId, bizEcoCommunityVo.getId())
                        .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode())
                        .last("limit 1")
                    );
                    if (competitionCollect != null) {
                        bizEcoCommunityVo.setIsCollect(true);
                        bizEcoCommunityVo.setCollectId(competitionCollect.getId());
                    }

                    BizCommentLike competitionLike = bizCommentLikeMapper.selectOne(new LambdaQueryWrapper<BizCommentLike>().eq(BizCommentLike::getUserId, LoginHelper.getUserId())
                        .eq(BizCommentLike::getBizId, competitionId)
                        .eq(BizCommentLike::getCommentId, bizEcoCommunityVo.getId())
                        .eq(BizCommentLike::getBizType, EcoBizTypeEnum.COMPETITION_COMMENT.getCode()).last("limit 1")
                    );
                    if (competitionLike != null) {
                        bizEcoCommunityVo.setIsLike(true);
                        bizEcoCommunityVo.setLikeId(competitionLike.getId());
                    }
                    // 统计点赞条数
                    Long collectNum = bizCompetitionCollectMapper.selectCount(new LambdaQueryWrapper<BizCompetitionCollect>()
                            .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
                            .eq(BizCompetitionCollect::getBizId, bizEcoCommunityVo.getId())
                            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode())
                            );
                    // 统计收藏条数
                    Long likeNum = bizCommentLikeMapper.selectCount(new LambdaQueryWrapper<BizCommentLike>()
                        .eq(BizCommentLike::getBizId, competitionId)
                        .eq(BizCommentLike::getBizId, bizEcoCommunityVo.getId())
                        .eq(BizCommentLike::getBizType, EcoBizTypeEnum.COMPETITION_COMMENT.getCode())
                    );
                    bizEcoCommunityVo.setCollectNum(collectNum);
                    bizEcoCommunityVo.setLikeNum(likeNum);
                }
                treeVo.setChildrenList(childCommentList);
            }
            Long id = vo.getId();
            BizCompetitionCollect competitionCollect = bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>()
                            .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
                            .eq(BizCompetitionCollect::getBizId, id)
                            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode())
                            .last("limit 1")
            );
            if (competitionCollect != null) {
                treeVo.setIsCollect(true);
                treeVo.setCollectId(competitionCollect.getId());
            }

            BizCommentLike competitionLike = bizCommentLikeMapper.selectOne(new LambdaQueryWrapper<BizCommentLike>().eq(BizCommentLike::getUserId, LoginHelper.getUserId())
                        .eq(BizCommentLike::getBizId, competitionId)
                        .eq(BizCommentLike::getCommentId, id)
                .eq(BizCommentLike::getBizType, EcoBizTypeEnum.COMPETITION_COMMENT.getCode()).last("limit 1")
            );
            if (competitionLike != null) {
                treeVo.setIsLike(true);
                treeVo.setLikeId(competitionLike.getId());
            }
            treeVo.setCommentNum(vo.getChildCommentNum());
            return treeVo;
        }).collect(Collectors.toList());
        resultTableDataInfo.setRows(treeList);
        return resultTableDataInfo;
    }
    @Override
    public TableDataInfo<ApiCommunityTreeVo> demandTreeList(Long demandId) {
        TableDataInfo<ApiCommunityTreeVo> resultTableDataInfo = new TableDataInfo<>();
        BizEcoCommunityBo bo = new BizEcoCommunityBo();
        bo.setBizId(demandId);
        bo.setBizType(EcoBizTypeEnum.DEMAND.getCode());//需求
        bo.setLevelNum(1L);
        LambdaQueryWrapper<BizEcoCommunity> lqw = buildQueryWrapper(bo);
        List<BizEcoCommunityVo> result = baseMapper.selectVoList(lqw);
        TableDataInfo<BizEcoCommunityVo> build = TableDataInfo.build(result);
        resultTableDataInfo.setCode(build.getCode());
        resultTableDataInfo.setMsg(build.getMsg());
        List<ApiCommunityTreeVo> treeList = result.stream().map(vo -> {
            ApiCommunityTreeVo treeVo = new ApiCommunityTreeVo();
            BeanUtil.copyProperties(vo, treeVo);
            BizEcoCommunityBo bo1 = new BizEcoCommunityBo();
            bo1.setBizType(EcoBizTypeEnum.DEMAND.getCode());//需求
            bo1.setLevelNum(2L);
            bo1.setParentId(vo.getId());
            LambdaQueryWrapper<BizEcoCommunity> lqw1 = buildQueryWrapper(bo1);
            List<BizEcoCommunity> childCommentList = baseMapper.selectList(lqw1);
            List<BizEcoCommunityVo> childrenVoList = childCommentList.stream()
                .map(comment -> {
                    BizEcoCommunityVo vo1 = new BizEcoCommunityVo();
                    BeanUtils.copyProperties(comment, vo1);
                    return vo1;
                })
                .collect(Collectors.toList());
            treeVo.setChildrenList(childrenVoList);
            return treeVo;
        }).collect(Collectors.toList());
        resultTableDataInfo.setRows(treeList);
        return resultTableDataInfo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addComment(ApiCommentReqBo.AddCommentBo bo) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        // 异步处理评论添加逻辑
        try {
            if(bo.getCompetitionId() != null){//赛事
                doAddComment(bo, loginUser);
            }else if(bo.getDemandId() != null){//需求
                doAddDemandComment(bo, loginUser);
            }else{
                throw new RuntimeException("评论关联ID异常，请联系管理员");
            }

        } catch (Exception e) {
            log.error("异步添加评论失败, competitionId: {}, parentId: {}", bo.getCompetitionId(), bo.getParentId(), e);
        }

        // 立即返回成功响应
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean addCompetitionComment(ApiCommentReqBo.AddCompetitionCommentBo bo) {
        LoginUser loginUser = LoginHelper.getLoginUser();

        validateCommentData(bo);
        // 异步处理评论添加逻辑
        try {
            ForkJoinPool.commonPool().submit(() -> {
                if(bo.getCompetitionId() != null){//赛事
                    ApiCommentReqBo.AddCommentBo add = BeanUtil.copyProperties(bo, ApiCommentReqBo.AddCommentBo.class);
                    doAddComment(add, loginUser);
                }else{
                    throw new RuntimeException("评论关联ID异常，请联系管理员");
                }
            }).get();
        } catch (Exception e) {
            log.error("异步添加评论失败, competitionId: {}, parentId: {}", bo.getCompetitionId(), bo.getParentId(), e);
        }

        return true;
    }

    private void validateCommentData(ApiCommentReqBo.AddCompetitionCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        Long parentId = bo.getParentId();
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        BizEcoCommunityVo parentEcoCommunityVo = new BizEcoCommunityVo();
        if (parentId != null) {
            parentEcoCommunityVo = baseMapper.selectVoById(bo.getParentId());
            if (parentEcoCommunityVo == null) {
                throw new RuntimeException("评论信息不存在");
            }

            if (parentEcoCommunityVo.getLevelNum() == 2L) {
                throw new RuntimeException("暂不支持二级信息评论");
            }
        }
    }

    private void doAddDemandComment(ApiCommentReqBo.AddCommentBo bo, LoginUser loginUser) {
        Long demandId = bo.getDemandId();
        Long parentId = bo.getParentId();
        NeeProcedureInfoVo neeProcedureInfoVo = neeProcedureInfoMapper.selectVoById(demandId);
        if (neeProcedureInfoVo == null) {
            throw new RuntimeException("需求信息不存在");
        }
        BizEcoCommunityVo parentEcoCommunityVo = null;
        if (parentId != null) {
            parentEcoCommunityVo = baseMapper.selectVoById(bo.getParentId());
            if (parentEcoCommunityVo == null) {
                throw new RuntimeException("评论信息不存在");
            }

            if (parentEcoCommunityVo.getLevelNum() == 2L) {
                throw new RuntimeException("暂不支持二级信息评论");
            }
        }
        SysUser sysUser = userRepository.selectById(loginUser.getUserId());
        if (sysUser == null) {
            throw new RuntimeException("用户信息不存在");
        }
        BizEcoCommunity add = new BizEcoCommunity();
        add.setCommentContent(bo.getContent());
        add.setBizId(demandId);
        add.setBizType(EcoBizTypeEnum.DEMAND.getCode());
        add.setParentId(parentId);
        add.setLevelNum(parentId == null ? 1L : 2L);
        add.setCommentTime(new Date());
        add.setCommentUserId(LoginHelper.getUserId());
        add.setLikeNum(0L);
        add.setCreateBy(loginUser.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setCommentUserName(loginUser.getUsername());
        add.setAvatarUrl(sysUser.getAvatar());
        baseMapper.insert(add);
        this.synIncreDemandCommentNum(demandId, neeProcedureInfoVo.getCommentNum());

    }

    private void doAddComment(ApiCommentReqBo.AddCommentBo bo,LoginUser loginUser) {
        Long competitionId = bo.getCompetitionId();
        Long parentId = bo.getParentId();
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(competitionId);
        BizEcoCommunityVo parentEcoCommunityVo = new BizEcoCommunityVo();
        List<BizEcoCommunity> childList = new ArrayList<>();
        if (parentId != null) {
            parentEcoCommunityVo = baseMapper.selectVoById(bo.getParentId());

            String childCommentJson = parentEcoCommunityVo.getChildCommentJson();
            if (StringUtils.isNotBlank(childCommentJson)) {
                childList = JsonUtils.parseArray(childCommentJson, BizEcoCommunity.class);
            }
        }

        SysUser sysUser = userRepository.selectById(loginUser.getUserId());
        if (sysUser == null) {
            throw new RuntimeException("用户信息不存在");
        }
        BizEcoCommunity add = new BizEcoCommunity();
        add.setCommentContent(bo.getContent());
        add.setBizId(competitionId);
        add.setBizType(EcoBizTypeEnum.COMPETITION_COMMENT.getCode());
        add.setParentId(parentId);
        add.setLevelNum(parentId == null ? 1L : 2L);
        add.setCommentTime(new Date());
        add.setCommentUserId(loginUser.getUserId());
        add.setLikeNum(0L);
        add.setCreateBy(loginUser.getUsername());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setCommentUserName(loginUser.getUsername());
        add.setAvatarUrl(sysUser.getAvatar());
        add.setCollectNum(0L);
        add.setChildCommentNum(0L);
        baseMapper.insert(add);

        // 增加子评论条数
        this.synChildCommentNum(parentEcoCommunityVo);
        // 同步赛事评论条数
        this.synIncreCommentNum(competitionId, bizCompetitionInfoVo.getCommentNum());

        if (add.getLevelNum() == 2L) {
            if (CollectionUtil.isEmpty(childList)) {
                BizEcoCommunity update = new BizEcoCommunity();
                update.setId(parentId);
                childList.add(add);
                update.setChildCommentJson(JsonUtils.toJsonString(childList));
                baseMapper.updateById(update);
                return;
            }

            if (childList.size() >= 5) {
                BizEcoCommunity update = new BizEcoCommunity();
                update.setId(parentId);
                // 按照创建时间倒序 取前4条
                childList = childList.stream().sorted(Comparator.comparing(BizEcoCommunity::getCreateTime).reversed()).limit(4).collect(Collectors.toList());

                // 在数组最前面加一条数据
                childList.add(0, add);
                update.setChildCommentJson(JsonUtils.toJsonString(childList));
                baseMapper.updateById(update);
                return;
            }
            if (childList.size() > 0 && childList.size() < 5) {
                BizEcoCommunity update = new BizEcoCommunity();
                update.setId(parentId);
                childList = childList.stream().sorted(Comparator.comparing(BizEcoCommunity::getCreateTime).reversed()).collect(Collectors.toList());
                childList.add(0, add);
                update.setChildCommentJson(JsonUtils.toJsonString(childList));
                baseMapper.updateById(update);
                return;
            }
        }
    }

    private void synChildCommentNum(BizEcoCommunityVo parentEcoCommunityVo) {
        if (parentEcoCommunityVo == null) {
            return;
        }
        try {
            BizEcoCommunity comUpdate = new BizEcoCommunity();
            comUpdate.setId(parentEcoCommunityVo.getId());
            comUpdate.setChildCommentNum(parentEcoCommunityVo.getChildCommentNum() == null ? 0 : parentEcoCommunityVo.getChildCommentNum() + 1L);
            baseMapper.updateById(comUpdate);
        } catch (Exception e) {
            // 记录日志或进行其他错误处理
            log.error("异步更新评论数失败", e);
        }
    }

    private void synIncreCommentNum(Long competitionId, Long commentNum) {
        // 发送异步消息
        ForkJoinPool.commonPool().execute(() -> {
            try {
                BizCompetitionInfo comUpdate = new BizCompetitionInfo();
                comUpdate.setId(competitionId);
                comUpdate.setCommentNum(commentNum == null ? 0 : commentNum + 1L);
                proxyCompetitionApi.updateById(comUpdate);
            } catch (Exception e) {
                // 记录日志或进行其他错误处理
                log.error("异步更新评论数失败", e);
            }
        });
    }

    private void synIncreDemandCommentNum(Long demandId, Long commentNum) {
        // 发送异步消息
        ForkJoinPool.commonPool().execute(() -> {
            try {
                NeeProcedureInfo comUpdate = new NeeProcedureInfo();
                comUpdate.setId(demandId);
                comUpdate.setCommentNum(commentNum == null ? 1 : commentNum + 1L);
                neeProcedureInfoMapper.updateById(comUpdate);
            } catch (Exception e) {
                // 记录日志或进行其他错误处理
                log.error("异步更新评论数失败", e);
            }
        });
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean collectComment(ApiCommentReqBo.CollectCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        LoginUser loginUser = LoginHelper.getLoginUser();

        // 1. 构造收藏记录
        BizCompetitionCollect collect = new BizCompetitionCollect();
        collect.setBizId(bo.getId());
        collect.setBizType(CollectTypeEnum.COMMENT.getCode());
        collect.setCreateBy(loginUser.getUsername());
        collect.setCreateTime(new Date());
        collect.setDelFlag(DelFlagEnum.NORMAL.getCode());
        collect.setUserId(loginUser.getUserId());

        try {
            // 2. 插入收藏（利用唯一索引保证幂等性）
            bizCompetitionCollectMapper.insert(collect);
        } catch (Exception e) {
            throw new RuntimeException("您已收藏过此评论");
        }

        // 3. 评论表收藏数自增，避免 select 再更新导致并发丢失
        int updated = baseMapper.update(null,
            Wrappers.<BizEcoCommunity>lambdaUpdate()
                .setSql("collect_num = collect_num + 1")
                .eq(BizEcoCommunity::getId, bo.getId())
        );
        if (updated == 0) {
            throw new RuntimeException("评论信息不存在或更新失败");
        }

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean likeComment(ApiCommentReqBo.LikeCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo competition = competitionInfoRepository.selectVoById(competitionId);
        if (competition == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        // 插入点赞记录（唯一索引防止重复点赞）
        BizCommentLike like = new BizCommentLike();
        like.setBizId(competitionId);
        like.setBizType(EcoBizTypeEnum.COMPETITION_COMMENT.getCode());
        like.setCommentId(bo.getId());
        like.setCreateBy(LoginHelper.getUsername());
        like.setCreateTime(new Date());
        like.setDelFlag(DelFlagEnum.NORMAL.getCode());
        like.setUserId(LoginHelper.getUserId());
        try {
            // 2. 插入收藏（利用唯一索引保证幂等性）
            bizCommentLikeMapper.insert(like);
        } catch (Exception e) {
            throw new RuntimeException("您已收藏过此评论");
        }

        // 使用数据库原子操作更新点赞数，避免并发丢失
        int updated = baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("like_num = IFNULL(like_num, 0) + 1")
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .set(BizEcoCommunity::getUpdateBy, LoginHelper.getUsername())
            .eq(BizEcoCommunity::getId, bo.getId()));

        return updated > 0;
    }

    @Override
    public Boolean cancelCollectComment(ApiCommentReqBo.CancelCollectCommentBo bo) {
        int rows = bizCompetitionCollectMapper.delete(
            new LambdaQueryWrapper<BizCompetitionCollect>()
                .eq(BizCompetitionCollect::getId, bo.getCollectId())
                .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
        );
        if (rows == 0) {
            throw new RuntimeException("只能取消自己的收藏或收藏信息不存在");
        }


        return baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("collect_num = IF(collect_num > 0, collect_num - 1, 0)")
            .set(BizEcoCommunity::getUpdateBy, LoginHelper.getUsername())
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .eq(BizEcoCommunity::getId, bo.getId())
        )>0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean cancelLikeComment(ApiCommentReqBo.CancelLikeCommentBo bo) {
        int rows = bizCommentLikeMapper.delete(
            new LambdaQueryWrapper<BizCommentLike>()
                .eq(BizCommentLike::getId, bo.getLikeId())
                .eq(BizCommentLike::getUserId, LoginHelper.getUserId())
        );
        if (rows == 0) {
            throw new RuntimeException("只能取消自己的点赞或点赞信息不存在");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("like_num = IF(like_num > 0, like_num - 1, 0)")
            .set(BizEcoCommunity::getUpdateBy, LoginHelper.getUsername())
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .eq(BizEcoCommunity::getId, bo.getId())
        );

        return true;
    }

    @Async("likeExecutor")
    public void reduceLikeNumAsync(Long id, String username) {
        baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("like_num = IF(like_num > 0, like_num - 1, 0)")
            .set(BizEcoCommunity::getUpdateBy, username)
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .eq(BizEcoCommunity::getId, id)
        );
    }

    @Async("likeExecutor")
    public void incrLikeNumAsync(Long id, String username) {
        baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("like_num = IF(like_num > 0, like_num - 1, 0)")
            .set(BizEcoCommunity::getUpdateBy, username)
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .eq(BizEcoCommunity::getId, id)
        );
    }


    @Override
    public List<BizEcoCommunityVo> selectVoList(LambdaQueryWrapper<BizEcoCommunity> lqw) {
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public List<BizEcoCommunityVo> more(Long parentId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizEcoCommunity>()
            .eq(BizEcoCommunity::getParentId, parentId)
            .orderByDesc(BizEcoCommunity::getCreateTime));
    }
}
