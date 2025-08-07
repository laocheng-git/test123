package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionStatusLogBo;
import com.ruoyi.competition.domain.vo.BizCompetitionStatusLogVo;

import java.util.Collection;
import java.util.List;

/**
 * 赛事状态追踪Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionStatusLogService {

    /**
     * 查询赛事状态追踪
     */
    BizCompetitionStatusLogVo queryById(Long id);

    /**
     * 查询赛事状态追踪列表
     */
    TableDataInfo<BizCompetitionStatusLogVo> queryPageList(BizCompetitionStatusLogBo bo, PageQuery pageQuery);

    /**
     * 查询赛事状态追踪列表
     */
    List<BizCompetitionStatusLogVo> queryList(BizCompetitionStatusLogBo bo);

    /**
     * 新增赛事状态追踪
     */
    Boolean insertByBo(BizCompetitionStatusLogBo bo);

    /**
     * 修改赛事状态追踪
     */
    Boolean updateByBo(BizCompetitionStatusLogBo bo);

    /**
     * 校验并批量删除赛事状态追踪信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    BizCompetitionStatusLogVo getApprovalPassDetail(Long id);

    BizCompetitionStatusLogVo getApprovalRejectDetail(Long id);
}
