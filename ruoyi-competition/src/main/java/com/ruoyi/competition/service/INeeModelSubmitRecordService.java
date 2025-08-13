package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeModelSubmitRecord;
import com.ruoyi.competition.domain.vo.NeeModelSubmitRecordVo;
import com.ruoyi.competition.domain.bo.NeeModelSubmitRecordBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 需求模型提交记录Service接口
 *
 * @author ruoyi
 * @date 2025-08-13
 */
public interface INeeModelSubmitRecordService {

    /**
     * 查询需求模型提交记录
     */
    NeeModelSubmitRecordVo queryById(Long id);

    /**
     * 查询需求模型提交记录列表
     */
    TableDataInfo<NeeModelSubmitRecordVo> queryPageList(NeeModelSubmitRecordBo bo, PageQuery pageQuery);

    /**
     * 查询需求模型提交记录列表
     */
    List<NeeModelSubmitRecordVo> queryList(NeeModelSubmitRecordBo bo);

    /**
     * 新增需求模型提交记录
     */
    Boolean insertByBo(NeeModelSubmitRecordBo bo);

    /**
     * 修改需求模型提交记录
     */
    Boolean updateByBo(NeeModelSubmitRecordBo bo);

    /**
     * 校验并批量删除需求模型提交记录信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
