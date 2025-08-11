package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeDataSet;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求数据集Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface INeeDataSetService {

    /**
     * 查询需求数据集
     */
    NeeDataSetVo queryById(Long id);

    /**
     * 查询需求数据集列表
     */
    TableDataInfo<NeeDataSetVo> queryPageList(NeeDataSetBo bo, PageQuery pageQuery);

    /**
     * 查询需求数据集列表
     */
    List<NeeDataSetVo> queryList(NeeDataSetBo bo);

    /**
     * 新增需求数据集
     */
    Boolean insertByBo(NeeDataSetBo bo);

    /**
     * 修改需求数据集
     */
    Boolean updateByBo(NeeDataSetBo bo);

    /**
     * 校验并批量删除需求数据集信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
