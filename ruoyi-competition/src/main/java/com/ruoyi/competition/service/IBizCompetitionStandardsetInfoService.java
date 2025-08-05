package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionStandardsetInfo;
import com.ruoyi.competition.domain.vo.BizCompetitionStandardsetInfoVo;
import com.ruoyi.competition.domain.bo.BizCompetitionStandardsetInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 赛事标准集维护Service接口
 *
 * @author ruoyi
 * @date 2025-08-04
 */
public interface IBizCompetitionStandardsetInfoService {

    /**
     * 查询赛事标准集维护
     */
    BizCompetitionStandardsetInfoVo queryById(Long id);

    /**
     * 查询赛事标准集维护列表
     */
    TableDataInfo<BizCompetitionStandardsetInfoVo> queryPageList(BizCompetitionStandardsetInfoBo bo, PageQuery pageQuery);

    /**
     * 查询赛事标准集维护列表
     */
    List<BizCompetitionStandardsetInfoVo> queryList(BizCompetitionStandardsetInfoBo bo);

    /**
     * 新增赛事标准集维护
     */
    Boolean insertByBo(BizCompetitionStandardsetInfoBo bo);

    /**
     * 修改赛事标准集维护
     */
    Boolean updateByBo(BizCompetitionStandardsetInfoBo bo);

    /**
     * 校验并批量删除赛事标准集维护信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Long queryLastUseVersion(Long competitionId);

    Boolean apply(Long id);
}
