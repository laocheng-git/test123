package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.vo.NeeSelectionModelInofVo;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 模型遴选数据Service接口
 *
 * @author ruoyi
 * @date 2025-08-26
 */
public interface INeeSelectionModelInofService {

    /**
     * 查询模型遴选数据
     */
    NeeSelectionModelInofVo queryById(Long id);

    /**
     * 查询模型遴选数据列表
     */
    TableDataInfo<NeeSelectionModelInofVo> queryPageList(NeeSelectionModelInofBo bo, PageQuery pageQuery);

    /**
     * 查询模型遴选数据列表
     */
    List<NeeSelectionModelInofVo> queryList(NeeSelectionModelInofBo bo);

    /**
     * 新增模型遴选数据
     */
    Boolean insertByBo(NeeSelectionModelInofBo bo);

    /**
     * 修改模型遴选数据
     */
    Boolean updateByBo(NeeSelectionModelInofBo bo);

    /**
     * 校验并批量删除模型遴选数据信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
