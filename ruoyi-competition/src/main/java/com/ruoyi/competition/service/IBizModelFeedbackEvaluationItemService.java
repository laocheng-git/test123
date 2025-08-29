package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizModelFeedbackEvaluationItem;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationItemVo;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationItemBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 模型反馈评价明细Service接口
 *
 * @author ruoyi
 * @date 2025-08-27
 */
public interface IBizModelFeedbackEvaluationItemService {

    /**
     * 查询模型反馈评价明细
     */
    BizModelFeedbackEvaluationItemVo queryById(Long id);

    /**
     * 查询模型反馈评价明细列表
     */
    TableDataInfo<BizModelFeedbackEvaluationItemVo> queryPageList(BizModelFeedbackEvaluationItemBo bo, PageQuery pageQuery);

    /**
     * 查询模型反馈评价明细列表
     */
    List<BizModelFeedbackEvaluationItemVo> queryList(BizModelFeedbackEvaluationItemBo bo);

    /**
     * 新增模型反馈评价明细
     */
    Boolean insertByBo(BizModelFeedbackEvaluationItemBo bo);

    /**
     * 修改模型反馈评价明细
     */
    Boolean updateByBo(BizModelFeedbackEvaluationItemBo bo);

    /**
     * 校验并批量删除模型反馈评价明细信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    void saveBatch(List<BizModelFeedbackEvaluationItem> addItemList);

    void deleteByEvaluationId(Long evaluationId);
}
