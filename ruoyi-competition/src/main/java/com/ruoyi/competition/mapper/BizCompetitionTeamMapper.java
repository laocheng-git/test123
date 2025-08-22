package com.ruoyi.competition.mapper;

import com.ruoyi.common.core.mapper.BaseMapperPlus;
import com.ruoyi.competition.domain.BizCompetitionTeam;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamVo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 参赛队伍Mapper接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Mapper
public interface BizCompetitionTeamMapper extends BaseMapperPlus<BizCompetitionTeamMapper, BizCompetitionTeam, BizCompetitionTeamVo> {

}
