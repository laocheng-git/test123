package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.vo.ModIndicatorSystemInfoVo;
import com.ruoyi.competition.domain.bo.ModIndicatorSystemInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 模型遴选指标体系Service接口
 *
 * @author ruoyi
 * @date 2025-09-08
 */
public interface IModIndicatorSystemInfoService {

    /**
     * 查询模型遴选指标体系
     */
    ModIndicatorSystemInfoVo queryById(Long id);

    /**
     * 查询模型遴选指标体系列表
     */
    TableDataInfo<ModIndicatorSystemInfoVo> queryPageList(ModIndicatorSystemInfoBo bo, PageQuery pageQuery);

    /**
     * 查询模型遴选指标体系列表
     */
    List<ModIndicatorSystemInfoVo> queryList(ModIndicatorSystemInfoBo bo);

    /**
     * 新增模型遴选指标体系
     */
    Boolean insertByBo(ModIndicatorSystemInfoBo bo);

    /**
     * 修改模型遴选指标体系
     */
    Boolean updateByBo(ModIndicatorSystemInfoBo bo);

    /**
     * 校验并批量删除模型遴选指标体系信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);


    /**
     * 应用模型遴选指标体系
     */
    Boolean applayIndicatorSystem(Long id);
}
