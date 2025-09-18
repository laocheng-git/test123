package com.ruoyi.competition.strategy.indicatorSystem.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.BizIndicatorSystem;
import com.ruoyi.competition.domain.BizIndicatorSystemItem;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemBo;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemItemAddBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.facade.IndicatorSystemFacadeService;
import com.ruoyi.competition.jobs.ModelCalcScoreJob;
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.repository.IndicatorSystemItemRepository;
import com.ruoyi.competition.strategy.indicatorSystem.AbstractSystemHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Component("feedbackEvaluation")
public class FeedbackEvaluationHandler extends AbstractSystemHandler {

    private final BizIndicatorSystemMapper baseMapper;
    private final IndicatorSystemItemRepository systemItemRepository;
    private final IndicatorSystemFacadeService systemFacadeService;
    private final ModelCalcScoreJob modelCalcScoreJob;

    @Override
    public String getBizType() {
        return IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getName();
    }

    private static Map<String, String> modelFieldMap = new HashMap<>();
    private static Map<String, String> sumMethodMap = new HashMap<>();

    static {
        modelFieldMap = convertDictDataToMap("indicator_field");
        sumMethodMap = convertDictDataToMap("indicator_sum_method");
    }
    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }

    /**
     * 分页查询
     *
     * @param bo
     * @param pageQuery
     * @return
     */
    @Override
    public TableDataInfo<BizIndicatorSystemVo> pageQuery(BizIndicatorSystemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizIndicatorSystem> lqw = buildQueryWrapper(bo);
        Page<BizIndicatorSystemVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if (result!=null && result.getTotal()>0) {
            result.getRecords().forEach(item -> {
                String modelField = item.getModelField();
                if (StringUtils.isNotBlank(modelField)) {
                    String modelFieldStr = Arrays.stream(modelField.split(","))
                        .map(modelFieldMap::get)   // 映射成中文
                        .filter(Objects::nonNull) // 避免 null
                        .collect(Collectors.joining("、")); // 用顿号拼接
                    item.setModelFieldDesc(modelFieldStr);
                }
                item.setSumMethodDesc(sumMethodMap.get(item.getSumMethod()+""));
            });
        }
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<BizIndicatorSystem> buildQueryWrapper(BizIndicatorSystemBo bo) {
        LambdaQueryWrapper<BizIndicatorSystem> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getName()), BizIndicatorSystem::getName, bo.getName());
        lqw.eq(bo.getModelField() != null, BizIndicatorSystem::getModelField, bo.getModelField());
        lqw.eq(bo.getSumMethod() != null, BizIndicatorSystem::getSumMethod, bo.getSumMethod());
        lqw.eq(bo.getStatus() != null, BizIndicatorSystem::getStatus, bo.getStatus());
        lqw.eq(bo.getOperatorId() != null, BizIndicatorSystem::getOperatorId, bo.getOperatorId());
        lqw.eq(bo.getBizType() != null, BizIndicatorSystem::getBizType, bo.getBizType());
        return lqw;
    }

    /**
     * 详情
     *
     * @param id
     * @return
     */
    @Override
    public BizIndicatorSystemVo queryById(Long id) {
        BizIndicatorSystemVo bizIndicatorSystemVo = baseMapper.selectVoById(id);
        String modelField = bizIndicatorSystemVo.getModelField();
        Long sumMethod = bizIndicatorSystemVo.getSumMethod();
        if (StringUtils.isNotBlank(modelField)) {
            String modelFieldStr = Arrays.stream(modelField.split(","))
                .map(modelFieldMap::get)   // 映射成中文
                .filter(Objects::nonNull) // 避免 null
                .collect(Collectors.joining("、")); // 用顿号拼接
            bizIndicatorSystemVo.setModelFieldDesc(modelFieldStr);
        }
        bizIndicatorSystemVo.setSumMethodDesc(sumMethodMap.get(sumMethod+""));

        BizIndicatorSystemItemVo systemItem = systemItemRepository.selectBySystemId(id);
        bizIndicatorSystemVo.setItemVo(systemItem);
        return bizIndicatorSystemVo;
    }

    /**
     * 新增
     *
     * @param bo
     * @return
     */
    @Override
    public Boolean addData(BizIndicatorSystemBo bo) {
        String modelField = bo.getModelField();
     /*   Long aLong = baseMapper.selectCount(new LambdaQueryWrapper<BizIndicatorSystem>().in(BizIndicatorSystem::getModelField, modelField));
        if (aLong > 0) {
            throw new ValidateParamException("该模型领域已存在指标体系");
        }*/

        BizIndicatorSystem add = BeanUtil.toBean(bo, BizIndicatorSystem.class);
        BizIndicatorSystemItemAddBo systemItemAddBo = bo.getSystemItemAddBo();

        validateItemData(systemItemAddBo);
        add.setStatus(IndicatorSystemStatusEnum.NOT_APPLY.getCode());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setCreateTime(new Date());
        add.setCreateBy(LoginHelper.getUsername());
        add.setOperatorId(LoginHelper.getUserId());
        add.setId(null);
        add.setVersion(0L);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());

            this.saveSystemItem(systemItemAddBo, add.getId(), null, add.getBizType(), 0L);
        }
        return flag;
    }

    private void saveSystemItem(BizIndicatorSystemItemAddBo item, Long systemId, Long parentId, Long bizType, Long systemVersion) {

        BizIndicatorSystemItem entity = BeanUtil.copyProperties(item, BizIndicatorSystemItem.class);
        entity.setSystemId(systemId);
        entity.setNodeParent(parentId);
        entity.setDelFlag(DelFlagEnum.NORMAL.getCode());
        entity.setCreateTime(new Date());
        entity.setCreateBy(LoginHelper.getUsername());
        entity.setOperatorId(LoginHelper.getUserId());
        entity.setBizType(bizType);
        entity.setSystemVersion(systemVersion);
        entity.setId(null);
        systemItemRepository.insert(entity);
        // 2. 如果有子节点，继续递归保存
        if (CollectionUtils.isNotEmpty(item.getChildItemAddList())) {
            for (BizIndicatorSystemItemAddBo child : item.getChildItemAddList()) {
                saveSystemItem(child, systemId, entity.getId(), bizType, systemVersion);
            }
        }
    }

    /**
     * 校验指标数据
     * @param node
     */
    private void validateItemData(BizIndicatorSystemItemAddBo node) {
        if (node == null) {
            throw new RuntimeException("指标体系数据不能为空");
        }
        List<BizIndicatorSystemItemAddBo> childItemAddList = node.getChildItemAddList();
        if (CollectionUtils.isEmpty(childItemAddList)) {
            throw new ValidateParamException("指标体系数据不能为空");
        }
        validateNodeItem(node);

        if (CollectionUtils.isNotEmpty(node.getChildItemAddList())) {
            validateNodeItemList(node.getChildItemAddList());
        }
    }

    private void validateNodeItemList(List<BizIndicatorSystemItemAddBo> itemAddBoList) {
        if (CollectionUtils.isEmpty(itemAddBoList)) {
            throw new ValidateParamException("子节点不能为空");
        }

        // 校验本层节点
        for (BizIndicatorSystemItemAddBo itemAddBo : itemAddBoList) {
            validateNodeItem(itemAddBo);

            // 如果有子节点，继续递归
            if (CollectionUtils.isNotEmpty(itemAddBo.getChildItemAddList())) {
                validateNodeItemList(itemAddBo.getChildItemAddList());
            }
        }

        // 校验本层权重之和 == 100
        double totalWeight = itemAddBoList.stream()
            .map(BizIndicatorSystemItemAddBo::getIndicatorWeight)
            .filter(Objects::nonNull)
            .reduce(0D, Double::sum);

        if (Math.abs(totalWeight - 100D) > 0.00001) {
            throw new RuntimeException("同一层级的权重之和必须为100");
        }
    }

    private void validateNodeItem(BizIndicatorSystemItemAddBo node) {
        if (node == null) {
            throw new ValidateParamException("指标体系不能为空");
        }
        if (StringUtils.isBlank(node.getNodeName())) {
            throw new ValidateParamException("指标体系名称不能为空");
        }
        if (node.getNodeLevel() == null) {
            throw new ValidateParamException("指标体系级别不能为空");
        }
        if (node.getNodeLevel() != 1 && node.getIndicatorClass() == null) {
            throw new ValidateParamException("指标分类不能为空");
        }
       /* if (node.getCalcMethod() == null && node.getNodeLevel() != 1) {
            throw new ValidateParamException("计算方法不能为空");
        }*/
        if (node.getNodeLevel() !=1 && (node.getIndicatorWeight() == null || node.getIndicatorWeight() <= 0)) {
            throw new ValidateParamException("指标体系权重不能为空或小于等于0");
        }
    }

    /**
     * 编辑
     *
     * @param bo
     * @return
     */
    @Override
    public Boolean updateData(BizIndicatorSystemBo bo) {
        BizIndicatorSystem update = BeanUtil.toBean(bo, BizIndicatorSystem.class);
        Long newVersion = baseMapper.selectVoById(update.getId()).getVersion()+1L;
        update.setVersion(newVersion);
        validateItemData(bo.getSystemItemAddBo());
        int updateResult = baseMapper.updateById(update);
        if (updateResult > 0) {
            systemItemRepository.deleteSystemItemBySystemId(bo.getId());
            this.saveSystemItem(bo.getSystemItemAddBo(), bo.getId(), null, bo.getBizType(), newVersion);
        }
        return updateResult > 0;
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @Override
    public Boolean remove(Long id) {
        int delete = baseMapper.delete(new LambdaQueryWrapper<BizIndicatorSystem>()
            .eq(BizIndicatorSystem::getId, id)
            .eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.NOT_APPLY.getCode())
            .eq(BizIndicatorSystem::getOperatorId, LoginHelper.getUserId())
        );
        if (delete < 1) {
            throw new ValidateParamException("指标体系不存在或已应用删除失败");
        }
        systemItemRepository.deleteSystemItemBySystemId(id);
        return delete > 0;
    }

    /**
     * 应用
     *
     * @param id
     */
    @Override
    public Boolean apply(Long id) {

        BizIndicatorSystemVo bizIndicatorSystemVo = baseMapper.selectVoById(id);
        if (bizIndicatorSystemVo == null) {
            throw new ValidateParamException("指标体系不存在");
        }

        if (bizIndicatorSystemVo.getStatus() != IndicatorSystemStatusEnum.NOT_APPLY.getCode()) {
            throw new ValidateParamException("指标体系已应用");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<BizIndicatorSystem>()
            .set(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.NOT_APPLY.getCode())
            .eq(BizIndicatorSystem::getModelField, bizIndicatorSystemVo.getModelField())
            .eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode())
            .eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode()));

        int update = baseMapper.update(null, new LambdaUpdateWrapper<BizIndicatorSystem>()
            .set(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode())
            .eq(BizIndicatorSystem::getId, id));
        if (update < 1) {
            throw new ValidateParamException("指标体系不存在或应用失败");
        }
   /*     LoginUser loginUser = LoginHelper.getLoginUser();
        ForkJoinPool.commonPool().execute(()-> {
            systemFacadeService.scoreModel(id, loginUser);
        });
*/
        // 应用指标后，要重新计算分数
        ForkJoinPool.commonPool().execute(()-> {
            modelCalcScoreJob.calcScoreByModelField(bizIndicatorSystemVo.getModelField(), false);
        });

        return update > 0;
    }
}
