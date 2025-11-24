package com.ruoyi.competition.jobs;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.competition.domain.BizIndicatorSystem;
import com.ruoyi.competition.domain.BizIndicatorSystemItem;
import com.ruoyi.competition.domain.BizModelScore;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.vo.ModelScoreDetailRespVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.mapper.BizIndicatorSystemItemMapper;
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.mapper.BizModelScoreMapper;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 模型计算分数任务
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class ModelCalcScoreJob {

    private final NeeSelectionModelInofBeforeMapper neeSelectionModelInofBeforeMapper;
    private final BizIndicatorSystemMapper bizIndicatorSystemMapper;
    private final BizIndicatorSystemItemMapper bizIndicatorSystemItemMapper;
    private final BizModelScoreMapper bizModelScoreMapper;

//    @Scheduled(cron = "0 */10 * * * ?")
    public void calcScore() {
        log.info("开始执行模型反馈评价的计算分数任务");

        List<NeeSelectionModelInofBefore> modelList = neeSelectionModelInofBeforeMapper.selectList();
        if (CollectionUtil.isEmpty(modelList)) {
            log.info("没有模型需要计算分数");
            return;
        }

        LambdaQueryWrapper<BizIndicatorSystem> lqw = new LambdaQueryWrapper<BizIndicatorSystem>();
        lqw.eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode());
        lqw.eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode());
        List<BizIndicatorSystem> bizIndicatorSystemList = bizIndicatorSystemMapper.selectList(lqw);
        if (CollectionUtil.isEmpty(bizIndicatorSystemList)) {
            log.info("没有正在生效的模型评价指标");
            return;
        }
        List<Long> systemIdList = bizIndicatorSystemList.stream().map(BizIndicatorSystem::getId).collect(Collectors.toList());
        List<BizIndicatorSystemItemVo> itemVoList = bizIndicatorSystemItemMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>().in(BizIndicatorSystemItem::getSystemId, systemIdList));

        for (NeeSelectionModelInofBefore model : modelList) {
            String belongingField = model.getBelongingField();
            BizIndicatorSystem indicatorSystem = bizIndicatorSystemList.stream().filter(item -> item.getModelField().contains(belongingField)).findFirst().orElse(null);
            if (indicatorSystem==null) {
                log.info("没有正在生效的模型评价指标");
                continue;
            }

            List<BizIndicatorSystemItemVo> applyItemVoList = itemVoList.stream().filter(item -> item.getSystemId().equals(indicatorSystem.getId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(applyItemVoList)) {
                log.info("指标 {} 没有详情信息", indicatorSystem.getId());
                continue;
            }

            BizModelScore oldModelScore = bizModelScoreMapper.selectOne(new LambdaQueryWrapper<BizModelScore>()
                .eq(BizModelScore::getModelId, model.getId())
                .orderByDesc(BizModelScore::getCreateTime)
                .last("limit 1")
            );
            Map<String, Object> resultMap = new HashMap<>();
            if (oldModelScore != null && oldModelScore.getSystemId().equals(indicatorSystem.getId()) && oldModelScore.getCheckScore()!=null) {
                resultMap = this.calc(model, applyItemVoList, true, oldModelScore);
            } else {
                resultMap = this.calc(model, applyItemVoList, false, null);
            }
            List<ModelScoreDetailRespVo.Level2_3NodeVO> level2_3List = (List<ModelScoreDetailRespVo.Level2_3NodeVO>) resultMap.get("level2_3");
            List<ModelScoreDetailRespVo.Level2NodeVO> level2List = (List<ModelScoreDetailRespVo.Level2NodeVO>) resultMap.get("level2");
            Double systemScore = (Double) resultMap.get("systemScore");
            Double checkScore = (Double) resultMap.get("checkScore");

            NeeSelectionModelInofBefore update = new NeeSelectionModelInofBefore();
            update.setId(model.getId());
            if (checkScore!=null) {
                update.setFeedbackScore(checkScore);
            } else {
                update.setFeedbackScore(systemScore);
            }
            neeSelectionModelInofBeforeMapper.updateById( update);

            BizModelScore bizModelScore = new BizModelScore();
            bizModelScore.setModelId(model.getId());
            bizModelScore.setSystemScore(systemScore);
            bizModelScore.setCheckScore(checkScore);
            bizModelScore.setNode2Json(JsonUtils.toJsonString(level2List));
            bizModelScore.setNode3Json(JsonUtils.toJsonString(level2_3List));
            bizModelScore.setBizType(IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode());
            bizModelScore.setDelFlag(CommonYesOrNoEnum.NO.getCode());
            bizModelScore.setSystemId(indicatorSystem.getId());
            bizModelScore.setCreateTime(new Date());
            bizModelScore.setCreateBy("admin");
            bizModelScoreMapper.insert(bizModelScore);

        }
    }


    /**
     * 计算分数
     * @param model
     * @param applyItemVoList
     * @return
     */
    private Map<String, Object> calc(NeeSelectionModelInofBefore model, List<BizIndicatorSystemItemVo> applyItemVoList, Boolean haveCheckScore, BizModelScore oldModelScore) {
        Map<String, Object> resultMap = this.getScoreMap(model, applyItemVoList, haveCheckScore, oldModelScore);
        return resultMap;
    }


    /**
     * 计算2-3级评分
     * @param model
     * @param list
     * @return
     */
    private Map<String, Object> getScoreMap(NeeSelectionModelInofBefore model, List<BizIndicatorSystemItemVo> list, Boolean haveCheckScore, BizModelScore oldModelScore) {
        Map<String, Object> resultMap = new HashMap<>();
        List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeList = new ArrayList<>();
        List<BizIndicatorSystemItemVo> level2List = list.stream().filter(s -> s.getNodeLevel() == 2L).collect(Collectors.toList());
        List<BizIndicatorSystemItemVo> level3List = list.stream().filter(s -> s.getNodeLevel() == 3L).collect(Collectors.toList());
        Double systemScore = 0D;
        Double finalSumScore= 0D;

        List<ModelScoreDetailRespVo.Level2_3NodeVO> oldLevel2_3List = new ArrayList<>();
        List<ModelScoreDetailRespVo.Level2NodeVO> oldLevel2List = new ArrayList<>();
        resultMap.put("checkScore", null);
        if (haveCheckScore) {
            Double checkScore = oldModelScore.getCheckScore();
            String node2Json = oldModelScore.getNode2Json();
            String node3Json = oldModelScore.getNode3Json();

            resultMap.put("checkScore", checkScore);
            oldLevel2_3List = JsonUtils.parseArray(node3Json, ModelScoreDetailRespVo.Level2_3NodeVO.class);
            oldLevel2List = JsonUtils.parseArray(node2Json, ModelScoreDetailRespVo.Level2NodeVO.class);
        }
        for (BizIndicatorSystemItemVo bizIndicatorSystemItemVo : level3List) {
            String nodeName = bizIndicatorSystemItemVo.getNodeName();
            Long nodeParent = bizIndicatorSystemItemVo.getNodeParent();
            // 权重
            Double indicatorWeight = bizIndicatorSystemItemVo.getIndicatorWeight();
            BizIndicatorSystemItemVo parentNode = list.stream().filter(s -> s.getId().equals(nodeParent)).findFirst().orElse(null);
            Double parentWeight = parentNode.getIndicatorWeight();

            ModelScoreDetailRespVo.Level3NodeVO level3Node = new ModelScoreDetailRespVo.Level3NodeVO();
            level3Node.setLevel3NodeName(nodeName);
            level3Node.setLevel3Node(bizIndicatorSystemItemVo.getId());
            level3Node.setParentNodeId(nodeParent);
            level3Node.setIndicatorWeight(indicatorWeight);
            level3Node.setSystemScore(systemScore);
            if (haveCheckScore) {
                level3Node.setCheckScore(this.getOldLevel3CheckScore(nodeName, parentNode.getNodeName(), oldLevel2_3List));
            } else {
                level3Node.setCheckScore(systemScore);
            }
            level3NodeList.add(level3Node);
            systemScore += parentWeight * indicatorWeight /100.0;
        }
        resultMap.put("systemScore", systemScore);
        if (haveCheckScore) {
            finalSumScore = oldModelScore.getCheckScore();
        } else {
            finalSumScore = systemScore;
        }

        resultMap.put("level2_3", this.convertToLevel2_3(level3NodeList, level2List, haveCheckScore));
        resultMap.put("level2", this.convertToLevel2(level3NodeList, level2List, finalSumScore, haveCheckScore));
        return resultMap;
    }

    private Double getOldLevel3CheckScore(String nodeName, String level2NodeName, List<ModelScoreDetailRespVo.Level2_3NodeVO> oldLevel2_3List) {
        ModelScoreDetailRespVo.Level2_3NodeVO level2_3NodeVO = oldLevel2_3List.stream().filter(s -> s.getLevel2NodeName().equals(level2NodeName)).findFirst().orElse(null);
        List<ModelScoreDetailRespVo.Level3NodeVO> level3Nodes = level2_3NodeVO.getLevel3Nodes();
        ModelScoreDetailRespVo.Level3NodeVO level3Node = level3Nodes.stream().filter(s -> s.getLevel3NodeName().equals(nodeName)).findFirst().orElse(null);
        return level3Node.getCheckScore();
    }

    private List<ModelScoreDetailRespVo.Level2NodeVO> convertToLevel2(List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeList, List<BizIndicatorSystemItemVo> level2List, Double finalScore, Boolean haveCheckScore) {
        List<ModelScoreDetailRespVo.Level2NodeVO> resultList = new ArrayList<>();
        Map<Long, List<ModelScoreDetailRespVo.Level3NodeVO>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(ModelScoreDetailRespVo.Level3NodeVO::getParentNodeId));
        for(Map.Entry<Long, List<ModelScoreDetailRespVo.Level3NodeVO> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<ModelScoreDetailRespVo.Level3NodeVO> childList = entry.getValue();
            ModelScoreDetailRespVo.Level2NodeVO level2NodeVO = new ModelScoreDetailRespVo.Level2NodeVO();
            level2NodeVO.setLevel2Node(level2NodeId);
            Double sumScore = childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getSystemScore).reduce(0D, Double::sum);
            Double checkScore = null;
            if (haveCheckScore) {
                checkScore = childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getCheckScore).reduce(0D, Double::sum);
            }
            BizIndicatorSystemItemVo bizIndicatorSystemItemVo = level2List.stream().filter(s -> s.getId().equals(level2NodeId)).findFirst().orElse(null);
            if (bizIndicatorSystemItemVo!=null) {
                level2NodeVO.setLevel2NodeName(bizIndicatorSystemItemVo.getNodeName());
                level2NodeVO.setIndicatorWeight(bizIndicatorSystemItemVo.getIndicatorWeight());
            }
            level2NodeVO.setSystemScore(sumScore);
            level2NodeVO.setCheckScore(checkScore);
            if (haveCheckScore) {
                level2NodeVO.setPercentage(new BigDecimal(checkScore).divide(new BigDecimal(finalScore),2, RoundingMode.HALF_UP));
            } else {
                level2NodeVO.setPercentage(new BigDecimal(sumScore).divide(new BigDecimal(finalScore),2, RoundingMode.HALF_UP));
            }
            resultList.add(level2NodeVO);
        }
        return resultList;
    }

    private List<ModelScoreDetailRespVo.Level2_3NodeVO> convertToLevel2_3(List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeList, List<BizIndicatorSystemItemVo> level2List, Boolean haveCheckScore) {
        List<ModelScoreDetailRespVo.Level2_3NodeVO> resultList = new ArrayList<>();
        Map<Long, List<ModelScoreDetailRespVo.Level3NodeVO>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(ModelScoreDetailRespVo.Level3NodeVO::getParentNodeId));
        for(Map.Entry<Long, List<ModelScoreDetailRespVo.Level3NodeVO> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<ModelScoreDetailRespVo.Level3NodeVO> childList = entry.getValue();
            ModelScoreDetailRespVo.Level2_3NodeVO level2_3NodeVO = new ModelScoreDetailRespVo.Level2_3NodeVO();
            level2_3NodeVO.setLevel2Node(level2NodeId);
            BizIndicatorSystemItemVo bizIndicatorSystemItemVo = level2List.stream().filter(s -> s.getId().equals(level2NodeId)).findFirst().orElse(null);
            if (bizIndicatorSystemItemVo!=null) {
                level2_3NodeVO.setLevel2NodeName(bizIndicatorSystemItemVo.getNodeName());
                level2_3NodeVO.setLevel2Weight(bizIndicatorSystemItemVo.getIndicatorWeight());
            }
            level2_3NodeVO.setLevel2systemScore(childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getSystemScore).reduce(0D, Double::sum));
            if (haveCheckScore) {
                level2_3NodeVO.setLevel2checkScore(childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getCheckScore).reduce(0D, Double::sum));
            }
            // 增加百分比
            this.addPercentage(childList, haveCheckScore);
            level2_3NodeVO.setLevel3Nodes(childList);
            resultList.add(level2_3NodeVO);
        }
        return resultList;
    }

    private void addPercentage(List<ModelScoreDetailRespVo.Level3NodeVO> childList, Boolean haveCheckScore) {
        if (haveCheckScore) {
            Double sumCheckScore = childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getCheckScore).reduce(0D, Double::sum);
            for (ModelScoreDetailRespVo.Level3NodeVO level3NodeVO : childList) {
                level3NodeVO.setPercentage(new BigDecimal(level3NodeVO.getCheckScore()).divide(new BigDecimal(sumCheckScore),2, RoundingMode.HALF_UP));
            }
        } else {
            Double sumSystemScore = childList.stream().map(ModelScoreDetailRespVo.Level3NodeVO::getSystemScore).reduce(0D, Double::sum);
            for (ModelScoreDetailRespVo.Level3NodeVO level3NodeVO : childList) {
                level3NodeVO.setPercentage(new BigDecimal(level3NodeVO.getSystemScore()).divide(new BigDecimal(sumSystemScore),2, RoundingMode.HALF_UP));
            }
        }
    }

    /**
     * 按照领域计算模型分数
     * @param modelField
     */
    public void calcScoreByModelField(String modelField, Boolean haveCheckScore) {
        log.info("开始执行模型反馈评价的计算分数任务");

        List<NeeSelectionModelInofBefore> modelList = neeSelectionModelInofBeforeMapper.selectList();
        if (CollectionUtil.isEmpty(modelList)) {
            log.info("没有模型需要计算分数");
            return;
        }

        LambdaQueryWrapper<BizIndicatorSystem> lqw = new LambdaQueryWrapper<BizIndicatorSystem>();
        lqw.eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode());
        lqw.eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode());
        lqw.eq(BizIndicatorSystem::getModelField, modelField);
        List<BizIndicatorSystem> bizIndicatorSystemList = bizIndicatorSystemMapper.selectList(lqw);
        if (CollectionUtil.isEmpty(bizIndicatorSystemList)) {
            log.info("没有正在生效的模型评价指标");
            return;
        }
        List<Long> systemIdList = bizIndicatorSystemList.stream().map(BizIndicatorSystem::getId).collect(Collectors.toList());
        List<BizIndicatorSystemItemVo> itemVoList = bizIndicatorSystemItemMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>().in(BizIndicatorSystemItem::getSystemId, systemIdList));

        for (NeeSelectionModelInofBefore model : modelList) {
            String belongingField = model.getBelongingField();
            BizIndicatorSystem indicatorSystem = bizIndicatorSystemList.stream().filter(item -> item.getModelField().contains(belongingField)).findFirst().orElse(null);
            if (indicatorSystem==null) {
                log.info("没有正在生效的模型评价指标");
                continue;
            }

            List<BizIndicatorSystemItemVo> applyItemVoList = itemVoList.stream().filter(item -> item.getSystemId().equals(indicatorSystem.getId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(applyItemVoList)) {
                log.info("指标 {} 没有详情信息", indicatorSystem.getId());
                continue;
            }
            Map<String, Object> resultMap = this.calc(model, applyItemVoList, haveCheckScore, null);
            List<ModelScoreDetailRespVo.Level2_3NodeVO> level2_3List = (List<ModelScoreDetailRespVo.Level2_3NodeVO>) resultMap.get("level2_3");
            List<ModelScoreDetailRespVo.Level2NodeVO> level2List = (List<ModelScoreDetailRespVo.Level2NodeVO>) resultMap.get("level2");
            Double systemScore = (Double) resultMap.get("systemScore");
            Double checkScore = (Double) resultMap.get("checkScore");

            NeeSelectionModelInofBefore update = new NeeSelectionModelInofBefore();
            update.setId(model.getId());
            update.setFeedbackScore(systemScore);
            neeSelectionModelInofBeforeMapper.updateById( update);

            BizModelScore bizModelScore = new BizModelScore();
            bizModelScore.setModelId(model.getId());
            bizModelScore.setSystemScore(systemScore);
            bizModelScore.setCheckScore(checkScore);
            bizModelScore.setNode2Json(JsonUtils.toJsonString(level2List));
            bizModelScore.setNode3Json(JsonUtils.toJsonString(level2_3List));
            bizModelScore.setBizType(IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode());
            bizModelScore.setDelFlag(CommonYesOrNoEnum.NO.getCode());
            bizModelScore.setSystemId(indicatorSystem.getId());
            bizModelScore.setCreateTime(new Date());
            bizModelScore.setCreateBy("admin");
            bizModelScoreMapper.insert(bizModelScore);

        }
    }
}
