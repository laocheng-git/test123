package com.ruoyi.competition.service.impl;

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
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.repository.IndicatorSystemItemRepository;
import com.ruoyi.competition.service.IBizIndicatorSystemService;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标体系Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@RequiredArgsConstructor
@Service
public class BizIndicatorSystemServiceImpl implements IBizIndicatorSystemService {

    private final BizIndicatorSystemMapper baseMapper;
    private final IndicatorSystemItemRepository systemItemRepository;
    private final IBizModelFeedbackEvaluationService bizModelFeedbackEvaluationService;


    private static Map<String, String> modelFieldMap = new HashMap<>();
    private static Map<String, String> sumMethodMap = new HashMap<>();
    private static Map<String, String> calcMethodMap = new HashMap<>();

    static {
        modelFieldMap = convertDictDataToMap("indicator_field");
        sumMethodMap = convertDictDataToMap("indicator_sum_method");
        calcMethodMap = convertDictDataToMap("indicator_calc_method");
    }

    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }

    /**
     * 查询指标体系
     */
    @Override
    public BizIndicatorSystemVo queryById(Long id){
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
     * 查询指标体系列表
     */
    @Override
    public TableDataInfo<BizIndicatorSystemVo> queryPageList(BizIndicatorSystemBo bo, PageQuery pageQuery) {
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

    /**
     * 查询指标体系列表
     */
    @Override
    public List<BizIndicatorSystemVo> queryList(BizIndicatorSystemBo bo) {
        LambdaQueryWrapper<BizIndicatorSystem> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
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
     * 新增指标体系
     */
    @Override
    public Boolean insertByBo(BizIndicatorSystemBo bo) {

        String modelField = bo.getModelField();
       /* Long aLong = baseMapper.selectCount(new LambdaQueryWrapper<BizIndicatorSystem>().in(BizIndicatorSystem::getModelField, modelField));
        if (aLong > 0) {
            throw new ValidateParamException("该模型领域已存在指标体系");
        }*/

        BizIndicatorSystem add = BeanUtil.toBean(bo, BizIndicatorSystem.class);
        BizIndicatorSystemItemAddBo systemItemAddBo = bo.getSystemItemAddBo();
        validEntityBeforeSave(add);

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

            this.saveSystemItem(systemItemAddBo, add.getId(), null, add.getBizType());
        }
        return flag;
    }

    private void saveSystemItem(BizIndicatorSystemItemAddBo item, Long systemId, Long parentId, Long bizType) {

        BizIndicatorSystemItem entity = BeanUtil.copyProperties(item, BizIndicatorSystemItem.class);
        entity.setSystemId(systemId);
        entity.setNodeParent(parentId);
        entity.setDelFlag(DelFlagEnum.NORMAL.getCode());
        entity.setCreateTime(new Date());
        entity.setCreateBy(LoginHelper.getUsername());
        entity.setOperatorId(LoginHelper.getUserId());
        entity.setBizType(bizType);
        entity.setId(null);
        systemItemRepository.insert(entity);
        // 2. 如果有子节点，继续递归保存
        if (CollectionUtils.isNotEmpty(item.getChildItemAddList())) {
            for (BizIndicatorSystemItemAddBo child : item.getChildItemAddList()) {
                saveSystemItem(child, systemId, entity.getId(), bizType);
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
       /* if (node.getNodeParent() == null && node.getNodeLevel() != 1) {
            throw new RuntimeException("非根节点必须有父节点");
        }*/
      /*  if (node.getCalcMethod() == null && node.getNodeLevel() != 1) {
            throw new ValidateParamException("计算方法不能为空");
        }*/
        if (node.getNodeLevel() !=1 && (node.getIndicatorWeight() == null || node.getIndicatorWeight() <= 0)) {
            throw new ValidateParamException("指标体系权重不能为空或小于等于0");
        }
    }

    /**
     * 修改指标体系
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean updateByBo(BizIndicatorSystemBo bo) {
        BizIndicatorSystem update = BeanUtil.toBean(bo, BizIndicatorSystem.class);
        validEntityBeforeSave(update);
        Long newVersion = baseMapper.selectVoById(update.getId()).getVersion()+1L;
        update.setVersion(newVersion);
        validateItemData(bo.getSystemItemAddBo());
        int updateResult = baseMapper.updateById(update);
        if (updateResult > 0) {
            systemItemRepository.deleteSystemItemBySystemId(bo.getId());
            this.saveSystemItem(bo.getSystemItemAddBo(), bo.getId(), null, bo.getBizType());
        }
        return updateResult > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizIndicatorSystem entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除指标体系
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 批量删除指标体系
     */
    @Override
    public Boolean deleteWithValidById(Long id, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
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
     * 应用指标体系
     *
     * @param id
     * @return
     */
    @Override
    public Boolean apply(Long id) {
        int update = baseMapper.update(null, new LambdaUpdateWrapper<BizIndicatorSystem>()
            .set(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode())
            .eq(BizIndicatorSystem::getId, id)
            .eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.NOT_APPLY.getCode()));
        if (update < 1) {
            throw new ValidateParamException("指标体系不存在或应用失败");
        }

        return update > 0;
    }

    @Override
    public BizIndicatorSystemVo selectSelectByField(String fieldAdvantage) {
        return baseMapper.selectVoOne(new LambdaQueryWrapper<BizIndicatorSystem>()
            .eq(BizIndicatorSystem::getModelField, fieldAdvantage)
            .eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.DEVELOPER_SELECT.getCode())
            .eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode())
            .last("limit 1")
        );
    }

    @Override
    public BizIndicatorSystemVo querySelectDataByBizType() {
        return baseMapper.selectVoOne(new LambdaQueryWrapper<BizIndicatorSystem>()
            .eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.DEVELOPER_SELECT.getCode())
            .eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode())
            .last("limit 1")
        );
    }
}
