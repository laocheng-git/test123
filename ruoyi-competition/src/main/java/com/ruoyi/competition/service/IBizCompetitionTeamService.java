package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionTeam;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamUpdateBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamVo;
import com.ruoyi.competition.domain.vo.CompetitionTeamDetailVo;

import java.util.Collection;
import java.util.List;

/**
 * 参赛队伍Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionTeamService {

    /**
     * 查询参赛队伍
     */
    BizCompetitionTeamVo queryById(Long id);
    BizCompetitionTeamVo queryApiById(Long id);

    /**
     * 查询参赛队伍列表
     */
    TableDataInfo<BizCompetitionTeamVo> queryPageList(BizCompetitionTeamBo bo, PageQuery pageQuery);

    /**
     * 查询参赛队伍列表
     */
    List<BizCompetitionTeamVo> queryList(BizCompetitionTeamBo bo);

    /**
     * 新增参赛队伍
     */
    Boolean insertByBo(BizCompetitionTeamBo bo);

    /**
     * 修改参赛队伍
     */
    Boolean updateByBo(BizCompetitionTeamBo bo);

    /**
     * 校验并批量删除参赛队伍信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean createTeam(ApiTeamReqBo.CreateBo createBo);

    Boolean join(ApiTeamReqBo.JoinBo joinBo);

    /**
     * 解散队伍
     * @param dismissBo
     * @return
     */
    Boolean dismiss(ApiTeamReqBo.DismissBo dismissBo);


    /**
     * 移除队员
     * @param bo
     * @return
     */
    Boolean removeUser(ApiTeamReqBo.RemoveUserBo bo);

    List<BizCompetitionTeamVo> myTeamList();


    Boolean transferLeader(ApiTeamReqBo.TransferLeaderBo bo);

    CompetitionTeamDetailVo getDetailInfo(Long modelId,Long competitionId, Long teamId);

    Boolean quit(ApiTeamReqBo.QuitBo quitBo);

    Boolean inviteUser(ApiTeamReqBo.InviteUserBo bo);

    CompetitionTeamDetailVo getApiDetailInfo(Long competitionId, Long teamId);

    List<BizCompetitionTeamVo> myLeaderTeamList();

    List<BizCompetitionTeam> queryLeadMeList(Long userId);

    Boolean updateById(BizCompetitionTeam bizCompetitionTeam);

    Boolean updateMyTeamInfo(ApiTeamUpdateBo teamUpdateBo);
}
