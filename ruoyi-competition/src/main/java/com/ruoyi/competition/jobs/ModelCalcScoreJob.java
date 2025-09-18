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

    @Scheduled(cron = "0 */10 * * * ?")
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

            Map<String, Object> resultMap = this.calc(model, applyItemVoList);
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
    private Map<String, Object> calc(NeeSelectionModelInofBefore model, List<BizIndicatorSystemItemVo> applyItemVoList) {
        Map<String, Object> resultMap = this.getScoreMap(model, applyItemVoList);
        return resultMap;
    }

    /**
     * 计算2-3级评分
     * @param model
     * @param list
     * @return
     */
    private Map<String, Object> getScoreMap(NeeSelectionModelInofBefore model, List<BizIndicatorSystemItemVo> list) {
        Map<String, Object> resultMap = new HashMap<>();
        List<ModelScoreDetailRespVo.Level3Node> level3NodeList = new ArrayList<>();
        List<BizIndicatorSystemItemVo> level2List = list.stream().filter(s -> s.getNodeLevel() == 2L).collect(Collectors.toList());
        List<BizIndicatorSystemItemVo> level3List = list.stream().filter(s -> s.getNodeLevel() == 3L).collect(Collectors.toList());
        Double score = 0D;
        for (BizIndicatorSystemItemVo bizIndicatorSystemItemVo : level3List) {
            String nodeName = bizIndicatorSystemItemVo.getNodeName();
            Long nodeParent = bizIndicatorSystemItemVo.getNodeParent();
            // 权重
            Double indicatorWeight = bizIndicatorSystemItemVo.getIndicatorWeight();
            BizIndicatorSystemItemVo parentNode = list.stream().filter(s -> s.getId().equals(nodeParent)).findFirst().orElse(null);
            Double parentWeight = parentNode.getIndicatorWeight();

            ModelScoreDetailRespVo.Level3Node level3Node = new ModelScoreDetailRespVo.Level3Node();
            level3Node.setLevel3NodeName(nodeName);
            level3Node.setLevel3Node(bizIndicatorSystemItemVo.getId());
            level3Node.setParentNodeId(nodeParent);
            level3Node.setIndicatorWeight(indicatorWeight);
            level3Node.setSystemScore(0D);
            level3Node.setCheckScore(0D);

            level3Node.setSystemScore(score);
            level3Node.setCheckScore(score);
            level3NodeList.add(level3Node);
            score = parentWeight * indicatorWeight /100.0;
        }
        resultMap.put("systemScore", score);
        resultMap.put("checkScore", score);
        resultMap.put("level2_3", this.convertToLevel2_3(level3NodeList, level2List));
        resultMap.put("level2", this.convertToLevel2(level3NodeList, level2List, score));
        return resultMap;
    }

    private List<ModelScoreDetailRespVo.Level2NodeVO> convertToLevel2(List<ModelScoreDetailRespVo.Level3Node> level3NodeList, List<BizIndicatorSystemItemVo> level2List, Double finalScore) {
        List<ModelScoreDetailRespVo.Level2NodeVO> resultList = new ArrayList<>();
        Map<Long, List<ModelScoreDetailRespVo.Level3Node>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(ModelScoreDetailRespVo.Level3Node::getParentNodeId));
        for(Map.Entry<Long, List<ModelScoreDetailRespVo.Level3Node> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<ModelScoreDetailRespVo.Level3Node> childList = entry.getValue();
            ModelScoreDetailRespVo.Level2NodeVO level2NodeVO = new ModelScoreDetailRespVo.Level2NodeVO();
            level2NodeVO.setLevel2Node(level2NodeId);
            Double sumScore = childList.stream().map(ModelScoreDetailRespVo.Level3Node::getSystemScore).reduce(0D, Double::sum);
            BizIndicatorSystemItemVo bizIndicatorSystemItemVo = level2List.stream().filter(s -> s.getId().equals(level2NodeId)).findFirst().orElse(null);
            if (bizIndicatorSystemItemVo!=null) {
                level2NodeVO.setLevel2NodeName(bizIndicatorSystemItemVo.getNodeName());
                level2NodeVO.setIndicatorWeight(bizIndicatorSystemItemVo.getIndicatorWeight());
            }
            level2NodeVO.setScore(sumScore);
            level2NodeVO.setPercentage(new BigDecimal(sumScore).divide(new BigDecimal(finalScore),2, RoundingMode.HALF_UP));
            resultList.add(level2NodeVO);
        }
        return resultList;
    }

    private List<ModelScoreDetailRespVo.Level2_3NodeVO> convertToLevel2_3(List<ModelScoreDetailRespVo.Level3Node> level3NodeList, List<BizIndicatorSystemItemVo> level2List) {
        List<ModelScoreDetailRespVo.Level2_3NodeVO> resultList = new ArrayList<>();
        Map<Long, List<ModelScoreDetailRespVo.Level3Node>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(ModelScoreDetailRespVo.Level3Node::getParentNodeId));
        for(Map.Entry<Long, List<ModelScoreDetailRespVo.Level3Node> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<ModelScoreDetailRespVo.Level3Node> childList = entry.getValue();
            ModelScoreDetailRespVo.Level2_3NodeVO level2_3NodeVO = new ModelScoreDetailRespVo.Level2_3NodeVO();
            level2_3NodeVO.setLevel2Node(level2NodeId);
            BizIndicatorSystemItemVo bizIndicatorSystemItemVo = level2List.stream().filter(s -> s.getId().equals(level2NodeId)).findFirst().orElse(null);
            if (bizIndicatorSystemItemVo!=null) {
                level2_3NodeVO.setLevel2NodeName(bizIndicatorSystemItemVo.getNodeName());
                level2_3NodeVO.setLevel2Weight(bizIndicatorSystemItemVo.getIndicatorWeight());
            }
            level2_3NodeVO.setLevel2Score(childList.stream().map(ModelScoreDetailRespVo.Level3Node::getSystemScore).reduce(0D, Double::sum));
            level2_3NodeVO.setLevel3Nodes(childList);
            resultList.add(level2_3NodeVO);
        }
        return resultList;
    }
}
