package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionTeamUser;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamUserBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamUserVo;

import java.util.Collection;
import java.util.List;

/**
 * 参赛队伍成员Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionTeamUserService {

    /**
     * 查询参赛队伍成员
     */
    BizCompetitionTeamUserVo queryById(Long id);

    /**
     * 查询参赛队伍成员列表
     */
    TableDataInfo<BizCompetitionTeamUserVo> queryPageList(BizCompetitionTeamUserBo bo, PageQuery pageQuery);

    /**
     * 查询参赛队伍成员列表
     */
    List<BizCompetitionTeamUserVo> queryList(BizCompetitionTeamUserBo bo);

    /**
     * 新增参赛队伍成员
     */
    Boolean insertByBo(BizCompetitionTeamUserBo bo);
    Boolean insert(BizCompetitionTeamUser bo);

    /**
     * 修改参赛队伍成员
     */
    Boolean updateByBo(BizCompetitionTeamUserBo bo);

    /**
     * 校验并批量删除参赛队伍成员信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 根据团队id查询参赛队伍成员列表
     * @param teamId
     * @return
     */
    List<BizCompetitionTeamUserVo> selectVoListByTeamId(Long teamId);
}
