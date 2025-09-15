package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.RDeptPerson;
import com.ruoyi.competition.domain.vo.RDeptPersonVo;
import com.ruoyi.competition.domain.bo.RDeptPersonBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 人员部门关联Service接口
 *
 * @author ruoyi
 * @date 2025-09-15
 */
public interface IRDeptPersonService {

    /**
     * 查询人员部门关联
     */
    RDeptPersonVo queryById(Long id);

    /**
     * 查询人员部门关联列表
     */
    TableDataInfo<RDeptPersonVo> queryPageList(RDeptPersonBo bo, PageQuery pageQuery);

    /**
     * 查询人员部门关联列表
     */
    List<RDeptPersonVo> queryList(RDeptPersonBo bo);

    /**
     * 新增人员部门关联
     */
    Boolean insertByBo(RDeptPersonBo bo);

    /**
     * 修改人员部门关联
     */
    Boolean updateByBo(RDeptPersonBo bo);

    /**
     * 校验并批量删除人员部门关联信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
