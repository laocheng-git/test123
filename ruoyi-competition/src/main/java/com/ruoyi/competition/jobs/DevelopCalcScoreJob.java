package com.ruoyi.competition.jobs;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.enums.NeedStatusEnum;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.system.service.ISysDictDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 开发者遴选计算分数
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class DevelopCalcScoreJob {

    private final BizIndicatorSystemMapper bizIndicatorSystemMapper;
    private final BizIndicatorSystemItemMapper bizIndicatorSystemItemMapper;
    private final NeeDeveloperInfoBeforeMapper neeDeveloperInfoBeforeMapper;
    private final ISysDictDataService dictDataService;
    // 指标信息
    private final BizIndicatorInfoMapper bizIndicatorInfoMapper;
    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final NeeDemandDeveloperInfoMapper developerInfoMapper;
    private final NeeDeveloperScoreMapper neeDeveloperScoreMapper;

    @Scheduled(cron = "0 */10 * * * ?")
    public void calcScore()
    {
        LambdaQueryWrapper<BizIndicatorSystem> lqw = new LambdaQueryWrapper<BizIndicatorSystem>();
        lqw.eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode());
        lqw.eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.DEVELOPER_SELECT.getCode());
        lqw.last("limit 1");
        BizIndicatorSystem bizIndicatorSystem = bizIndicatorSystemMapper.selectOne(lqw);
        if (bizIndicatorSystem == null) {
            log.info("没有正在申请中的开发者遴选指标");
            return;
        }

        List<BizIndicatorSystemItemVo> itemList = bizIndicatorSystemItemMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorSystemItem>()
            .eq(BizIndicatorSystemItem::getSystemId, bizIndicatorSystem.getId())
        );
        if (CollectionUtil.isEmpty(itemList)) {
            log.info("没有开发者遴选指标");
            return;
        }

        List<NeeDeveloperInfoBefore> neeDeveloperInfoBefores = neeDeveloperInfoBeforeMapper.selectList();
        if (CollectionUtil.isEmpty(neeDeveloperInfoBefores)) {
            log.info("没有开发者信息");
            return;
        }
        SysDictData dictDataQ = new SysDictData();
        dictDataQ.setDictType("technical_classification");
        List<SysDictData> dictDataList = dictDataService.selectDictDataList(dictDataQ);

        List<BizIndicatorInfoVo> infoVoList = bizIndicatorInfoMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorInfo>()
                    .eq(BizIndicatorInfo::getBizType, IndicatorSystemBizTypeEnum.DEVELOPER_SELECT.getCode()));

        // 开始计算分数
        for (NeeDeveloperInfoBefore neeDeveloperInfoBefore : neeDeveloperInfoBefores) {
            log.info("开始计算开发者 {} 的分数", neeDeveloperInfoBefore.getDevelopName());

            String skillExpertise = neeDeveloperInfoBefore.getSkillExpertise();
            if (StringUtils.isBlank(skillExpertise)) {
                log.info("没有技能专长");
            }

            Map<String, Object> resultMap = this.calc(neeDeveloperInfoBefore, itemList, dictDataList, infoVoList);
            List<DevelopSelectDetailRespVo.Level2_3NodeVO> level2_3List = (List<DevelopSelectDetailRespVo.Level2_3NodeVO>) resultMap.get("level2_3");
            List<DevelopSelectDetailRespVo.Level2NodeVO> level2List = (List<DevelopSelectDetailRespVo.Level2NodeVO>) resultMap.get("level2");
            Double score = (Double) resultMap.get("score");

            NeeDeveloperInfoBefore update = new NeeDeveloperInfoBefore();
            update.setId(neeDeveloperInfoBefore.getId());
            update.setAbilityEvaluation(score);
            neeDeveloperInfoBeforeMapper.updateById(update);

            // 保存结果
            NeeDeveloperScore developerScore = new NeeDeveloperScore();
            developerScore.setScore( score);
            developerScore.setUserId(neeDeveloperInfoBefore.getId());
            developerScore.setDelFlag(CommonYesOrNoEnum.NO.getCode());
            developerScore.setSystemId(bizIndicatorSystem.getId());
            developerScore.setCreateTime(new Date());
            developerScore.setCreateBy("admin");
            developerScore.setLevel2ScoreJson(JsonUtils.toJsonString(level2List));
            developerScore.setLevel3ScoreJson(JsonUtils.toJsonString(level2_3List));
            developerScore.setBizType(IndicatorSystemBizTypeEnum.DEVELOPER_SELECT.getCode());
            neeDeveloperScoreMapper.insert(developerScore);
        }
    }

    /**
     * 计算分数
     * @param developer
     * @param itemList
     * @param dictDataList
     * @param infoVoList
     * @return
     */
    private Map<String, Object> calc(NeeDeveloperInfoBefore developer, List<BizIndicatorSystemItemVo> itemList, List<SysDictData> dictDataList, List<BizIndicatorInfoVo> infoVoList) {
        Map<String, Object> resultMap = this.getScoreMap(itemList, infoVoList, dictDataList.size(), developer);
        return resultMap;
    }


    /**
     * 计算2-3级评分
     * @param list
     * @param infoVoList
     * @return
     */
    private Map<String, Object> getScoreMap(List<BizIndicatorSystemItemVo> list, List<BizIndicatorInfoVo> infoVoList,
                                                                             Integer skillSize,NeeDeveloperInfoBefore developer) {
        Map<String, Object> resultMap = new HashMap<>();
        List<DevelopSelectDetailRespVo.Level3Node> level3NodeList = new ArrayList<>();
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


            DevelopSelectDetailRespVo.Level3Node level3Node = new DevelopSelectDetailRespVo.Level3Node();
            level3Node.setLevel3NodeName(nodeName);
            level3Node.setLevel3Node(bizIndicatorSystemItemVo.getId());
            level3Node.setParentNodeId(nodeParent);
            level3Node.setIndicatorWeight(indicatorWeight);
            level3Node.setScore(0D);

            if ("技术栈广度".equals(nodeName)) {
                String skillExpertise = developer.getSkillExpertise();
                if (StringUtils.isBlank(skillExpertise)) {
                    log.info("没有技能专长");
                } else {
                    String[] split = skillExpertise.split(",");
                    int len = split.length;
                    Double scoreV = parentWeight * indicatorWeight * len / skillSize / 100.0;
                    score += scoreV;
                    level3Node.setScore(scoreV);
                }
            } else if("按期交付效率".equals(nodeName)) {
                // 期限内完成/总共完成数量
                List<NeeDemandDeveloperInfoVo> neeDemandDeveloperInfoVos = developerInfoMapper.selectVoList(new LambdaQueryWrapper<NeeDemandDeveloperInfo>()
                    .eq(NeeDemandDeveloperInfo::getDevelopId, developer.getId()));
                if (!CollectionUtil.isEmpty(neeDemandDeveloperInfoVos)) {
                    List<Long> relatedDemandIdList = neeDemandDeveloperInfoVos.stream().map(NeeDemandDeveloperInfoVo::getDemandId).collect(Collectors.toList());
                    // 成功完成的需求
                    List<NeeProcedureInfoVo> neeProcedureInfoVos = neeProcedureInfoMapper.selectVoList(new LambdaQueryWrapper<NeeProcedureInfo>().in(NeeProcedureInfo::getId, relatedDemandIdList)
                        .eq(NeeProcedureInfo::getDemandCheckState, NeedStatusEnum.COMPLETED.getCode())
                    );
                    if (!CollectionUtil.isEmpty(neeProcedureInfoVos)) {
                        int finishSize = neeProcedureInfoVos.size();
                        // 统计完成时间在时限外围之外的数据

                        List<NeeProcedureInfoVo> deadLineFinishList = neeProcedureInfoVos.stream().filter(s -> s.getUpdateTime().getTime() <= s.getDeadline().getTime()).collect(Collectors.toList());
                        int deadLineSize = deadLineFinishList.size();
                        Double scoreV = parentWeight * indicatorWeight * deadLineSize / finishSize / 100.0;
                        score += scoreV;
                        level3Node.setScore(scoreV);
                    }
                }
            } else {
                score = parentWeight * indicatorWeight /100.0;
                level3Node.setScore(score);
            }
            level3NodeList.add(level3Node);
        }
        resultMap.put("score", score);
        resultMap.put("level2_3", this.convertToLevel2_3(level3NodeList, level2List));
        resultMap.put("level2", this.convertToLevel2(level3NodeList, level2List, score));
        return resultMap;
    }

    private List<DevelopSelectDetailRespVo.Level2NodeVO> convertToLevel2(List<DevelopSelectDetailRespVo.Level3Node> level3NodeList, List<BizIndicatorSystemItemVo> level2List, Double finalScore) {
        List<DevelopSelectDetailRespVo.Level2NodeVO> resultList = new ArrayList<>();
        Map<Long, List<DevelopSelectDetailRespVo.Level3Node>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(DevelopSelectDetailRespVo.Level3Node::getParentNodeId));
        for(Map.Entry<Long, List<DevelopSelectDetailRespVo.Level3Node> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<DevelopSelectDetailRespVo.Level3Node> childList = entry.getValue();
            DevelopSelectDetailRespVo.Level2NodeVO level2NodeVO = new DevelopSelectDetailRespVo.Level2NodeVO();
            level2NodeVO.setLevel2Node(level2NodeId);
            Double sumScore = childList.stream().map(DevelopSelectDetailRespVo.Level3Node::getScore).reduce(0D, Double::sum);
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

    private List<DevelopSelectDetailRespVo.Level2_3NodeVO> convertToLevel2_3(List<DevelopSelectDetailRespVo.Level3Node> level3NodeList, List<BizIndicatorSystemItemVo> level2List) {
        List<DevelopSelectDetailRespVo.Level2_3NodeVO> resultList = new ArrayList<>();
        Map<Long, List<DevelopSelectDetailRespVo.Level3Node>> level3Map = level3NodeList.stream().collect(Collectors.groupingBy(DevelopSelectDetailRespVo.Level3Node::getParentNodeId));
        for(Map.Entry<Long, List<DevelopSelectDetailRespVo.Level3Node> > entry : level3Map.entrySet()) {
            Long level2NodeId = entry.getKey();
            List<DevelopSelectDetailRespVo.Level3Node> childList = entry.getValue();
            DevelopSelectDetailRespVo.Level2_3NodeVO level2_3NodeVO = new DevelopSelectDetailRespVo.Level2_3NodeVO();
            level2_3NodeVO.setLevel2Node(level2NodeId);
            BizIndicatorSystemItemVo bizIndicatorSystemItemVo = level2List.stream().filter(s -> s.getId().equals(level2NodeId)).findFirst().orElse(null);
            if (bizIndicatorSystemItemVo!=null) {
                level2_3NodeVO.setLevel2NodeName(bizIndicatorSystemItemVo.getNodeName());
                level2_3NodeVO.setLevel2Weight(bizIndicatorSystemItemVo.getIndicatorWeight());
            }
            level2_3NodeVO.setLevel2Score(childList.stream().map(DevelopSelectDetailRespVo.Level3Node::getScore).reduce(0D, Double::sum));
            level2_3NodeVO.setLevel3Nodes(childList);
            resultList.add(level2_3NodeVO);
        }
        return resultList;
    }
}
