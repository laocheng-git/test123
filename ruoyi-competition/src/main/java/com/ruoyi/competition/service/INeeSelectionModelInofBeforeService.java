package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofBeforeVo;

import java.util.Collection;
import java.util.List;

/**
 * 模型遴选数据(前）Service接口
 *
 * @author ruoyi
 * @date 2025-09-03
 */
public interface INeeSelectionModelInofBeforeService {

    /**
     * 查询模型遴选数据(前）
     */
    NeeSelectionModelInofBeforeVo queryById(Long id);

    /**
     * 查询模型遴选数据(前）列表
     */
    List<NeeSelectionModelInofBeforeVo> queryPageList(NeeSelectionModelInofBeforeBo bo);
    TableDataInfo<NeeSelectionModelInofBeforeVo> pageList(NeeSelectionModelInofBeforeBo bo, PageQuery pageQuery);

    /**
     * 迭代模型列表(需求创建)
     */
    List<NeeSelectionModelInofBeforeVo> iterativeModellist(NeeSelectionModelInofBeforeBo bo);

    /**
     * 模型遴选综合检索
     */
    List<NeeSelectionModelInofBeforeVo> comprehensiveRetrieval(NeeSelectionModelInofBeforeBo bo);

    /**
     * 查询模型遴选数据(前）列表
     */
    List<NeeSelectionModelInofBeforeVo> queryList(NeeSelectionModelInofBeforeBo bo);

    /**
     * 新增模型遴选数据(前）
     */
    Boolean insertByBo(NeeSelectionModelInofBeforeBo bo);

    /**
     * 修改模型遴选数据(前）
     */
    Boolean updateByBo(NeeSelectionModelInofBeforeBo bo);

    /**
     * 校验并批量删除模型遴选数据(前）信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
