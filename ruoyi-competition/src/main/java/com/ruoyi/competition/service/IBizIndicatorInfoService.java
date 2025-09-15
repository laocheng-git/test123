package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizIndicatorInfoBo;
import com.ruoyi.competition.domain.bo.IndicatorInfoReqBo;
import com.ruoyi.competition.domain.vo.BizIndicatorInfoVo;
import com.ruoyi.competition.domain.vo.IndicatorInfoTreeVo;

import java.util.Collection;
import java.util.List;

/**
 * 指标信息Service接口
 *
 * @author ruoyi
 * @date 2025-09-15
 */
public interface IBizIndicatorInfoService {

    /**
     * 查询指标信息
     */
    BizIndicatorInfoVo queryById(Long id);

    /**
     * 查询指标信息列表
     */
    TableDataInfo<BizIndicatorInfoVo> queryPageList(BizIndicatorInfoBo bo, PageQuery pageQuery);

    /**
     * 查询指标信息列表
     */
    List<BizIndicatorInfoVo> queryList(BizIndicatorInfoBo bo);

    /**
     * 新增指标信息
     */
    Boolean insertByBo(BizIndicatorInfoBo bo);

    /**
     * 修改指标信息
     */
    Boolean updateByBo(BizIndicatorInfoBo bo);

    /**
     * 校验并批量删除指标信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizIndicatorInfoVo> queryBizList(IndicatorInfoReqBo bo);

    IndicatorInfoTreeVo queryTree(Long bizType);
}
