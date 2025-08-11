package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeFileInfo;
import com.ruoyi.competition.domain.vo.NeeFileInfoVo;
import com.ruoyi.competition.domain.bo.NeeFileInfoBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求文件Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface INeeFileInfoService {

    /**
     * 查询需求文件
     */
    NeeFileInfoVo queryById(Long id);

    /**
     * 查询需求文件列表
     */
    TableDataInfo<NeeFileInfoVo> queryPageList(NeeFileInfoBo bo, PageQuery pageQuery);

    /**
     * 查询需求文件列表
     */
    List<NeeFileInfoVo> queryList(NeeFileInfoBo bo);

    /**
     * 新增需求文件
     */
    Boolean insertByBo(NeeFileInfoBo bo);

    /**
     * 修改需求文件
     */
    Boolean updateByBo(NeeFileInfoBo bo);

    /**
     * 校验并批量删除需求文件信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
