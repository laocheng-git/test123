package com.ruoyi.competition.controller.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionResultBo;
import com.ruoyi.competition.domain.vo.BizCompetitionPersonResultVo;
import com.ruoyi.competition.domain.vo.BizCompetitionResultVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamResultVo;

import java.util.Collection;
import java.util.List;

/**
 * 赛事公布结果Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface IBizCompetitionResultService {

    /**
     * 查询赛事公布结果
     */
    BizCompetitionResultVo queryById(Long id);

    /**
     * 查询赛事公布结果列表
     */
    TableDataInfo<BizCompetitionResultVo> queryPageList(BizCompetitionResultBo bo, PageQuery pageQuery);

    /**
     * 查询赛事公布结果列表
     */
    List<BizCompetitionResultVo> queryList(BizCompetitionResultBo bo);

    /**
     * 新增赛事公布结果
     */
    Boolean insertByBo(BizCompetitionResultBo bo);

    /**
     * 修改赛事公布结果
     */
    Boolean updateByBo(BizCompetitionResultBo bo);

    /**
     * 校验并批量删除赛事公布结果信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizCompetitionResultVo> getResultList(Long competitionId);

    List<BizCompetitionTeamResultVo> getTeamResult(Long competitionId);

    List<BizCompetitionPersonResultVo> getPersonalResult(Long competitionId);
}
