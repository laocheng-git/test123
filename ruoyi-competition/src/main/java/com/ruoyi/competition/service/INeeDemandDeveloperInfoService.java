package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeDemandDeveloperInfo;
import com.ruoyi.competition.domain.vo.NeeDemandDeveloperInfoVo;
import com.ruoyi.competition.domain.bo.NeeDemandDeveloperInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求开发者信息Service接口
 *
 * @author ruoyi
 * @date 2025-08-13
 */
public interface INeeDemandDeveloperInfoService {

    /**
     * 查询需求开发者信息
     */
    NeeDemandDeveloperInfoVo queryById(Long id);

    /**
     * 查询需求开发者信息列表
     */
    TableDataInfo<NeeDemandDeveloperInfoVo> queryPageList(NeeDemandDeveloperInfoBo bo, PageQuery pageQuery);

    /**
     * 查询需求开发者信息列表
     */
    List<NeeDemandDeveloperInfoVo> queryList(NeeDemandDeveloperInfoBo bo);

    /**
     * 新增需求开发者信息
     */
    Boolean insertByBo(NeeDemandDeveloperInfoBo bo);

    /**
     * 修改需求开发者信息
     */
    Boolean updateByBo(NeeDemandDeveloperInfoBo bo);

    /**
     * 校验并批量删除需求开发者信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
