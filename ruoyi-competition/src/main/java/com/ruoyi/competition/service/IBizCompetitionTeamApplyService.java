package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionTeamApply;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamApplyBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 参赛队伍申请信息Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionTeamApplyService {

    /**
     * 查询参赛队伍申请信息
     */
    BizCompetitionTeamApplyVo queryById(Long id);

    /**
     * 查询参赛队伍申请信息列表
     */
    TableDataInfo<BizCompetitionTeamApplyVo> queryPageList(BizCompetitionTeamApplyBo bo, PageQuery pageQuery);

    /**
     * 查询参赛队伍申请信息列表
     */
    List<BizCompetitionTeamApplyVo> queryList(BizCompetitionTeamApplyBo bo);

    /**
     * 新增参赛队伍申请信息
     */
    Boolean insertByBo(BizCompetitionTeamApplyBo bo);

    /**
     * 修改参赛队伍申请信息
     */
    Boolean updateByBo(BizCompetitionTeamApplyBo bo);

    /**
     * 校验并批量删除参赛队伍申请信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizCompetitionTeamApplyVo> applyList();

    Boolean applyPass(ApiTeamReqBo.ApplyPassBo bo);

    /**
     * 申请拒绝
     * @param bo
     * @return
     */
    Boolean applyRefuse(ApiTeamReqBo.ApplyRefuseBo bo);
}
