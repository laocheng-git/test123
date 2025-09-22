package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizIndicatorInfo;
import com.ruoyi.competition.domain.BizModelScore;
import com.ruoyi.competition.domain.NeeDeveloperInfoBefore;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.bo.BizModelScoreBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.mapper.BizIndicatorInfoMapper;
import com.ruoyi.competition.mapper.BizModelScoreMapper;
import com.ruoyi.competition.mapper.NeeDeveloperInfoBeforeMapper;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import com.ruoyi.competition.service.IBizModelScoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模型评分Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-17
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizModelScoreServiceImpl implements IBizModelScoreService {

    private final BizModelScoreMapper baseMapper;
    private final NeeSelectionModelInofBeforeMapper modelInofBeforeMapper;
    private final NeeDeveloperInfoBeforeMapper developerInfoBeforeMapper;
    private final BizModelScoreMapper bizModelScoreMapper;
    private final BizIndicatorInfoMapper bizIndicatorInfoMapper;

  /*  private static Map<String, String> modelFieldMap = new HashMap<>();
    private static Map<String, String> techClassMap = new HashMap<>();

    static {
        modelFieldMap = convertDictDataToMap("indicator_field");
        techClassMap = convertDictDataToMap("indicator_tech_class");
    }

    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }*/

    /**
     * 查询模型评分
     */
    @Override
    public BizModelScoreVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型评分列表
     */
    @Override
    public TableDataInfo<BizModelScoreVo> queryPageList(BizModelScoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizModelScore> lqw = buildQueryWrapper(bo);
        Page<BizModelScoreVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型评分列表
     */
    @Override
    public List<BizModelScoreVo> queryList(BizModelScoreBo bo) {
        LambdaQueryWrapper<BizModelScore> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizModelScore> buildQueryWrapper(BizModelScoreBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizModelScore> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getModelId() != null, BizModelScore::getModelId, bo.getModelId());
        lqw.eq(bo.getSystemScore() != null, BizModelScore::getSystemScore, bo.getSystemScore());
        lqw.eq(bo.getCheckScore() != null, BizModelScore::getCheckScore, bo.getCheckScore());
        lqw.eq(StringUtils.isNotBlank(bo.getNode2Json()), BizModelScore::getNode2Json, bo.getNode2Json());
        lqw.eq(StringUtils.isNotBlank(bo.getNode3Json()), BizModelScore::getNode3Json, bo.getNode3Json());
        lqw.eq(bo.getSystemId() != null, BizModelScore::getSystemId, bo.getSystemId());
        lqw.eq(bo.getBizType() != null, BizModelScore::getBizType, bo.getBizType());
        return lqw;
    }

    /**
     * 新增模型评分
     */
    @Override
    public Boolean insertByBo(BizModelScoreBo bo) {
        BizModelScore add = BeanUtil.toBean(bo, BizModelScore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型评分
     */
    @Override
    public Boolean updateByBo(BizModelScoreBo bo) {
        BizModelScore update = BeanUtil.toBean(bo, BizModelScore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizModelScore entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型评分
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public ModelDetailVO detail(Long id) {
        NeeSelectionModelInofBeforeVo neeSelectionModelInofBeforeVo = modelInofBeforeMapper.selectVoById(id);
        if (neeSelectionModelInofBeforeVo == null) {
            throw new ValidateParamException("数据不存在");
        }
        ModelDetailVO detailVO = BeanUtil.copyProperties(neeSelectionModelInofBeforeVo, ModelDetailVO.class);
        Long modelId = neeSelectionModelInofBeforeVo.getId();
        String createBy = detailVO.getCreateBy();
        NeeDeveloperInfoBefore neeDeveloperInfoBefore = developerInfoBeforeMapper.selectOne(new LambdaQueryWrapper<NeeDeveloperInfoBefore>().eq(NeeDeveloperInfoBefore::getCreateBy, createBy).last("limit 1"));
        if (neeDeveloperInfoBefore !=null) {
            detailVO.setNickName(neeDeveloperInfoBefore.getNickName());
            detailVO.setPhone(neeDeveloperInfoBefore.getContactInformation());
        }
        BizModelScore bizModelScore = baseMapper.selectOne(new LambdaQueryWrapper<BizModelScore>().eq(BizModelScore::getModelId, modelId).orderByDesc(BizModelScore::getCreateTime).last("limit 1"));
        if (bizModelScore == null) {
            log.info("模型评分不存在");
            return detailVO;
        }

        String node2Json = bizModelScore.getNode2Json();
        String node3Json = bizModelScore.getNode3Json();

        List<ModelScoreDetailRespVo.Level2NodeVO> level2NodeVOS = JsonUtils.parseArray(node2Json, ModelScoreDetailRespVo.Level2NodeVO.class);
        List<ModelScoreDetailRespVo.Level2_3NodeVO> level3NodeVOS = JsonUtils.parseArray(node3Json, ModelScoreDetailRespVo.Level2_3NodeVO.class);

        detailVO.setScoreId(bizModelScore.getId());
        detailVO.setNode2List(level2NodeVOS);
        detailVO.setNode3List(level3NodeVOS);
      /*  Long modelField = bizModelFeedbackEvaluationVo.getModelField();
        bizModelFeedbackEvaluationVo.setModelFieldDesc(modelFieldMap.get(modelField+""));
        Long techClass = bizModelFeedbackEvaluationVo.getTechClass();
        bizModelFeedbackEvaluationVo.setTechClassDesc(techClassMap.get(techClass+""));*/
        return detailVO;
    }

    @Override
    public ModelCorrectDetailVO getCorrectInfo(Long id) {
        NeeSelectionModelInofBeforeVo neeSelectionModelInofBeforeVo = modelInofBeforeMapper.selectVoById(id);
        if (neeSelectionModelInofBeforeVo == null) {
            throw new ValidateParamException("数据不存在");
        }
        ModelCorrectDetailVO detailVO = BeanUtil.copyProperties(neeSelectionModelInofBeforeVo, ModelCorrectDetailVO.class);
        Long modelId = neeSelectionModelInofBeforeVo.getId();
        BizModelScore bizModelScore = baseMapper.selectOne(new LambdaQueryWrapper<BizModelScore>().eq(BizModelScore::getModelId, modelId).orderByDesc(BizModelScore::getCreateTime).last("limit 1"));
        if (bizModelScore == null) {
            log.info("模型评分不存在");
            return detailVO;
        }

//        String node2Json = bizModelScore.getNode2Json();
        String node3Json = bizModelScore.getNode3Json();

//        List<ModelScoreDetailRespVo.Level2NodeVO> level2NodeVOS = JsonUtils.parseArray(node2Json, ModelScoreDetailRespVo.Level2NodeVO.class);
        List<ModelScoreDetailRespVo.Level2_3NodeVO> level3NodeVOS = JsonUtils.parseArray(node3Json, ModelScoreDetailRespVo.Level2_3NodeVO.class);
        this.addCheckScore(level3NodeVOS);
        detailVO.setScoreId(bizModelScore.getId());
//        detailVO.setNode2List(level2NodeVOS);
        detailVO.setNode3List(level3NodeVOS);
        return detailVO;
    }

    private void addCheckScore(List<ModelScoreDetailRespVo.Level2_3NodeVO> level3NodeVOS) {
        for (ModelScoreDetailRespVo.Level2_3NodeVO level3NodeVO : level3NodeVOS) {
            List<ModelScoreDetailRespVo.Level3NodeVO> level3Nodes = level3NodeVO.getLevel3Nodes();
            level3Nodes.forEach(item-> {
                item.setCheckScore(item.getCheckScore()!=null?item.getCheckScore():item.getSystemScore());
            });
        }
    }

    @Override
    public Boolean correct(BizModelFeedbackEvaluationCorrectBo bo) {
        Long id = bo.getId();
        Long scoreId = bo.getScoreId();
        Double score = bo.getScore();
        List<ModelScoreDetailRespVo.Level2_3NodeVO> node3List = bo.getNode3List();

        NeeSelectionModelInofBeforeVo neeSelectionModelInofBeforeVo = modelInofBeforeMapper.selectVoById(id);
        if (neeSelectionModelInofBeforeVo == null) {
            throw new ValidateParamException("数据不存在");
        }

        BizModelScore bizModelScore = baseMapper.selectById(scoreId);
        if (bizModelScore == null) {
            throw new ValidateParamException("模型分数不存在");
        }

        BizModelScore bizModelScoreUpdate = new BizModelScore();
        bizModelScoreUpdate.setId(scoreId);
        bizModelScoreUpdate.setCheckScore(score);
        bizModelScoreUpdate.setNode3Json(JsonUtils.toJsonString(node3List));

        // todo: 保存level2数据
        baseMapper.updateById(bizModelScoreUpdate);

        NeeSelectionModelInofBefore neeSelectionModelUpdate = new NeeSelectionModelInofBefore();
        neeSelectionModelUpdate.setId(id);
        neeSelectionModelUpdate.setFeedbackScore(score);
        modelInofBeforeMapper.updateById( neeSelectionModelUpdate);
        return true;
    }

    @Override
    public FeedbackEvaluationCompareVO compare(Long[] ids) {
        if(ids==null) {
            throw new ValidateParamException("参数不能为空");
        }
        List<NeeSelectionModelInofBeforeVo> modelList = modelInofBeforeMapper.selectVoList(new LambdaQueryWrapper<NeeSelectionModelInofBefore>().in(NeeSelectionModelInofBefore::getId, ids));
        if (CollectionUtil.isEmpty(modelList)) {
            throw new ValidateParamException("模型数据为空");
        }
        long count = modelList.stream().map(NeeSelectionModelInofBeforeVo::getBelongingField).distinct().count();
        if (count!=1L) {
            throw new ValidateParamException("对比分析只能对比同一领域的反馈评价结果");
        }

        FeedbackEvaluationCompareVO evaluationCompareVO = new FeedbackEvaluationCompareVO();
        evaluationCompareVO.setBaseItems(this.convertBaseItems(modelList));
        evaluationCompareVO.setScoreItems(this.convertScoreItems(modelList));

        // todo：比对2级指标
        List<BizModelScoreVo> modelScoreList = new ArrayList<>();
        for (NeeSelectionModelInofBeforeVo model : modelList) {
            Long modelId = model.getId();
            String modelName = model.getModelName();
            BizModelScoreVo bizModelScoreVo = bizModelScoreMapper.selectVoOne(new LambdaQueryWrapper<BizModelScore>().eq(BizModelScore::getModelId, modelId).orderByDesc(BizModelScore::getCreateTime).last("limit 1"));
            bizModelScoreVo.setModelName(modelName);
            modelScoreList.add(bizModelScoreVo);
        }
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem> itemDetailList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(modelScoreList)) {
            List<BizIndicatorInfoVo> infoVoList = bizIndicatorInfoMapper.selectVoList(new LambdaQueryWrapper<BizIndicatorInfo>()
                .eq(BizIndicatorInfo::getBizType, IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode())
                .eq(BizIndicatorInfo::getNodeLevel, 2L)
            );

            for (BizIndicatorInfoVo indicatorInfoVo : infoVoList) {
                String level2NodeName = indicatorInfoVo.getNodeName();
                String templateStr = "%s反馈评价指标分数";
                String titleName = String.format(templateStr, level2NodeName);
                FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem dataItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItem();
                dataItem.setTitleName(titleName);
                dataItem.setDetailList(this.convertCompareDetailList(level2NodeName, modelScoreList));
                itemDetailList.add(dataItem);
            }
        }
        evaluationCompareVO.setItemDetailList(itemDetailList);
        return evaluationCompareVO;
    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail> convertCompareDetailList(String level2NodeName, List<BizModelScoreVo> modelScoreList) {
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail> resultList = new ArrayList<>();
        List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeVOS = new ArrayList<>();
        for (BizModelScoreVo bizModelScoreVo : modelScoreList) {
            Long modelId = bizModelScoreVo.getModelId();
            String modelName = bizModelScoreVo.getModelName();
            String node3Json = bizModelScoreVo.getNode3Json();
            List<ModelScoreDetailRespVo.Level2_3NodeVO> level2_3NodeVOS = JsonUtils.parseArray(node3Json, ModelScoreDetailRespVo.Level2_3NodeVO.class);
            for (ModelScoreDetailRespVo.Level2_3NodeVO level3NodeVO : level2_3NodeVOS) {
                if (level2NodeName.equals(level3NodeVO.getLevel2NodeName())) {
                    List<ModelScoreDetailRespVo.Level3NodeVO> level3Nodes = level3NodeVO.getLevel3Nodes();
                    level3Nodes.forEach(item-> {
                        item.setModelId(modelId);
                        item.setModelName(modelName);
                    });
                    level3NodeVOS.addAll(level3Nodes);
                }
            }
        }
        Map<String, List<ModelScoreDetailRespVo.Level3NodeVO>> level3Map = level3NodeVOS.stream().collect(Collectors.groupingBy(ModelScoreDetailRespVo.Level3NodeVO::getLevel3NodeName));
        for(Map.Entry<String, List<ModelScoreDetailRespVo.Level3NodeVO> > entry : level3Map.entrySet()) {
            String node3Name = entry.getKey();
            List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeList = entry.getValue();
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail detail = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareDataItemDetail();
            detail.setNodeName(node3Name);
            detail.setModelNodeScoreList(this.convertNode3CompareDetailList(level3NodeList));

            resultList.add( detail);
        }
        return resultList;
    }

    private List<FeedbackEvaluationCompareVO.ModelNodeScoreVO> convertNode3CompareDetailList(List<ModelScoreDetailRespVo.Level3NodeVO> level3NodeList) {
        List<FeedbackEvaluationCompareVO.ModelNodeScoreVO> modelNodeScoreList = new ArrayList<>();
        for (ModelScoreDetailRespVo.Level3NodeVO level3NodeVO : level3NodeList) {
            FeedbackEvaluationCompareVO.ModelNodeScoreVO modelNodeScoreVO = new FeedbackEvaluationCompareVO.ModelNodeScoreVO();
            modelNodeScoreVO.setModelId(level3NodeVO.getModelId());
            modelNodeScoreVO.setModelName(level3NodeVO.getModelName());
            modelNodeScoreVO.setScore(level3NodeVO.getCheckScore()!=null?level3NodeVO.getCheckScore():level3NodeVO.getSystemScore());
            modelNodeScoreList.add(modelNodeScoreVO);
        }
        return modelNodeScoreList;
    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem> convertScoreItems(List<NeeSelectionModelInofBeforeVo> modelList) {
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem> baseItems = new ArrayList<>();
        for (NeeSelectionModelInofBeforeVo model : modelList) {
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem baseItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareScoreItem();
            baseItem.setModelId(model.getModelId());
            baseItem.setModelName(model.getModelName());
            baseItem.setScore(model.getFeedbackScore());
            baseItems.add(baseItem);
        }
        return baseItems;
    }

    private List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem> convertBaseItems(List<NeeSelectionModelInofBeforeVo> modelList) {
        List<FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem> baseItems = new ArrayList<>();
        for (NeeSelectionModelInofBeforeVo model : modelList) {
            FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem baseItem = new FeedbackEvaluationCompareVO.FeedbackEvaluationCompareBaseItem();
            BeanUtil.copyProperties(model, baseItem);
            baseItems.add(baseItem);
        }
        return baseItems;

    }
}
