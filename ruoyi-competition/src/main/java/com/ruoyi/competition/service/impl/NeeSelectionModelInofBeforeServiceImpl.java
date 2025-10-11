package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.config.QueryCondition;
import com.ruoyi.competition.config.milvus.MilvusModelSelectionClient;
import com.ruoyi.competition.config.ollama.ProblemToCondition;
import com.ruoyi.competition.constant.FieldNameType;
import com.ruoyi.competition.constant.FieldOpType;
import com.ruoyi.competition.constant.IndicatorSystemType;
import com.ruoyi.competition.domain.ModIndicatorInfo;
import com.ruoyi.competition.domain.ModIndicatorSystemInfo;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.vo.MilvusModelSelectionOptrateVo;
import com.ruoyi.competition.domain.vo.ModIndicatorInfoVo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofBeforeVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.mapper.ModIndicatorInfoMapper;
import com.ruoyi.competition.mapper.ModIndicatorSystemInfoMapper;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import com.ruoyi.competition.service.INeeSelectionModelInofBeforeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 模型遴选数据(前）Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NeeSelectionModelInofBeforeServiceImpl implements INeeSelectionModelInofBeforeService {

    private final NeeSelectionModelInofBeforeMapper baseMapper;
    private final ModIndicatorSystemInfoMapper modIndicatorSystemInfoMapper;
    private final ModIndicatorInfoMapper modIndicatorInfoMapper;
    private final MilvusModelSelectionClient milvusModelSelectionClient;
    private final ProblemToCondition problemToCondition;
    private static final Map<String, SFunction<NeeSelectionModelInofBefore, ?>> FIELD_GETTER_MAP = new HashMap<>();
    static {
        FIELD_GETTER_MAP.put(FieldNameType.MODEL_NAME, NeeSelectionModelInofBefore::getModelName);
        FIELD_GETTER_MAP.put(FieldNameType.DOMAIN, NeeSelectionModelInofBefore::getBelongingField);
        FIELD_GETTER_MAP.put(FieldNameType.MODEL_TECH, NeeSelectionModelInofBefore::getTechniqueClass);
        FIELD_GETTER_MAP.put(FieldNameType.KEY_WORDS, NeeSelectionModelInofBefore::getKeyWords);
    }

    /**
     * 查询模型遴选数据(前）
     */
    @Override
    public NeeSelectionModelInofBeforeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询模型遴选数据(前）列表
     */
    @Override
    public TableDataInfo<NeeSelectionModelInofBeforeVo> pageList(NeeSelectionModelInofBeforeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        Page<NeeSelectionModelInofBeforeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型遴选数据(前）列表
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> queryPageList(NeeSelectionModelInofBeforeBo bo) {
        //获取遴选模型数据
        List<NeeSelectionModelInofBeforeVo> models = baseMapper.selectVoList(new LambdaQueryWrapper<NeeSelectionModelInofBefore>()
            .eq(StringUtils.isNotBlank(bo.getTechniqueClass()), NeeSelectionModelInofBefore::getTechniqueClass, bo.getTechniqueClass())//技术分类
            .eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeSelectionModelInofBefore::getBelongingField, bo.getBelongingField())//所属领域
        );
        if(models.isEmpty()){
            throw new RuntimeException("未查询到相关的模型数据。");
        }
        //获取应用的指标体系数据
        ModIndicatorSystemInfo modIndicatorSystemInfo = modIndicatorSystemInfoMapper.selectOne(new LambdaQueryWrapper<ModIndicatorSystemInfo>()
            .eq(ModIndicatorSystemInfo::getState, IndicatorSystemStatusEnum.APPLYING.getCode())
            .last("LIMIT 1")
        );
        if(modIndicatorSystemInfo == null){
            throw new RuntimeException("未查询到应用中的指标体系。");
        }
        //获取指标体系对应的指标数据
        List<ModIndicatorInfoVo> modIndicatorInfoVoList = modIndicatorInfoMapper.selectVoList(new LambdaQueryWrapper<ModIndicatorInfo>()
            .eq(ModIndicatorInfo::getIndicatorSystemId, modIndicatorSystemInfo.getId())
            .eq(ModIndicatorInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(modIndicatorInfoVoList.isEmpty()){
            throw new RuntimeException("未查询到指标体系对应的指标。");
        }
        // 获取向量相似度
        List<List<MilvusModelSelectionOptrateVo>> indicatorResults = fetchIndicatorSimilarities(models, modIndicatorInfoVoList, bo);

        // 对齐数据
        Map<Long, List<MilvusModelSelectionOptrateVo>> groupedById = alignByModelId(indicatorResults);

        //计算最终相似度
        computeFinalSimilarity(models, groupedById, modIndicatorInfoVoList);

        return models;
    }

    // 获取向量相似度
    private List<List<MilvusModelSelectionOptrateVo>> fetchIndicatorSimilarities(
        List<NeeSelectionModelInofBeforeVo> models,
        List<ModIndicatorInfoVo> indicators,
        NeeSelectionModelInofBeforeBo bo) {

        int topKey = models.size();
        List<List<MilvusModelSelectionOptrateVo>> indicatorList = new ArrayList<>();
        List<Long> modelIds = models.stream().map(NeeSelectionModelInofBeforeVo::getId).collect(Collectors.toList());

        for (ModIndicatorInfoVo indicator : indicators) {
            String keyWords = "";
            switch (indicator.getIndicatorName()) {
                case IndicatorSystemType.NAME://名称
                    keyWords = bo.getDemandName();
                    break;
                case IndicatorSystemType.DESCRIBE://描述
                    keyWords = bo.getDemandDescribeText();
                    break;
                case IndicatorSystemType.KEYWORD://关键词
                    keyWords = bo.getDemandKeyWords();
                    break;
                default:
                    log.info("不存在的指标,id:" + indicator.getId());
            }
            try {
                indicatorList.add(milvusModelSelectionClient.search(modelIds, indicator.getIndicatorName(), keyWords, topKey));
            } catch (Exception e) {
                throw new RuntimeException("模型向量匹配异常。", e);
            }
        }
        return indicatorList;
    }

    // 数据对齐
    private Map<Long, List<MilvusModelSelectionOptrateVo>> alignByModelId(List<List<MilvusModelSelectionOptrateVo>> indicatorList) {
        Map<Long, List<MilvusModelSelectionOptrateVo>> groupedById = new HashMap<>();
        for (List<MilvusModelSelectionOptrateVo> subList : indicatorList) {
            for (MilvusModelSelectionOptrateVo item : subList) {
                groupedById.computeIfAbsent(item.getModel_id(), k -> new ArrayList<>()).add(item);
            }
        }
        return groupedById;
    }

    // 计算最终相似度
    private void computeFinalSimilarity(
        List<NeeSelectionModelInofBeforeVo> models,
        Map<Long, List<MilvusModelSelectionOptrateVo>> groupedById,
        List<ModIndicatorInfoVo> indicators) {

        Map<String, BigDecimal> indicatorWeights = indicators.stream()
            .collect(Collectors.toMap(
                ModIndicatorInfoVo::getIndicatorName,
                ind -> BigDecimal.valueOf(ind.getIndicatorWeight() / 100.0)
            ));

        for (NeeSelectionModelInofBeforeVo model : models) {
            List<MilvusModelSelectionOptrateVo> relatedList = groupedById.get(model.getId());
            if (relatedList == null) continue;

            BigDecimal finalSimilarity = BigDecimal.ZERO;
            for (MilvusModelSelectionOptrateVo vo : relatedList) {
                BigDecimal weight = indicatorWeights.get(vo.getIndicator_type());
                if (weight != null) {
                    finalSimilarity = finalSimilarity.add(weight.multiply(BigDecimal.valueOf(vo.getSimilarity())));
                }
            }
            model.setSimilarity(finalSimilarity.toString());
        }
    }


    /**
     * 迭代模型列表(需求创建)
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> iterativeModellist(NeeSelectionModelInofBeforeBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        List<NeeSelectionModelInofBeforeVo> voList = baseMapper.selectVoList(lqw);
        return voList;
    }

    /**
     * 模型遴选综合检索
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> comprehensiveRetrieval(NeeSelectionModelInofBeforeBo bo) {
        String question = bo.getQuestion();
        //提示词
        String cons = "{\n" +
            "    \"模型名称\": {\n" +
            "        \"field_name\": \"model_name\",\n" +
            "        \"desc\": \"匹配到的模型名称信息\"\n" +
            "    },\n" +
            "    \"模型领域\": {\n" +
            "        \"field_name\": \"domain\",\n" +
            "        \"desc\": \"匹配到的模型领域信息\",\n" +
            "        \"mapping\": {\n" +
            "            \"海\": \"H\",\n" +
            "            \"陆\": \"L\",\n" +
            "            \"空\": \"K\",\n" +
            "            \"火箭军\": \"HJJ\"\n" +
            "        }\n" +
            "    },\n" +
            "    \"模型技术\": {\n" +
            "        \"field_name\": \"model_tech\",\n" +
            "        \"desc\": \"匹配到的模型技术信息\",\n" +
            "        \"mapping\": {\n" +
            "            \"Java\": \"Java\",\n" +
            "            \"Python\": \"Python\",\n" +
            "            \"C\": \"C\",\n" +
            "            \"C++\": \"C++\"\n" +
            "        }\n" +
            "    },\n" +
            "    \"关键词\": {\n" +
            "        \"field_name\": \"key_words\",\n" +
            "        \"desc\": \"匹配到的关键词信息\"\n" +
            "    }\n" +
            "}";
        List<QueryCondition> queryConditionList = problemToCondition.generateRequirement(question, cons);

        // 处理数据value全部为”“的数据
        boolean continueFlag = operateNullValue(queryConditionList);
        if (!continueFlag) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = new LambdaQueryWrapper<>();
        for (QueryCondition qc :queryConditionList) {
            lqw  = matchQueryConditions(lqw, qc.getField(), qc.getOp(), qc.getValue());
        }
        List<NeeSelectionModelInofBeforeVo> voList = baseMapper.selectVoList(lqw);
        return voList;
    }

    private boolean operateNullValue(List<QueryCondition> queryConditionList) {
        if (CollectionUtil.isEmpty(queryConditionList)) {
            return false;
        }
        int size = queryConditionList.size();
        int blankNum = 0 ;
        for (QueryCondition queryCondition : queryConditionList) {
            String op = queryCondition.getOp();
            Object value = queryCondition.getValue();
            if ("contains".equals(op)) {
                if (value == null || value.toString().isEmpty()) {
                    blankNum ++;
                }
            } else if ("in".equals( op)) {
                List<Object> values = (List<Object>) value;
                if (CollectionUtil.isEmpty( values)) {
                    blankNum ++;
                }
            }

        }
        if (size == blankNum) {
            return false;
        }
        return true;
    }

    //匹配查询条件
    private LambdaQueryWrapper<NeeSelectionModelInofBefore> matchQueryConditions(LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw, String field, String op, Object value) {
        switch (op) {
            case FieldOpType.EQ:
                lqw.eq(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.NEQ:
                lqw.ne(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.GT:
                lqw.gt(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.GTE:
                lqw.ge(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.LT:
                lqw.lt(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.LTE:
                lqw.le(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.CONTAINS:
                lqw.like(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.IN:
                lqw.in(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), JSONUtil.parseArray(JSONUtil.toJsonStr(value)));
                break;
//            case FieldOpType.BETWEEN:
//                lqw.between(FIELD_GETTER_MAP.get(field), value, value);
//                break;
            default:
                log.info("不存在的op:" + op);
        }
        return lqw;
    }

    /**
     * 查询模型遴选数据(前）列表
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> queryList(NeeSelectionModelInofBeforeBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeSelectionModelInofBefore> buildQueryWrapper(NeeSelectionModelInofBeforeBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeSelectionModelInofBefore::getDemandId, bo.getDemandId());
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), NeeSelectionModelInofBefore::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getSubUnit()), NeeSelectionModelInofBefore::getSubUnit, bo.getSubUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getSubDept()), NeeSelectionModelInofBefore::getSubDept, bo.getSubDept());
        lqw.like(StringUtils.isNotBlank(bo.getKeyWords()), NeeSelectionModelInofBefore::getKeyWords, bo.getKeyWords());
        lqw.eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeSelectionModelInofBefore::getBelongingField, bo.getBelongingField());
        lqw.eq(StringUtils.isNotBlank(bo.getTechniqueClass()), NeeSelectionModelInofBefore::getTechniqueClass, bo.getTechniqueClass());
        lqw.eq(StringUtils.isNotBlank(bo.getSimilarity()), NeeSelectionModelInofBefore::getSimilarity, bo.getSimilarity());
        lqw.eq(bo.getFeedbackScore()!=null, NeeSelectionModelInofBefore::getFeedbackScore, bo.getFeedbackScore());
        lqw.eq(bo.getSubTime() != null, NeeSelectionModelInofBefore::getSubTime, bo.getSubTime());
        lqw.eq(bo.getModelId() != null, NeeSelectionModelInofBefore::getModelId, bo.getModelId());
        lqw.eq(bo.getTaskScene() != null, NeeSelectionModelInofBefore::getTaskScene, bo.getTaskScene());
        lqw.eq(bo.getTaskDirection() != null, NeeSelectionModelInofBefore::getTaskDirection, bo.getTaskDirection());
        return lqw;
    }

    /**
     * 新增模型遴选数据(前）
     */
    @Override
    public Boolean insertByBo(NeeSelectionModelInofBeforeBo bo) {
        NeeSelectionModelInofBefore add = BeanUtil.toBean(bo, NeeSelectionModelInofBefore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型遴选数据(前）
     */
    @Override
    public Boolean updateByBo(NeeSelectionModelInofBeforeBo bo) {
        NeeSelectionModelInofBefore update = BeanUtil.toBean(bo, NeeSelectionModelInofBefore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeSelectionModelInofBefore entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型遴选数据(前）
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
