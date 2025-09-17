package com.ruoyi.competition.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.domain.bo.api.ApiCommentReqBo;
import com.ruoyi.competition.domain.vo.ApiCommunityTreeVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;

import java.util.Collection;
import java.util.List;

/**
 * 生态社区Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizEcoCommunityService {

    /**
     * 查询生态社区
     */
    BizEcoCommunityVo queryById(Long id);

    /**
     * 查询生态社区列表
     */
    TableDataInfo<BizEcoCommunityVo> queryPageList(BizEcoCommunityBo bo, PageQuery pageQuery);

    /**
     * 查询生态社区列表
     */
    List<BizEcoCommunityVo> queryList(BizEcoCommunityBo bo);

    /**
     * 新增生态社区
     */
    Boolean insertByBo(BizEcoCommunityBo bo);

    /**
     * 修改生态社区
     */
    Boolean updateByBo(BizEcoCommunityBo bo);

    /**
     * 校验并批量删除生态社区信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    TableDataInfo<ApiCommunityTreeVo> treeList(Long competitionId, PageQuery pageQuery);

    TableDataInfo<ApiCommunityTreeVo> demandTreeList(Long demandId);

    Boolean addComment(ApiCommentReqBo.AddCommentBo bo);
    Boolean addCompetitionComment(ApiCommentReqBo.AddCompetitionCommentBo bo);

    Boolean collectComment(ApiCommentReqBo.CollectCommentBo bo);

    Boolean likeComment(ApiCommentReqBo.LikeCommentBo bo);

    Boolean cancelCollectComment(ApiCommentReqBo.CancelCollectCommentBo bo);

    Boolean cancelLikeComment(ApiCommentReqBo.CancelLikeCommentBo bo);

    List<BizEcoCommunityVo> selectVoList(LambdaQueryWrapper<BizEcoCommunity> lqw);

    List<BizEcoCommunityVo> more(Long parentId);
}
