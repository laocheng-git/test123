package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionUser;
import com.ruoyi.competition.domain.vo.BizCompetitionUserVo;
import com.ruoyi.competition.domain.bo.BizCompetitionUserBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 赛事和人员关系Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionUserService {

    /**
     * 查询赛事和人员关系
     */
    BizCompetitionUserVo queryById(Long id);

    /**
     * 查询赛事和人员关系列表
     */
    TableDataInfo<BizCompetitionUserVo> queryPageList(BizCompetitionUserBo bo, PageQuery pageQuery);

    /**
     * 查询赛事和人员关系列表
     */
    List<BizCompetitionUserVo> queryList(BizCompetitionUserBo bo);

    /**
     * 新增赛事和人员关系
     */
    Boolean insertByBo(BizCompetitionUserBo bo);

    /**
     * 修改赛事和人员关系
     */
    Boolean updateByBo(BizCompetitionUserBo bo);

    /**
     * 校验并批量删除赛事和人员关系信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
