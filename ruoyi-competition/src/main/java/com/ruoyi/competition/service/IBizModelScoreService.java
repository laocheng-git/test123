package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.bo.BizModelScoreBo;
import com.ruoyi.competition.domain.vo.BizModelScoreVo;
import com.ruoyi.competition.domain.vo.FeedbackEvaluationCompareVO;
import com.ruoyi.competition.domain.vo.ModelCorrectDetailVO;
import com.ruoyi.competition.domain.vo.ModelDetailVO;

import java.util.Collection;
import java.util.List;

/**
 * 模型评分Service接口
 *
 * @author ruoyi
 * @date 2025-09-17
 */
public interface IBizModelScoreService {

    /**
     * 查询模型评分
     */
    BizModelScoreVo queryById(Long id);

    /**
     * 查询模型评分列表
     */
    TableDataInfo<BizModelScoreVo> queryPageList(BizModelScoreBo bo, PageQuery pageQuery);

    /**
     * 查询模型评分列表
     */
    List<BizModelScoreVo> queryList(BizModelScoreBo bo);

    /**
     * 新增模型评分
     */
    Boolean insertByBo(BizModelScoreBo bo);

    /**
     * 修改模型评分
     */
    Boolean updateByBo(BizModelScoreBo bo);

    /**
     * 校验并批量删除模型评分信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    ModelDetailVO detail(Long id);

    Boolean correct(BizModelFeedbackEvaluationCorrectBo bo);

    FeedbackEvaluationCompareVO compare(Long[] ids);

    ModelCorrectDetailVO getCorrectInfo(Long id);
}
