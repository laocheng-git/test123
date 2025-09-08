package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.vo.ModIndicatorInfoVo;
import com.ruoyi.competition.domain.bo.ModIndicatorInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 模型遴选指标Service接口
 *
 * @author ruoyi
 * @date 2025-09-08
 */
public interface IModIndicatorInfoService {

    /**
     * 查询模型遴选指标
     */
    ModIndicatorInfoVo queryById(Long id);

    /**
     * 查询模型遴选指标列表
     */
    TableDataInfo<ModIndicatorInfoVo> queryPageList(ModIndicatorInfoBo bo, PageQuery pageQuery);

    /**
     * 查询模型遴选指标列表
     */
    List<ModIndicatorInfoVo> queryList(ModIndicatorInfoBo bo);

    /**
     * 新增模型遴选指标
     */
    Boolean insertByBo(ModIndicatorInfoBo bo);

    /**
     * 修改模型遴选指标
     */
    Boolean updateByBo(ModIndicatorInfoBo bo);

    /**
     * 校验并批量删除模型遴选指标信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
