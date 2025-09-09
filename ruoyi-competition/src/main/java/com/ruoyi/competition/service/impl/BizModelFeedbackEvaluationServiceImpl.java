package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluation;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluationItem;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationBo;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.bo.EvaluationCorrectItemDetailBo;
import com.ruoyi.competition.domain.bo.ModelFeedbackEvaluationCorrectItemBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.IndicatorClassEnum;
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.mapper.BizModelFeedbackEvaluationItemMapper;
import com.ruoyi.competition.mapper.BizModelFeedbackEvaluationMapper;
import com.ruoyi.competition.repository.IndicatorSystemItemRepository;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 模型反馈评价Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizModelFeedbackEvaluationServiceImpl implements IBizModelFeedbackEvaluationService {

    private final BizModelFeedbackEvaluationMapper baseMapper;
    private final BizModelFeedbackEvaluationItemMapper modelFeedbackEvaluationItemMapper;
    private final IndicatorSystemItemRepository systemItemRepository;
    private final BizIndicatorSystemMapper indicatorSystemMapper;

    private static Map<String, String> modelFieldMap = new HashMap<>();
    private static Map<String, String> techClassMap = new HashMap<>();

    static {
        modelFieldMap = convertDictDataToMap("indicator_field");
        techClassMap = convertDictDataToMap("indicator_tech_class");
    }

    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }
    /**
     * 查询模型反馈评价
     */
    @Override
    public BizModelFeedbackEvaluationVo queryById(Long id){
        BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo = baseMapper.selectVoById(id);

        List<BizModelFeedbackEvaluationItemVo> evaluationItemList = modelFeedbackEvaluationItemMapper.selectVoList(Wrappers.<BizModelFeedbackEvaluationItem>lambdaQuery()
            .eq(BizModelFeedbackEvaluationItem::getEvaluationId, id)
            .in(BizModelFeedbackEvaluationItem::getNodeLevel, Arrays.asList(2L,3L))
        );
        if (CollectionUtil.isEmpty(evaluationItemList)) {
            return bizModelFeedbackEvaluationVo;
        }


        // 质量
        bizModelFeedbackEvaluationVo.setQualityList(this.convertModelScoreLevel(evaluationItemList, IndicatorClassEnum.MODEL_QUALITY.getCode(), 3L));
        // 贡献度
        bizModelFeedbackEvaluationVo.setContributionList(this.convertModelScoreLevel(evaluationItemList, IndicatorClassEnum.MODEL_CONTRIBUTION.getCode(), 3L));
        // 逼真度
        bizModelFeedbackEvaluationVo.setFidelityList(this.convertModelScoreLevel(evaluationItemList, IndicatorClassEnum.MODEL_FIDELITY.getCode(), 3L));

        bizModelFeedbackEvaluationVo.setModelItemList(this.convertModelItemScoreLevel(evaluationItemList, 2L));

       /* Map<String, Object> scoreMap = this.convertModelMapScore(bizModelFeedbackEvaluationVo, evaluationItemList, 2L);
        Double finalScore = (Double) scoreMap.get("finalScore");
        List<ModelFeedbackEvaluationScoreVo> modelItemList = (List<ModelFeedbackEvaluationScoreVo>) scoreMap.get("scoreItem");
        // 模型反馈
        bizModelFeedbackEvaluationVo.setModelItemList(modelItemList);
        bizModelFeedbackEvaluationVo.setScore(finalScore);*/
        Long modelField = bizModelFeedbackEvaluationVo.getModelField();
        bizModelFeedbackEvaluationVo.setModelFieldDesc(modelFieldMap.get(modelField+""));
        Long techClass = bizModelFeedbackEvaluationVo.getTechClass();
        bizModelFeedbackEvaluationVo.setTechClassDesc(techClassMap.get(techClass+""));
        return bizModelFeedbackEvaluationVo;
    }

    private List<ModelFeedbackEvaluationScoreVo> convertModelItemScoreLevel(List<BizModelFeedbackEvaluationItemVo> itemVoList, long levelNum) {
        BizModelFeedbackEvaluationItemVo qualityItemVo = itemVoList.stream().filter(item -> item.getNodeLevel() == levelNum
                                                && item.getIndicatorClass() == IndicatorClassEnum.MODEL_QUALITY.getCode()).findFirst().orElse(null);
        BizModelFeedbackEvaluationItemVo contributionItemVo = itemVoList.stream().filter(item -> item.getNodeLevel() == levelNum
            && item.getIndicatorClass() == IndicatorClassEnum.MODEL_CONTRIBUTION.getCode()).findFirst().orElse(null);
        BizModelFeedbackEvaluationItemVo fidelityItemVo = itemVoList.stream().filter(item -> item.getNodeLevel() == levelNum
            && item.getIndicatorClass() == IndicatorClassEnum.MODEL_FIDELITY.getCode()).findFirst().orElse(null);

        List<ModelFeedbackEvaluationScoreVo> resultList = new ArrayList<>();
        if (qualityItemVo != null) {
            resultList.add(new ModelFeedbackEvaluationScoreVo().setTargetName(IndicatorClassEnum.MODEL_QUALITY.getMsg())
                .setPercentage(qualityItemVo.getIndicatorWeight()/100)
                .setIndicatorWeight(qualityItemVo.getIndicatorWeight())
                .setSystemScore(qualityItemVo.getSystemScore())
                .setCheckScore(qualityItemVo.getCheckScore())
                .setId(qualityItemVo.getId())
            );
        }
        if (contributionItemVo != null) {
            resultList.add(new ModelFeedbackEvaluationScoreVo().setTargetName(IndicatorClassEnum.MODEL_CONTRIBUTION.getMsg())
                .setPercentage(contributionItemVo.getIndicatorWeight()/100)
                .setIndicatorWeight(contributionItemVo.getIndicatorWeight())
                .setSystemScore(contributionItemVo.getSystemScore())
                .setCheckScore(contributionItemVo.getCheckScore())
                .setId(contributionItemVo.getId())
            );
        }
        if (fidelityItemVo != null) {
            resultList.add(new ModelFeedbackEvaluationScoreVo().setTargetName(IndicatorClassEnum.MODEL_FIDELITY.getMsg())
                .setPercentage(fidelityItemVo.getIndicatorWeight()/100)
                .setIndicatorWeight(fidelityItemVo.getIndicatorWeight())
                .setSystemScore(fidelityItemVo.getSystemScore())
                .setCheckScore(fidelityItemVo.getCheckScore())
                .setId(fidelityItemVo.getId())
            );
        }
        return resultList;
    }

    private Map<String, Object> convertModelMapScore(BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo, List<BizIndicatorSystemItemVo> itemVoList, long levelNum) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
            .filter(item -> item.getNodeLevel() == levelNum)
            .collect(Collectors.toList());

        List<ModelFeedbackEvaluationScoreVo> qualityList = bizModelFeedbackEvaluationVo.getQualityList();
        List<ModelFeedbackEvaluationScoreVo> contributionList = bizModelFeedbackEvaluationVo.getContributionList();
        List<ModelFeedbackEvaluationScoreVo> fidelityList = bizModelFeedbackEvaluationVo.getFidelityList();
        Double qualityScore = qualityList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        Double contributionScore = contributionList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        Double fidelityScore = fidelityList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        List<ModelFeedbackEvaluationScoreVo> resultList = list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            if ("模型质量".equals(item.getNodeName())) {
                scoreVo.setSystemScore(qualityScore);
            } else if ("模型贡献度".equals(item.getNodeName())) {
                scoreVo.setSystemScore(contributionScore);
            } else if ("模型逼真度".equals(item.getNodeName())) {
                scoreVo.setSystemScore(fidelityScore);
            }
            return scoreVo;
        }).collect(Collectors.toList());
        Double totalScore = resultList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        this.addPercentage(resultList, totalScore);
        Map<String, Object> map = new HashMap<>();
        map.put("finalScore", totalScore);
        map.put("scoreItem", resultList);
        return map;
    }

    private Map<String, Object> convertModelScoreMap(List<BizIndicatorSystemItemVo> itemVoList, long levelNum) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
            .filter(item -> item.getNodeLevel() == levelNum)
            .collect(Collectors.toList());
        List<ModelFeedbackEvaluationScoreVo> resultList = list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            scoreVo.setSystemScore(item.getIndicatorWeight());
            scoreVo.setPercentage(item.getIndicatorWeight()/100);
            return scoreVo;
        }).collect(Collectors.toList());
        Double totalScore = resultList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        Map<String, Object> map = new HashMap<>();
        map.put("finalScore", totalScore);
        map.put("scoreItem", resultList);
        return map;
    }

    private List<ModelFeedbackEvaluationNodeScoreVo> convertModelSystemScoreLevel(List<BizIndicatorSystemItemVo> systemItemVoList, Long indicatorClass, long levelNum) {
        List<BizIndicatorSystemItemVo> list = new ArrayList<>();
        if (levelNum == 2L) {
            list = systemItemVoList.stream()
                .filter(item -> indicatorClass!=null && item.getIndicatorClass() == indicatorClass)
                .collect(Collectors.toList());
        } else if (levelNum == 3L){
            list = systemItemVoList.stream()
                .filter(item -> item.getNodeLevel() == levelNum)
                .filter(item -> indicatorClass!=null && item.getIndicatorClass() == indicatorClass)
                .collect(Collectors.toList());
        }

        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.stream().map(item -> {
            ModelFeedbackEvaluationNodeScoreVo scoreVo = new ModelFeedbackEvaluationNodeScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            scoreVo.setScore(item.getIndicatorWeight());
            scoreVo.setPercentage(item.getIndicatorWeight() /100);
            scoreVo.setNodeId(item.getId());
            scoreVo.setNodeName(item.getNodeName());
            scoreVo.setIndicatorClass(indicatorClass);
            scoreVo.setParentNodeId(item.getNodeParent());
            return scoreVo;
        }).collect(Collectors.toList());
    }

    private List<ModelFeedbackEvaluationScoreVo> convertModelScoreLevel(List<BizModelFeedbackEvaluationItemVo> evaluationItemList, Long indicatorClass, long levelNum) {
        List<BizModelFeedbackEvaluationItemVo> list = evaluationItemList.stream()
            .filter(item -> item.getNodeLevel() == levelNum)
            .filter(item -> item.getIndicatorClass() == indicatorClass)
            .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        BizModelFeedbackEvaluationItemVo itemVo = evaluationItemList.stream()
            .filter(item -> item.getNodeLevel() == levelNum-1)
            .filter(item -> item.getIndicatorClass() == indicatorClass)
            .findFirst().get();
        return list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            scoreVo.setId(item.getId());
            scoreVo.setSystemScore(item.getSystemScore()!=null?item.getSystemScore():item.getSystemScore());
            scoreVo.setCheckScore(item.getCheckScore()!=null?item.getCheckScore():item.getSystemScore());
            scoreVo.setPercentage(item.getIndicatorWeight() /100);
            return scoreVo;
        }).collect(Collectors.toList());
    }

    private List<ModelFeedbackEvaluationScoreVo> convertModelScore(BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo, List<BizIndicatorSystemItemVo> itemVoList, long levelNum) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
                                            .filter(item -> item.getNodeLevel() == levelNum)
                                            .collect(Collectors.toList());

        List<ModelFeedbackEvaluationScoreVo> qualityList = bizModelFeedbackEvaluationVo.getQualityList();
        List<ModelFeedbackEvaluationScoreVo> contributionList = bizModelFeedbackEvaluationVo.getContributionList();
        List<ModelFeedbackEvaluationScoreVo> fidelityList = bizModelFeedbackEvaluationVo.getFidelityList();
        Double qualityScore = qualityList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        Double contributionScore = contributionList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        Double fidelityScore = fidelityList.stream().map(ModelFeedbackEvaluationScoreVo::getSystemScore).reduce(0D, Double::sum);
        List<ModelFeedbackEvaluationScoreVo> resultList = list.stream().map(item -> {
            ModelFeedbackEvaluationScoreVo scoreVo = new ModelFeedbackEvaluationScoreVo();
            scoreVo.setTargetName(item.getNodeName());
            scoreVo.setIndicatorWeight(item.getIndicatorWeight());
            if ("模型质量".equals(item.getNodeName())) {
                scoreVo.setSystemScore(qualityScore);
            } else if ("模型贡献度".equals(item.getNodeName())) {
                scoreVo.setSystemScore(contributionScore);
            } else if ("模型逼真度".equals(item.getNodeName())) {
                scoreVo.setSystemScore(fidelityScore);
            }
            return scoreVo;
        }).collect(Collectors.toList());
        return resultList;
    }

    private void addPercentage(List<ModelFeedbackEvaluationScoreVo> resultList, Double totalScore) {
        for (ModelFeedbackEvaluationScoreVo modelFeedbackEvaluationScoreVo : resultList) {
            modelFeedbackEvaluationScoreVo.setPercentage(modelFeedbackEvaluationScoreVo.getSystemScore() / totalScore * 100);
        }
    }

    /**
     * 查询模型反馈评价列表
     */
    @Override
    public TableDataInfo<BizModelFeedbackEvaluationVo> queryPageList(BizModelFeedbackEvaluationBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizModelFeedbackEvaluation> lqw = buildQueryWrapper(bo);
        Page<BizModelFeedbackEvaluationVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if (result !=null && result.getTotal()>0) {
            List<BizModelFeedbackEvaluationVo> records = result.getRecords();
            for (BizModelFeedbackEvaluationVo record : records) {
                record.setModelFieldDesc(modelFieldMap.get(record.getModelField()+""));
                record.setDeptName(techClassMap.get(record.getTechClass()+""));
            }
        }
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

    @Override
    public List<BizModelFeedbackEvaluationVo> queryListByField(Long modelFieldVal) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluation>()
            .eq(BizModelFeedbackEvaluation::getModelField, modelFieldVal));
    }

    @Override
    public void updateById(BizModelFeedbackEvaluation update) {
        baseMapper.updateById(update);
    }

    /**
     * 人工校正分数
     *
     * @param bo
     * @return
     */
    @Override
    public Boolean correct(BizModelFeedbackEvaluationCorrectBo bo) {
        Long id = bo.getId();
        List<BizModelFeedbackEvaluationItemVo> bfeedbackEvaluationItemList = modelFeedbackEvaluationItemMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluationItem>()
                                                                                .eq(BizModelFeedbackEvaluationItem::getEvaluationId, id));
        if (CollectionUtils.isEmpty(bfeedbackEvaluationItemList)) {
            throw new ValidateParamException("评价项不能为空");
        }
        Double score = bo.getScore();
        if (score == null) {
            throw new ValidateParamException("分数不能为空");
        }
        if (score < 0 || score > 100) {
            throw new ValidateParamException("分数必须在0-100之间");
        }
        ModelFeedbackEvaluationCorrectItemBo qualityData = bo.getQualityData();
        ModelFeedbackEvaluationCorrectItemBo contributionData = bo.getContributionData();
        ModelFeedbackEvaluationCorrectItemBo realismData = bo.getRealismData();

        if (qualityData==null && contributionData==null && realismData==null) {
            throw new ValidateParamException("参数不能为空");
        }

        this.validateDetailData(qualityData, bfeedbackEvaluationItemList);
        this.validateDetailData(contributionData, bfeedbackEvaluationItemList);
        this.validateDetailData(realismData, bfeedbackEvaluationItemList);

        // 保存评价数据
        this.saveEvaluationData(bo);
        return true;
    }

    /**
     * 对比分析
     *
     * @param ids
     * @return
     */
    @Override
    public FeedbackEvaluationCompareVO compare(String ids) {
        if(ids==null) {
            throw new ValidateParamException("参数不能为空");
        }
        String[] idArr = ids.split(",");
        List<BizModelFeedbackEvaluationVo> evaluationVoList = baseMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluation>().in(BizModelFeedbackEvaluation::getId, idArr));
        if (CollectionUtil.isEmpty(evaluationVoList)) {
            throw new ValidateParamException("参数不能为空");
        }
        long count = evaluationVoList.stream().map(BizModelFeedbackEvaluationVo::getSystemId).distinct().count();
        if (count>1) {
                throw new ValidateParamException("对比分析只能对比同一领域的反馈评价结果");
        }

        List<BizModelFeedbackEvaluationItemVo> evaluationItemVoList
            = modelFeedbackEvaluationItemMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluationItem>()
                 .eq(BizModelFeedbackEvaluationItem::getNodeLevel, 3L)
                 .in(BizModelFeedbackEvaluationItem::getEvaluationId, idArr));

        FeedbackEvaluationCompareVO evaluationCompareVO = new FeedbackEvaluationCompareVO();
        evaluationCompareVO.setBaseItems(this.convertBaseItems(evaluationVoList));
        evaluationCompareVO.setScoreItems(this.convertScoreItems(evaluationVoList));
        evaluationCompareVO.setQualityItemList(this.convertDataItems(evaluationVoList, evaluationItemVoList,IndicatorClassEnum.MODEL_QUALITY.getCode()));
        evaluationCompareVO.setContributionItemList(this.convertDataItems(evaluationVoList, evaluationItemVoList,IndicatorClassEnum.MODEL_CONTRIBUTION.getCode()));
        evaluationCompareVO.setRealismItemList(this.convertDataItems(evaluationVoList, evaluationItemVoList,IndicatorClassEnum.MODEL_FIDELITY.getCode()));

        return evaluationCompareVO;
    }

    /**
     * 自动计算分数
     *
     * @param id
     */
    @Override
    public void calcScore(Long id, LoginUser loginUser) {
        BizIndicatorSystemVo bizIndicatorSystemVo = indicatorSystemMapper.selectVoById(id);
        String modelField = bizIndicatorSystemVo.getModelField();
        List<BizModelFeedbackEvaluationVo> bizModelFeedbackEvaluationVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluation>().in(BizModelFeedbackEvaluation::getModelField, modelField));
        if (CollectionUtil.isEmpty(bizModelFeedbackEvaluationVos)) {
            log.info("不存在类型的数据");
            return;
        }
        for (BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo : bizModelFeedbackEvaluationVos) {
            Long systemId = bizIndicatorSystemVo.getId();
            BizModelFeedbackEvaluation update = new BizModelFeedbackEvaluation();
            update.setId(bizModelFeedbackEvaluationVo.getId());
            update.setSystemId(systemId);

            List<BizIndicatorSystemItemVo> evaluationItemList = systemItemRepository.selectListBySystemId(systemId);
//            List<ModelFeedbackEvaluationNodeScoreVo> scoreList = this.convertModelSystemScoreLevel(evaluationItemList, null, 2L);
            List<ModelFeedbackEvaluationNodeScoreVo> qualityList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_QUALITY.getCode());
            List<ModelFeedbackEvaluationNodeScoreVo> contributionList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_CONTRIBUTION.getCode());
            List<ModelFeedbackEvaluationNodeScoreVo> fidelityList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_FIDELITY.getCode());

            if (CollectionUtil.isNotEmpty(qualityList)) {
                List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                for (ModelFeedbackEvaluationNodeScoreVo scoreVo : qualityList) {
                    BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                    item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                    item.setCheckScore(scoreVo.getScore());
                    item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                    item.setCreateBy(loginUser.getUsername());
                    item.setCreateTime(new Date());
                    item.setIndicatorClass(IndicatorClassEnum.MODEL_QUALITY.getCode());
                    batchInsertList.add( item);
                }
                modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
            }
            if (CollectionUtil.isNotEmpty(contributionList)) {
                List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                for (ModelFeedbackEvaluationNodeScoreVo scoreVo : contributionList) {
                    BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                    item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                    item.setCheckScore(scoreVo.getScore());
                    item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                    item.setCreateBy(loginUser.getUsername());
                    item.setCreateTime(new Date());
                    item.setIndicatorClass(IndicatorClassEnum.MODEL_CONTRIBUTION.getCode());
                    batchInsertList.add( item);
                }
                modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
            }
            if (CollectionUtil.isNotEmpty(fidelityList)) {
                List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                for (ModelFeedbackEvaluationNodeScoreVo scoreVo : fidelityList) {
                    BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                    item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                    item.setCheckScore(scoreVo.getScore());
                    item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                    item.setCreateBy(loginUser.getUsername());
                    item.setCreateTime(new Date());
                    item.setIndicatorClass(IndicatorClassEnum.MODEL_FIDELITY.getCode());
                    batchInsertList.add( item);
                }
                modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
            }
            update.setScore(100D);
            update.setCheckScore(100D);
            baseMapper.updateById(update);
        }
    }

    /**
     * 计算分数
     */
    @Override
    public void autoCalcScore() {
        List<BizModelFeedbackEvaluationVo> bizModelFeedbackEvaluationVos = baseMapper.selectVoList(new LambdaQueryWrapper<BizModelFeedbackEvaluation>()
            .isNull(BizModelFeedbackEvaluation::getScore));
        if (CollectionUtil.isEmpty(bizModelFeedbackEvaluationVos)) {
            log.info("不存在类型的数据");
            return;
        }
        Map<Long, List<BizModelFeedbackEvaluationVo>> collect = bizModelFeedbackEvaluationVos.stream().collect(Collectors.groupingBy(BizModelFeedbackEvaluationVo::getSystemId));
        for (Map.Entry<Long, List<BizModelFeedbackEvaluationVo>> entry : collect.entrySet()) {
            Long systemId = entry.getKey();
            List<BizModelFeedbackEvaluationVo> evaluationVoList = entry.getValue();
            BizIndicatorSystemVo bizIndicatorSystemVo = indicatorSystemMapper.selectVoById(systemId);
            String modelField = bizIndicatorSystemVo.getModelField();

            for (BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo : evaluationVoList) {
                BizModelFeedbackEvaluation update = new BizModelFeedbackEvaluation();
                update.setId(bizModelFeedbackEvaluationVo.getId());
                update.setSystemId(systemId);

                List<BizIndicatorSystemItemVo> evaluationItemList = systemItemRepository.selectListBySystemId(systemId);
//            List<ModelFeedbackEvaluationNodeScoreVo> scoreList = this.convertModelSystemScoreLevel(evaluationItemList, null, 2L);
                List<ModelFeedbackEvaluationNodeScoreVo> qualityList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_QUALITY.getCode());
                List<ModelFeedbackEvaluationNodeScoreVo> contributionList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_CONTRIBUTION.getCode());
                List<ModelFeedbackEvaluationNodeScoreVo> fidelityList = this.convertModelSystemScoreClass(evaluationItemList, IndicatorClassEnum.MODEL_FIDELITY.getCode());

                if (CollectionUtil.isNotEmpty(qualityList)) {
                    List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                    for (ModelFeedbackEvaluationNodeScoreVo scoreVo : qualityList) {
                        BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                        item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                        item.setCheckScore(scoreVo.getScore());
                        item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                        item.setCreateBy("admin");
                        item.setCreateTime(new Date());
                        item.setIndicatorClass(IndicatorClassEnum.MODEL_QUALITY.getCode());
                        batchInsertList.add( item);
                    }
                    modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
                }
                if (CollectionUtil.isNotEmpty(contributionList)) {
                    List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                    for (ModelFeedbackEvaluationNodeScoreVo scoreVo : contributionList) {
                        BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                        item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                        item.setCheckScore(scoreVo.getScore());
                        item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                        item.setCreateBy("admin");
                        item.setCreateTime(new Date());
                        item.setIndicatorClass(IndicatorClassEnum.MODEL_CONTRIBUTION.getCode());
                        batchInsertList.add( item);
                    }
                    modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
                }
                if (CollectionUtil.isNotEmpty(fidelityList)) {
                    List<BizModelFeedbackEvaluationItem> batchInsertList = new ArrayList<>();
                    for (ModelFeedbackEvaluationNodeScoreVo scoreVo : fidelityList) {
                        BizModelFeedbackEvaluationItem item = BeanUtil.copyProperties(scoreVo, BizModelFeedbackEvaluationItem.class);
                        item.setEvaluationId(bizModelFeedbackEvaluationVo.getId());
                        item.setCheckScore(scoreVo.getScore());
                        item.setDelFlag(DelFlagEnum.NORMAL.getCode());
                        item.setCreateBy("admin");
                        item.setCreateTime(new Date());
                        item.setIndicatorClass(IndicatorClassEnum.MODEL_FIDELITY.getCode());
                        batchInsertList.add( item);
                    }
                    modelFeedbackEvaluationItemMapper.insertBatch(batchInsertList);
                }
                update.setScore(100D);
                update.setCheckScore(100D);
                baseMapper.updateById(update);
            }
        }


    }

    private List<ModelFeedbackEvaluationNodeScoreVo> convertModelSystemScoreClass(List<BizIndicatorSystemItemVo> evaluationItemList, Long indicatorClass) {
        List<ModelFeedbackEvaluationNodeScoreVo> list1 = this.convertModelSystemScoreLevel(evaluationItemList, indicatorClass, 3L);
        List<ModelFeedbackEvaluationNodeScoreVo> list2 = this.convertModelSystemScoreLevel(evaluationItemList, indicatorClass, 2L);
        List<ModelFeedbackEvaluationNodeScoreVo> resultList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(list1)) {
            resultList.addAll(list1);
        }
        if (CollectionUtil.isNotEmpty(list2)) {
            resultList.addAll(list2);
        }
        if (CollectionUtil.isNotEmpty(resultList)) {
            return resultList;
        }
        return null;
    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem> convertDataItems(List<BizModelFeedbackEvaluationVo> evaluationVoList,
                                                                                                 List<BizModelFeedbackEvaluationItemVo> evaluationItemVoList,
                                                                                                 Long indicatorClass) {

        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem> resultList = new ArrayList<>();

        Map<String,List<BizModelFeedbackEvaluationItemVo>> evaluationItemMap = evaluationItemVoList.stream()
            .filter(item -> item.getIndicatorClass().equals(indicatorClass))
            .collect(Collectors.groupingBy(BizModelFeedbackEvaluationItemVo::getNodeName));
        for(Map.Entry<String, List<BizModelFeedbackEvaluationItemVo>> entry : evaluationItemMap.entrySet()){
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem dataItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem();
            String nodeName = entry.getKey();
            dataItem.setNodeName(nodeName);

            List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail> detailList = new ArrayList<>();
            List<BizModelFeedbackEvaluationItemVo> itemVoList = entry.getValue();
            for (BizModelFeedbackEvaluationItemVo bizModelFeedbackEvaluationItemVo : itemVoList) {
                Long systemId = bizModelFeedbackEvaluationItemVo.getSystemId();
                Double systemScore = bizModelFeedbackEvaluationItemVo.getSystemScore();
                Double checkScore = bizModelFeedbackEvaluationItemVo.getCheckScore();
                BizModelFeedbackEvaluationVo bizModelFeedbackEvaluationVo = evaluationVoList.stream().filter(item -> item.getSystemId().equals(systemId)).findFirst().orElse(null);
                detailList.add(new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail(bizModelFeedbackEvaluationVo.getName(), checkScore!=null?checkScore:systemScore));
            }
            dataItem.setDetailList(detailList);
            resultList.add(dataItem);
        }
        return resultList;

    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem> convertScoreItems(List<BizModelFeedbackEvaluationVo> evaluationVoList) {
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem> resultList = new ArrayList<>();
        for (BizModelFeedbackEvaluationVo evaluationVo : evaluationVoList) {
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem scoreItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem();
            scoreItem.setName(evaluationVo.getName());
            scoreItem.setSocre(evaluationVo.getScore());
            resultList.add(scoreItem);
        }
        return resultList;
    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem> convertBaseItems(List<BizModelFeedbackEvaluationVo> evaluationVoList) {
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem> baseItems = new ArrayList<>();
        for (BizModelFeedbackEvaluationVo evaluationVo : evaluationVoList) {
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem baseItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem();
            BeanUtil.copyProperties(evaluationVo, baseItem);
            baseItem.setModelFieldDesc(modelFieldMap.get(evaluationVo.getModelField()+""));
            baseItem.setTechClassDesc(techClassMap.get(evaluationVo.getTechClass()+""));
            baseItems.add(baseItem);
        }
        return baseItems;
    }

    private void saveEvaluationData(BizModelFeedbackEvaluationCorrectBo bo) {
        Long id = bo.getId();
        Double score = bo.getScore();
        BizModelFeedbackEvaluation update = new BizModelFeedbackEvaluation();
        update.setId(id);
        update.setScore(score);
        baseMapper.updateById(update);

        ModelFeedbackEvaluationCorrectItemBo qualityData = bo.getQualityData();
        ModelFeedbackEvaluationCorrectItemBo contributionData = bo.getContributionData();
        ModelFeedbackEvaluationCorrectItemBo realismData = bo.getRealismData();

        this.saveDetailData(qualityData);
        this.saveDetailData(contributionData);
        this.saveDetailData(realismData);

    }

    private void saveDetailData(ModelFeedbackEvaluationCorrectItemBo qualityData) {
        if (qualityData==null) {
            return;
        }
        modelFeedbackEvaluationItemMapper.update(null, new LambdaUpdateWrapper<BizModelFeedbackEvaluationItem>()
            .set(BizModelFeedbackEvaluationItem::getCheckScore, qualityData.getCheckScore())
            .eq(BizModelFeedbackEvaluationItem::getId, qualityData.getId()));

        List<EvaluationCorrectItemDetailBo> detailList = qualityData.getDetailList();
        for (EvaluationCorrectItemDetailBo itemDetailBo : detailList) {
            modelFeedbackEvaluationItemMapper.update(null, new LambdaUpdateWrapper<BizModelFeedbackEvaluationItem>()
                .set(BizModelFeedbackEvaluationItem::getCheckScore, itemDetailBo.getCheckScore())
                .eq(BizModelFeedbackEvaluationItem::getId, itemDetailBo.getId()));
        }
    }

    private void validateDetailData(ModelFeedbackEvaluationCorrectItemBo qualityData, List<BizModelFeedbackEvaluationItemVo> bfeedbackEvaluationItemList) {
        if (qualityData!=null) {
            List<EvaluationCorrectItemDetailBo> detailList = qualityData.getDetailList();
            for (EvaluationCorrectItemDetailBo itemDetailBo : detailList) {
                BizModelFeedbackEvaluationItemVo dataBaseData = bfeedbackEvaluationItemList.stream().filter(item -> item.getId().equals(itemDetailBo.getId())).findFirst().orElse(null);
                if (dataBaseData == null) {
                    throw new ValidateParamException("评价项不存在");
                }
                if (!itemDetailBo.getSystemScore().equals(dataBaseData.getSystemScore())) {
                    throw new ValidateParamException("系统分数不一致");
                }
                if (itemDetailBo.getCheckScore() == null) {
                    throw new ValidateParamException("检查分数不能为空");
                }
                if (itemDetailBo.getCheckScore() > dataBaseData.getSystemScore()) {
                    throw new ValidateParamException("检查分数不能大于系统分数");
                }
            }
        }
    }
}
