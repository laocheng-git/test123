package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.ruoyi.competition.service.IBizEcoCommunityService;
import com.ruoyi.competition.service.IProxyCompetitionApi;
import com.ruoyi.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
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
        bo.setBizType(EcoBizTypeEnum.COMPETITION.getCode());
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
                treeVo.setChildrenList(childCommentList);
            }
            Long id = vo.getId();
            BizCompetitionCollect competitionCollect = bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>().eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
                        .eq(BizCompetitionCollect::getBizId, id).eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode()).last("limit 1")
            );
            if (competitionCollect != null) {
                treeVo.setIsCollect(true);
                treeVo.setCollectId(competitionCollect.getId());
            }

            BizCommentLike competitionLike = bizCommentLikeMapper.selectOne(new LambdaQueryWrapper<BizCommentLike>().eq(BizCommentLike::getUserId, LoginHelper.getUserId())
                        .eq(BizCommentLike::getBizId, competitionId)
                        .eq(BizCommentLike::getCommentId, id)
                .eq(BizCommentLike::getBizType, EcoBizTypeEnum.COMPETITION.getCode()).last("limit 1")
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
        ForkJoinPool.commonPool().submit(() -> {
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
        });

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
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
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
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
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
        add.setBizType(EcoBizTypeEnum.COMPETITION.getCode());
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
        // 发送异步消息
        ForkJoinPool.commonPool().execute(() -> {
            try {
                BizEcoCommunity comUpdate = new BizEcoCommunity();
                comUpdate.setId(parentEcoCommunityVo.getId());
                comUpdate.setChildCommentNum(parentEcoCommunityVo.getChildCommentNum() == null ? 0 : parentEcoCommunityVo.getChildCommentNum() + 1L);
                baseMapper.updateById(comUpdate);
            } catch (Exception e) {
                // 记录日志或进行其他错误处理
                log.error("异步更新评论数失败", e);
            }
        });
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

    @Override
    public Boolean collectComment(ApiCommentReqBo.CollectCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        BizCompetitionCollect competitionCollect = bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>()
            .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMMENT.getCode())
            .eq(BizCompetitionCollect::getBizId, bo.getId()).last("limit 1")
        );
        if (competitionCollect != null) {
            throw new RuntimeException("您已收藏过此评论");
        }
        BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(bo.getId());
        if (bizEcoCommunityVo == null) {
            throw new RuntimeException("评论信息不存在");
        }
        LoginUser loginUser = LoginHelper.getLoginUser();
        // 使用异步处理收藏逻辑
        ForkJoinPool.commonPool().execute(() -> {
            try {
                BizCompetitionCollect add = new BizCompetitionCollect();
                add.setBizId(bo.getId());
                add.setBizType(CollectTypeEnum.COMMENT.getCode());
                add.setCreateBy(loginUser.getUsername());
                add.setCreateTime(new Date());
                add.setDelFlag(DelFlagEnum.NORMAL.getCode());
                add.setUserId(loginUser.getUserId());
                bizCompetitionCollectMapper.insert(add);


                BizEcoCommunity update = new BizEcoCommunity();
                update.setId(bizEcoCommunityVo.getId());
                update.setCollectNum(bizEcoCommunityVo.getCollectNum()+1);
                baseMapper.updateById(update);
            } catch (Exception e) {
                log.error("异步收藏评论失败，commentId: {}", bo.getId(), e);
            }
        });

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean likeComment(ApiCommentReqBo.LikeCommentBo bo) {
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(competitionId);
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
        add.setUserId(LoginHelper.getUserId());
        bizCommentLikeMapper.insert(add);

        BizEcoCommunity bizEcoCommunity = new BizEcoCommunity();
        bizEcoCommunity.setId(bizEcoCommunityVo.getId());
        bizEcoCommunity.setLikeNum(bizEcoCommunityVo.getLikeNum()+1);
        bizEcoCommunity.setUpdateTime(new Date());
        bizEcoCommunity.setUpdateBy(LoginHelper.getUsername());
        return baseMapper.updateById(bizEcoCommunity)>0;
    }

    @Override
    public Boolean cancelCollectComment(ApiCommentReqBo.CancelCollectCommentBo bo) {
        Long id = bo.getId();
        BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(id);
        if (bizEcoCommunityVo == null) {
            throw new RuntimeException("评论信息不存在");
        }
        BizCompetitionCollectVo bizCommentCollectVo = bizCompetitionCollectMapper.selectVoById(bo.getCollectId());
        if (bizCommentCollectVo == null) {
            throw new RuntimeException("收藏信息不存在");
        }
        Long r = bizCommentCollectVo.getUserId();
        if (!r.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("只能取消自己的收藏");
        }
        bizCompetitionCollectMapper.deleteById(bo.getCollectId());

        BizEcoCommunity bizEcoCommunity = new BizEcoCommunity();
        bizEcoCommunity.setId(bizEcoCommunityVo.getId());
        bizEcoCommunity.setCollectNum(bizEcoCommunityVo.getCollectNum()==0?0:bizEcoCommunityVo.getCollectNum()-1);
        bizEcoCommunity.setUpdateTime(new Date());
        bizEcoCommunity.setUpdateBy(LoginHelper.getUsername());
        return baseMapper.updateById(bizEcoCommunity)>0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean cancelLikeComment(ApiCommentReqBo.CancelLikeCommentBo bo) {
        Long id = bo.getId();
        BizEcoCommunityVo bizEcoCommunityVo = baseMapper.selectVoById(id);
        if (bizEcoCommunityVo == null) {
            throw new RuntimeException("评论信息不存在");
        }
        BizCommentLikeVo bizCommentLikeVo = bizCommentLikeMapper.selectVoById(bo.getLikeId());
        if (bizCommentLikeVo == null) {
            throw new RuntimeException("点赞信息不存在");
        }
        Long r = bizCommentLikeVo.getUserId();
        if (!r.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("只能取消自己的点赞");
        }

        bizCommentLikeMapper.deleteById(bo.getId());

        BizEcoCommunity bizEcoCommunity = new BizEcoCommunity();
        bizEcoCommunity.setId(bizEcoCommunityVo.getId());
        bizEcoCommunity.setLikeNum(bizEcoCommunityVo.getLikeNum()-1);
        bizEcoCommunity.setUpdateTime(new Date());
        bizEcoCommunity.setUpdateBy(LoginHelper.getUsername());
        return baseMapper.updateById(bizEcoCommunity)>0;
    }

    @Override
    public List<BizEcoCommunityVo> selectVoList(LambdaQueryWrapper<BizEcoCommunity> lqw) {
        return baseMapper.selectVoList(lqw);
    }
}
