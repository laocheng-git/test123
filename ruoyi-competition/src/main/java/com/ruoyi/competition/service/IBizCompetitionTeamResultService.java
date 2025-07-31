package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionTeamResult;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamResultVo;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamResultBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 赛事团队结果Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionTeamResultService {

    /**
     * 查询赛事团队结果
     */
    BizCompetitionTeamResultVo queryById(Long id);

    /**
     * 查询赛事团队结果列表
     */
    TableDataInfo<BizCompetitionTeamResultVo> queryPageList(BizCompetitionTeamResultBo bo, PageQuery pageQuery);

    /**
     * 查询赛事团队结果列表
     */
    List<BizCompetitionTeamResultVo> queryList(BizCompetitionTeamResultBo bo);

    /**
     * 新增赛事团队结果
     */
    Boolean insertByBo(BizCompetitionTeamResultBo bo);

    /**
     * 修改赛事团队结果
     */
    Boolean updateByBo(BizCompetitionTeamResultBo bo);

    /**
     * 校验并批量删除赛事团队结果信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
