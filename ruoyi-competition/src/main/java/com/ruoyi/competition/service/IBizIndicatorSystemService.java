package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;

import java.util.Collection;
import java.util.List;

/**
 * 指标体系Service接口
 *
 * @author ruoyi
 * @date 2025-08-26
 */
public interface IBizIndicatorSystemService {

    /**
     * 查询指标体系
     */
    BizIndicatorSystemVo queryById(Long id);

    /**
     * 查询指标体系列表
     */
    TableDataInfo<BizIndicatorSystemVo> queryPageList(BizIndicatorSystemBo bo, PageQuery pageQuery);

    /**
     * 查询指标体系列表
     */
    List<BizIndicatorSystemVo> queryList(BizIndicatorSystemBo bo);

    /**
     * 新增指标体系
     */
    Boolean insertByBo(BizIndicatorSystemBo bo);

    /**
     * 修改指标体系
     */
    Boolean updateByBo(BizIndicatorSystemBo bo);

    /**
     * 校验并批量删除指标体系信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
    Boolean deleteWithValidById(Long id, Boolean isValid);

    /**
     * 应用指标体系
     * @param id
     * @return
     */
    Boolean apply(Long id);

    BizIndicatorSystemVo selectSelectByField(String fieldAdvantage);

    BizIndicatorSystemVo querySelectDataByBizType();
}
