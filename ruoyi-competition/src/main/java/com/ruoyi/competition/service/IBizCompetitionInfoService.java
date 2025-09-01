package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.*;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.*;

import java.util.Collection;
import java.util.List;

/**
 * 赛事信息Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionInfoService {

    /**
     * 查询赛事信息
     */
    BizCompetitionInfoVo queryById(Long id);

    /**
     * 查询赛事信息列表
     */
    TableDataInfo<BizCompetitionInfoVo> queryPageList(BizCompetitionInfoBo bo, PageQuery pageQuery);

    /**
     * 查询赛事信息列表
     */
    List<BizCompetitionInfoVo> queryList(BizCompetitionInfoBo bo);

    /**
     * 新增赛事信息
     */
    Long insertByBo(BizCompetitionInfoBo bo);

    /**
     * 修改赛事信息
     */
    Boolean updateByBo(BizCompetitionInfoBo bo);

    /**
     * 校验并批量删除赛事信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean approvalPass(BizCompetitionInfoApprovalBo bo);

    Boolean approvalReject(BizCompetitionInfoApprovalBo bo);

    Boolean invalid(BizCompetitionInfoInvalidBo bo);

    TableDataInfo<BizCompetitionInfoVo> queryApiList(ApiCompetiontionReqBo.CompetiontionInfoBo bo, PageQuery pageQuery);

    List<BizCompetitionInfoVo> relatedCompetitionList();

    Boolean teamApply(ApiCompetiontionReqBo.TeamApplyBo bo);

    Boolean personalApply(ApiCompetiontionReqBo.PersonalApplyBo bo);

    Boolean collect(ApiCompetiontionReqBo.CollectBo bo);

    Boolean cancelCollect(ApiCompetiontionReqBo.CancelCollectBo bo);

    Boolean publish(BizCompetitionInfoPublishBo bo);

    Boolean revoke(BizCompetitionInfoRevokeBo bo);

    Boolean cancel(BizCompetitionInfoCancelBo bo);

    Boolean view(Long id);

    Long reSubmit(BizCompetitionInfoReSubmitBo bo);

    BizCompetitionInfoApprovalDetailVo getApprovalDetailById(Long id);

    Boolean publishTeamResult(Long competitionId,List<CompetitionTeamResultBo> list);


    Boolean publishPersonalScore(Long competitionId,List<CompetitionPersonalResultBo> list);

    BizCompetitionInfoVo getApprovalPassDetail(Long id);

    BizCompetitionInfoVo getApprovalRejectDetail(Long id);

    List<CompetitionInfoNameVo> getNameList(String competitionName);
    List<CompetitionInfoNameVo> getNameListForDataSet(String competitionName);

    BizCompetitionInfoVo queryApiDetailById(Long id);

    List<BizCompetitionInfo> getBatchCompetitionIdList();

    TableDataInfo<BizCompetitionInfoVo> relatedApiCompetitionPage(PageQuery pageQuery);

    Boolean updateById(BizCompetitionInfo update);
}
