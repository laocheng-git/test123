package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizWorkUnitBo;
import com.ruoyi.competition.domain.vo.BizWorkUnitVo;

import java.util.Collection;
import java.util.List;

/**
 * 单位信息Service接口
 *
 * @author ruoyi
 * @date 2025-09-15
 */
public interface IBizWorkUnitService {

    /**
     * 查询单位信息
     */
    BizWorkUnitVo queryById(Long id);

    /**
     * 查询单位信息列表
     */
    TableDataInfo<BizWorkUnitVo> queryPageList(BizWorkUnitBo bo, PageQuery pageQuery);

    /**
     * 查询单位信息列表
     */
    List<BizWorkUnitVo> queryList(BizWorkUnitBo bo);

    /**
     * 新增单位信息
     */
    Boolean insertByBo(BizWorkUnitBo bo);

    /**
     * 修改单位信息
     */
    Boolean updateByBo(BizWorkUnitBo bo);

    /**
     * 校验并批量删除单位信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizWorkUnitVo> queryByLocation(Long locationVal);
}
