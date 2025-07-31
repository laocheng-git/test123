package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionPersonResult;
import com.ruoyi.competition.domain.vo.BizCompetitionPersonResultVo;
import com.ruoyi.competition.domain.bo.BizCompetitionPersonResultBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 赛事个人结果Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionPersonResultService {

    /**
     * 查询赛事个人结果
     */
    BizCompetitionPersonResultVo queryById(Long id);

    /**
     * 查询赛事个人结果列表
     */
    TableDataInfo<BizCompetitionPersonResultVo> queryPageList(BizCompetitionPersonResultBo bo, PageQuery pageQuery);

    /**
     * 查询赛事个人结果列表
     */
    List<BizCompetitionPersonResultVo> queryList(BizCompetitionPersonResultBo bo);

    /**
     * 新增赛事个人结果
     */
    Boolean insertByBo(BizCompetitionPersonResultBo bo);

    /**
     * 修改赛事个人结果
     */
    Boolean updateByBo(BizCompetitionPersonResultBo bo);

    /**
     * 校验并批量删除赛事个人结果信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
