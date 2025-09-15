package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizDeptBo;
import com.ruoyi.competition.domain.vo.BizDeptVo;

import java.util.Collection;
import java.util.List;

/**
 * 部门信息Service接口
 *
 * @author ruoyi
 * @date 2025-09-15
 */
public interface IBizDeptService {

    /**
     * 查询部门信息
     */
    BizDeptVo queryById(Long id);

    /**
     * 查询部门信息列表
     */
    TableDataInfo<BizDeptVo> queryPageList(BizDeptBo bo, PageQuery pageQuery);

    /**
     * 查询部门信息列表
     */
    List<BizDeptVo> queryList(BizDeptBo bo);

    /**
     * 新增部门信息
     */
    Boolean insertByBo(BizDeptBo bo);

    /**
     * 修改部门信息
     */
    Boolean updateByBo(BizDeptBo bo);

    /**
     * 校验并批量删除部门信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizDeptVo> queryByUnit(Long unitId);
}
