package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluation;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationBo;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationVo;
import com.ruoyi.competition.domain.vo.FeedbackEvaluationCompareVO;

import java.util.Collection;
import java.util.List;

/**
 * 模型反馈评价Service接口
 *
 * @author ruoyi
 * @date 2025-08-26
 */
public interface IBizModelFeedbackEvaluationService {

    /**
     * 查询模型反馈评价
     */
    BizModelFeedbackEvaluationVo queryById(Long id);

    /**
     * 查询模型反馈评价列表
     */
    TableDataInfo<BizModelFeedbackEvaluationVo> queryPageList(BizModelFeedbackEvaluationBo bo, PageQuery pageQuery);

    /**
     * 查询模型反馈评价列表
     */
    List<BizModelFeedbackEvaluationVo> queryList(BizModelFeedbackEvaluationBo bo);

    /**
     * 新增模型反馈评价
     */
    Boolean insertByBo(BizModelFeedbackEvaluationBo bo);

    /**
     * 修改模型反馈评价
     */
    Boolean updateByBo(BizModelFeedbackEvaluationBo bo);

    /**
     * 校验并批量删除模型反馈评价信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizModelFeedbackEvaluationVo> queryListByField(Long modelFieldVal);

    void updateById(BizModelFeedbackEvaluation evaluationUpdate);

    /**
     * 人工校正分数
     * @param bo
     * @return
     */
    Boolean correct(BizModelFeedbackEvaluationCorrectBo bo);

    /**
     * 对比分析
     * @param ids
     * @return
     */
    FeedbackEvaluationCompareVO compare(String ids);

    /**
     * 自动计算分数
     * @param id
     */
    void calcScore(Long id, LoginUser loginUser);

    /**
     * 计算分数
     */
    void autoCalcScore();
}
