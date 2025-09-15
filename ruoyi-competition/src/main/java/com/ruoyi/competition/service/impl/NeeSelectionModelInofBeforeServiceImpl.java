package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.config.milvus.MilvusModelSelectionClient;
import com.ruoyi.competition.domain.ModIndicatorInfo;
import com.ruoyi.competition.domain.ModIndicatorSystemInfo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.ModIndicatorInfoMapper;
import com.ruoyi.competition.mapper.ModIndicatorSystemInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import com.ruoyi.competition.constant.IndicatorSystemType;
import com.ruoyi.competition.service.INeeSelectionModelInofBeforeService;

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
    public List<NeeSelectionModelInofBeforeVo> queryPageList(NeeSelectionModelInofBeforeBo bo) {
        List<NeeSelectionModelInofBeforeVo> result = baseMapper.selectVoList(new LambdaQueryWrapper<NeeSelectionModelInofBefore>()
            .eq(StringUtils.isNotBlank(bo.getTechniqueClass()), NeeSelectionModelInofBefore::getTechniqueClass, bo.getTechniqueClass())//技术分类
            .eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeSelectionModelInofBefore::getBelongingField, bo.getBelongingField())//所属领域
        );
        if(result.isEmpty()){
            throw new RuntimeException("未查询到相关的模型数据。");
        }
        //获取指标体系数据
        ModIndicatorSystemInfo modIndicatorSystemInfo = modIndicatorSystemInfoMapper.selectOne(new LambdaQueryWrapper<ModIndicatorSystemInfo>()
            .eq(ModIndicatorSystemInfo::getState, IndicatorSystemStatusEnum.APPLYING.getCode())
            .last("LIMIT 1")
        );
        if(modIndicatorSystemInfo == null){
            throw new RuntimeException("未查询到应用中的指标体系。");
        }
        List<ModIndicatorInfoVo> modIndicatorInfoVoList = modIndicatorInfoMapper.selectVoList(new LambdaQueryWrapper<ModIndicatorInfo>()
            .eq(ModIndicatorInfo::getIndicatorSystemId, modIndicatorSystemInfo.getId())
            .eq(ModIndicatorInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(modIndicatorInfoVoList.isEmpty()){
            throw new RuntimeException("未查询到指标体系对应的指标。");
        }
        /*获取相似度，并按照指标进行计算最终相似度。*/
        int topKey = result.size();
        List<List<MilvusModelSelectionOptrateVo>> indicatorList = new ArrayList<>();
        modIndicatorInfoVoList.forEach(item -> {
            String keyWords = "";
            String indicatorName = item.getIndicatorName();
            switch (indicatorName) {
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
                    log.info("不存在的指标,id:" + item.getId());
            }
            List<Long> idList = result.stream()
                .map(NeeSelectionModelInofBeforeVo::getId)
                .collect(Collectors.toList());
            //向量数据集合
            try {
                List<MilvusModelSelectionOptrateVo> moList = milvusModelSelectionClient.search(idList, indicatorName, keyWords, topKey);
                indicatorList.add(moList);
            } catch (Exception e) {
                throw new RuntimeException("模型向量匹配异常。");
            }
        });
        //数据对齐操作
        Map<Long, List<MilvusModelSelectionOptrateVo>> groupedById = new HashMap<>();
        for (List<MilvusModelSelectionOptrateVo> subList : indicatorList) {
            for (MilvusModelSelectionOptrateVo item : subList) {
                Long id = item.getModel_id();
                groupedById.computeIfAbsent(id, k -> new ArrayList<>()).add(item);
            }
        }
        //根据指标体系信息，进行最终分数计算
        for (NeeSelectionModelInofBeforeVo nmbVo : result) {
            Long id = nmbVo.getId();
            List<MilvusModelSelectionOptrateVo> relatedList = groupedById.get(id);
            if (relatedList != null) {
                BigDecimal finalSimilarity = BigDecimal.ZERO;
                //转map提升查询效率
                Map<String, BigDecimal> indicatorWeights = modIndicatorInfoVoList.stream()
                    .collect(Collectors.toMap(
                        ModIndicatorInfoVo::getIndicatorName,
                        modIndicatorInfoVo -> BigDecimal.valueOf(modIndicatorInfoVo.getIndicatorWeight() / 100.0)
                    ));
                // 计算最终相似度(加权平均)
                for (MilvusModelSelectionOptrateVo milvusModelSelectionOptrateVo : relatedList) {
                    String indicatorType = milvusModelSelectionOptrateVo.getIndicator_type();
                    BigDecimal indicatorWeight = indicatorWeights.get(indicatorType);
                    if (indicatorWeight != null) {
                        BigDecimal similarity = BigDecimal.valueOf(milvusModelSelectionOptrateVo.getSimilarity());
                        finalSimilarity = finalSimilarity.add(indicatorWeight.multiply(similarity)); // 使用 add 进行累加
                    }
                }
                // 设置最终相似度
                nmbVo.setSimilarity(finalSimilarity.toString());
            }
        }
        return result;
    }

    /**
     * 迭代模型列表(需求创建)
     */
    @Override
    public List<NeeSelectionModelInofBeforeVo> iterativeModellist(NeeSelectionModelInofBeforeBo bo) {
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = buildQueryWrapper(bo);
        List<NeeSelectionModelInofBeforeVo> voList = baseMapper.selectVoList(lqw);
        if(voList.isEmpty()){
            throw new RuntimeException("未查询到模型相关的数据。");
        }
        return voList;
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
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeSelectionModelInofBefore> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeSelectionModelInofBefore::getDemandId, bo.getDemandId());
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), NeeSelectionModelInofBefore::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getSubUnit()), NeeSelectionModelInofBefore::getSubUnit, bo.getSubUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getSubDept()), NeeSelectionModelInofBefore::getSubDept, bo.getSubDept());
        lqw.like(StringUtils.isNotBlank(bo.getKeyWords()), NeeSelectionModelInofBefore::getKeyWords, bo.getKeyWords());
        lqw.eq(StringUtils.isNotBlank(bo.getSimilarity()), NeeSelectionModelInofBefore::getSimilarity, bo.getSimilarity());
        lqw.eq(StringUtils.isNotBlank(bo.getFeedbackScore()), NeeSelectionModelInofBefore::getFeedbackScore, bo.getFeedbackScore());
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
