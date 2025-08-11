package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeStateTracing;
import com.ruoyi.competition.domain.vo.NeeStateTracingVo;
import com.ruoyi.competition.domain.bo.NeeStateTracingBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求状态追踪Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface INeeStateTracingService {

    /**
     * 查询需求状态追踪
     */
    NeeStateTracingVo queryById(Long id);

    /**
     * 查询需求状态追踪列表
     */
    TableDataInfo<NeeStateTracingVo> queryPageList(NeeStateTracingBo bo, PageQuery pageQuery);

    /**
     * 查询需求状态追踪列表
     */
    List<NeeStateTracingVo> queryList(NeeStateTracingBo bo);

    /**
     * 新增需求状态追踪
     */
    Boolean insertByBo(NeeStateTracingBo bo);

    /**
     * 修改需求状态追踪
     */
    Boolean updateByBo(NeeStateTracingBo bo);

    /**
     * 校验并批量删除需求状态追踪信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
