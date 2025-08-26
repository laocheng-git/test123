package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizIndicatorSystemItem;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemItemBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 指标体系明细Service接口
 *
 * @author ruoyi
 * @date 2025-08-26
 */
public interface IBizIndicatorSystemItemService {

    /**
     * 查询指标体系明细
     */
    BizIndicatorSystemItemVo queryById(Long id);

    /**
     * 查询指标体系明细列表
     */
    TableDataInfo<BizIndicatorSystemItemVo> queryPageList(BizIndicatorSystemItemBo bo, PageQuery pageQuery);

    /**
     * 查询指标体系明细列表
     */
    List<BizIndicatorSystemItemVo> queryList(BizIndicatorSystemItemBo bo);

    /**
     * 新增指标体系明细
     */
    Boolean insertByBo(BizIndicatorSystemItemBo bo);

    /**
     * 修改指标体系明细
     */
    Boolean updateByBo(BizIndicatorSystemItemBo bo);

    /**
     * 校验并批量删除指标体系明细信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
