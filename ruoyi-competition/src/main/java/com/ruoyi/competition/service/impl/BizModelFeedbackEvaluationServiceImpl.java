package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluation;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationVo;
import com.ruoyi.competition.domain.vo.ModelFeedbackEvaluationScoreVo;
import com.ruoyi.competition.enums.IndicatorClassEnum;
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.mapper.BizModelFeedbackEvaluationMapper;
import com.ruoyi.competition.repository.IndicatorSystemItemRepository;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模型反馈评价Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@RequiredArgsConstructor
@Service
public class BizModelFeedbackEvaluationServiceImpl implements IBizModelFeedbackEvaluationService {

    private final BizModelFeedbackEvaluationMapper baseMapper;
    private final BizIndicatorSystemMapper indicatorSystemMapper;
    private final IndicatorSystemItemRepository systemItemRepository;

    /**
     * 查询模型反馈评价
     */
    @Override
    public BizModelFeedbackEvaluationVo queryById(Long id){
        BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo = baseMapper.selectVoById(id);

        Long systemId = bizModelFeedbackEvaluationVo.getSystemId();
        BizIndicatorSystemVo bizIndicatorSystemVo = indicatorSystemMapper.selectVoById(systemId);
        List<BizIndicatorSystemItemVo> itemVoList = systemItemRepository.selectListBySystemId(systemId);


        // 模型反馈
        bizModelFeedbackEvaluationVo.setModelItemList(this.convertModelScore(itemVoList, 2L));
        // 质量
        bizModelFeedbackEvaluationVo.setQualityList(this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_QUALITY.getCode(), 3L));
        // 贡献度
        bizModelFeedbackEvaluationVo.setContributionList(this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_CONTRIBUTION.getCode(), 3L));
        // 逼真度
        bizModelFeedbackEvaluationVo.setFidelityList(this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_FIDELITY.getCode(), 3L));


        return bizModelFeedbackEvaluationVo;
    }

    private List<ModelFeedbackEvaluationScoreVo> convertModelScoreLevel(List<BizIndicatorSystemItemVo> itemVoList, Long indicatorClass, long levelNum) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
            .filter(item -> item.getNodeLevel() == levelNum)
            .filter(item -> item.getIndicatorClass() == indicatorClass)
            .collect(Collectors.toList());
        return list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            scoreVo.setScore(item.getIndicatorWeight()*1);
            return scoreVo;
        }).collect(Collectors.toList());
    }

    private List<ModelFeedbackEvaluationScoreVo> convertModelScore(List<BizIndicatorSystemItemVo> itemVoList, long levelNum) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
                                            .filter(item -> item.getNodeLevel() == levelNum)
                                            .collect(Collectors.toList());
        return list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            scoreVo.setScore(item.getIndicatorWeight()*1);
            return scoreVo;
        }).collect(Collectors.toList());
    }

    /**
     * 查询模型反馈评价列表
     */
    @Override
    public TableDataInfo<BizModelFeedbackEvaluationVo> queryPageList(BizModelFeedbackEvaluationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizModelFeedbackEvaluation> lqw = buildQueryWrapper(bo);
        Page<BizModelFeedbackEvaluationVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型反馈评价列表
     */
    @Override
    public List<BizModelFeedbackEvaluationVo> queryList(BizModelFeedbackEvaluationBo bo) {
        LambdaQueryWrapper<BizModelFeedbackEvaluation> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizModelFeedbackEvaluation> buildQueryWrapper(BizModelFeedbackEvaluationBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizModelFeedbackEvaluation> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), BizModelFeedbackEvaluation::getName, bo.getName());
        lqw.eq(bo.getModelField() != null, BizModelFeedbackEvaluation::getModelField, bo.getModelField());
        lqw.eq(bo.getTechClass() != null, BizModelFeedbackEvaluation::getTechClass, bo.getTechClass());
        lqw.eq(bo.getRegistTime() != null, BizModelFeedbackEvaluation::getRegistTime, bo.getRegistTime());
        lqw.eq(bo.getSubmitUserId() != null, BizModelFeedbackEvaluation::getSubmitUserId, bo.getSubmitUserId());
        lqw.like(StringUtils.isNotBlank(bo.getSubmitUserName()), BizModelFeedbackEvaluation::getSubmitUserName, bo.getSubmitUserName());
        lqw.eq(StringUtils.isNotBlank(bo.getWorkPlace()), BizModelFeedbackEvaluation::getWorkPlace, bo.getWorkPlace());
        lqw.eq(StringUtils.isNotBlank(bo.getPhone()), BizModelFeedbackEvaluation::getPhone, bo.getPhone());
        lqw.eq(bo.getScore() != null, BizModelFeedbackEvaluation::getScore, bo.getScore());
        lqw.eq(StringUtils.isNotBlank(bo.getScoreJson()), BizModelFeedbackEvaluation::getScoreJson, bo.getScoreJson());
        lqw.like(StringUtils.isNotBlank(bo.getDeptName()), BizModelFeedbackEvaluation::getDeptName, bo.getDeptName());
        lqw.eq(bo.getCheckScore() != null, BizModelFeedbackEvaluation::getCheckScore, bo.getCheckScore());
        return lqw;
    }

    /**
     * 新增模型反馈评价
     */
    @Override
    public Boolean insertByBo(BizModelFeedbackEvaluationBo bo) {
        BizModelFeedbackEvaluation add = BeanUtil.toBean(bo, BizModelFeedbackEvaluation.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型反馈评价
     */
    @Override
    public Boolean updateByBo(BizModelFeedbackEvaluationBo bo) {
        BizModelFeedbackEvaluation update = BeanUtil.toBean(bo, BizModelFeedbackEvaluation.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizModelFeedbackEvaluation entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型反馈评价
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
