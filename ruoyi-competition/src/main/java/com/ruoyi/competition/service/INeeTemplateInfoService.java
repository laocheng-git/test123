package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeTemplateInfo;
import com.ruoyi.competition.domain.vo.NeeTemplateInfoVo;
import com.ruoyi.competition.domain.bo.NeeTemplateInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求模板Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface INeeTemplateInfoService {

    /**
     * 查询需求模板
     */
    NeeTemplateInfoVo queryById(Long id);

    /**
     * 查询需求模板列表
     */
    TableDataInfo<NeeTemplateInfoVo> queryPageList(NeeTemplateInfoBo bo, PageQuery pageQuery);

    /**
     * 查询需求模板列表
     */
    List<NeeTemplateInfoVo> queryList(NeeTemplateInfoBo bo);

    /**
     * 新增需求模板
     */
    Boolean insertByBo(NeeTemplateInfoBo bo);

    /**
     * 修改需求模板
     */
    Boolean updateByBo(NeeTemplateInfoBo bo);

    /**
     * 校验并批量删除需求模板信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
