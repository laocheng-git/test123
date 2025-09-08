package com.ruoyi.competition.facade;

import cn.hutool.core.collection.CollectionUtil;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluation;
import com.ruoyi.competition.domain.BizModelFeedbackEvaluationItem;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.IndicatorClassEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.service.IBizIndicatorSystemItemService;
import com.ruoyi.competition.service.IBizIndicatorSystemService;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationItemService;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class IndicatorSystemFacadeService {

    private final IBizIndicatorSystemService bizIndicatorSystemService;
    private final IBizIndicatorSystemItemService bizIndicatorSystemItemService;
    private final IBizModelFeedbackEvaluationService bizModelFeedbackEvaluationService;
    private final IBizModelFeedbackEvaluationItemService bizModelFeedbackEvaluationItemService;


    /**
     * 给模型进行打分
     */
    public void scoreModel(Long systemId, LoginUser loginUser) {
        BizIndicatorSystemVo bizIndicatorSystemVo = bizIndicatorSystemService.queryById(systemId);
        if (bizIndicatorSystemVo == null) {
            throw new RuntimeException("指标体系不存在");
        }
        Long status = bizIndicatorSystemVo.getStatus();
        if (!IndicatorSystemStatusEnum.APPLYING.getCode().equals(status)) {
            throw new RuntimeException("指标体系状态未应用状态");
        }
        String modelField = bizIndicatorSystemVo.getModelField();
        if (StringUtils.isEmpty(modelField)) {
            throw new RuntimeException("指标体系模型领域不存在");
        }
        Long version = bizIndicatorSystemVo.getVersion();
        String[] fieldArr = modelField.split(",");
        for (String field : fieldArr) {
            Long modelFieldVal = Long.valueOf(field);
            this.calcModelScore(systemId, modelFieldVal, version, loginUser);
        }
    }

    /**
     * 计算模型分数
     * @param systemId
     * @param modelFieldVal
     * @param version
     */
    private void calcModelScore(Long systemId, Long modelFieldVal, Long version, LoginUser loginUser) {
        List<BizModelFeedbackEvaluationVo> evaluationVoList = bizModelFeedbackEvaluationService.queryListByField(modelFieldVal);
        if (CollectionUtil.isEmpty(evaluationVoList)) {
            log.info("指标体系{}模型领域{}没有反馈数据", systemId, modelFieldVal);
            return;
        }
        List<BizIndicatorSystemItemVo> itemVoList = bizIndicatorSystemItemService.queryListBySystemId(systemId);
        for (BizModelFeedbackEvaluationVo evaluationVo : evaluationVoList) {
            Long id = evaluationVo.getId();
            // 计算模型分数
            // 质量
            List<BizModelFeedbackEvaluationItem> item1List = this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_QUALITY.getCode(), 3L, id, systemId, version, loginUser);
            // 贡献度
            List<BizModelFeedbackEvaluationItem> item2List = this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_CONTRIBUTION.getCode(), 3L, id, systemId, version, loginUser);
            // 逼真度
            List<BizModelFeedbackEvaluationItem> item3List = this.convertModelScoreLevel(itemVoList, IndicatorClassEnum.MODEL_FIDELITY.getCode(), 3L, id, systemId, version, loginUser);

            // 合并
            List<BizModelFeedbackEvaluationItem> allItemList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(item1List)) {
                allItemList.addAll(item1List);
            }
            if (CollectionUtil.isNotEmpty(item2List)) {
                allItemList.addAll(item2List);
            }
            if (CollectionUtil.isNotEmpty(item3List)) {
                allItemList.addAll(item3List);
            }
            bizModelFeedbackEvaluationItemService.deleteByEvaluationId(id);
            bizModelFeedbackEvaluationItemService.saveBatch(allItemList);

            BizModelFeedbackEvaluation evaluationUpdate = new BizModelFeedbackEvaluation();
            evaluationUpdate.setSystemId(systemId);
            evaluationUpdate.setSystemVersion(version);
            Double reduce = allItemList.stream().filter(item -> item.getNodeLevel() == 3).map(BizModelFeedbackEvaluationItem::getSystemScore).reduce(0D, Double::sum);
            evaluationUpdate.setScore(reduce);
            evaluationUpdate.setUpdateBy(loginUser.getUsername());
            evaluationUpdate.setUpdateTime(new Date());
            evaluationUpdate.setId(id);
            bizModelFeedbackEvaluationService.updateById(evaluationUpdate);
        }
    }

    private List<BizModelFeedbackEvaluationItem> convertModelScoreLevel(List<BizIndicatorSystemItemVo> itemVoList, Long indicatorClass,
                                                                        Long levelNum, Long evaluationId, Long systemId,
                                                                        Long systemVersion,LoginUser loginUser) {
        List<BizIndicatorSystemItemVo> list = itemVoList.stream()
            .filter(item -> item.getNodeLevel() == levelNum)
            .filter(item -> item.getIndicatorClass() == indicatorClass)
            .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        BizIndicatorSystemItemVo itemVo = itemVoList.stream()
            .filter(item -> item.getNodeLevel() == levelNum-1)
            .filter(item -> item.getIndicatorClass() == indicatorClass)
            .findFirst().orElse(new BizIndicatorSystemItemVo());
        Double parentIndicatorWeight = itemVo.getIndicatorWeight();
        String parentNodeName = itemVo.getNodeName();
        Long parentNodeId = itemVo.getId();
        List<BizModelFeedbackEvaluationItem> addItemList = new ArrayList<BizModelFeedbackEvaluationItem>();

        BizModelFeedbackEvaluationItem parentItem = new BizModelFeedbackEvaluationItem()
            .setEvaluationId(evaluationId)
            .setSystemId(systemId)
            .setSystemVersion(systemVersion)
            .setNodeId(itemVo.getId())
            .setNodeName(parentNodeName)
            .setNodeLevel(levelNum-1)
            .setSystemScore(parentIndicatorWeight)
            .setCheckScore(parentIndicatorWeight)
            .setIndicatorClass(indicatorClass)
            .setParentNodeId(itemVo.getNodeParent())
            .setParentNodeName("模型反馈评价体系")
            .setIndicatorWeight(parentIndicatorWeight);
        parentItem.setCreateBy(loginUser.getUsername());
        parentItem.setCreateTime(new Date());
        parentItem.setDelFlag(DelFlagEnum.NORMAL.getCode());
        addItemList.add(parentItem);

        for (BizIndicatorSystemItemVo systemItemVo : list) {
            // 指标权重
            Double indicatorWeight = systemItemVo.getIndicatorWeight();
            Long id = systemItemVo.getId();
            String nodeName = systemItemVo.getNodeName();
            Long nodeLevel = systemItemVo.getNodeLevel();
            Double score = parentIndicatorWeight * indicatorWeight /100;

            BizModelFeedbackEvaluationItem item = new BizModelFeedbackEvaluationItem()
                .setEvaluationId(evaluationId)
                .setSystemId(systemId)
                .setSystemVersion(systemVersion)
                .setNodeId(id)
                .setIndicatorClass(indicatorClass)
                .setNodeName(nodeName)
                .setNodeLevel(nodeLevel)
                .setParentNodeId(parentNodeId)
                .setParentNodeName(parentNodeName)
                .setIndicatorWeight(indicatorWeight)
                .setCheckScore(score)
                .setSystemScore(score);

            item.setCreateBy(loginUser.getUsername());
            item.setCreateTime(new Date());
            item.setDelFlag(DelFlagEnum.NORMAL.getCode());
            addItemList.add(item);
        }

        return addItemList;
    }
}
