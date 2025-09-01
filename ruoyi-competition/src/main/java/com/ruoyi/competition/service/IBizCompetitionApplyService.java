package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.bo.BizCompetitionApplyBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoApplyApprovalBo;
import com.ruoyi.competition.domain.vo.BizCompetitionApplyVo;

import java.util.Collection;
import java.util.List;

/**
 * 参赛报名Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionApplyService {

    /**
     * 查询参赛报名
     */
    BizCompetitionApplyVo queryById(Long id);

    /**
     * 查询参赛报名列表
     */
    TableDataInfo<BizCompetitionApplyVo> queryPageList(BizCompetitionApplyBo bo, PageQuery pageQuery);

    /**
     * 查询参赛报名列表
     */
    List<BizCompetitionApplyVo> queryList(BizCompetitionApplyBo bo);

    /**
     * 新增参赛报名
     */
    Boolean insertByBo(BizCompetitionApplyBo bo);

    /**
     * 修改参赛报名
     */
    Boolean updateByBo(BizCompetitionApplyBo bo);

    /**
     * 校验并批量删除参赛报名信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean approvalPass(BizCompetitionInfoApplyApprovalBo bo);

    Boolean approvalReject(BizCompetitionInfoApplyApprovalBo bo);

    List<BizCompetitionApply> selectListByCompetitionIdAndUserId(Long competitionId, Long userId);

    List<BizCompetitionApply> selectListVoByCompetitionIdAndTeamId(Long competitionId, Long teamId);

    BizCompetitionApply selectLastByCompetitionIdAndBizId(Long competitionId, Long bizType, Long bizId);
}
