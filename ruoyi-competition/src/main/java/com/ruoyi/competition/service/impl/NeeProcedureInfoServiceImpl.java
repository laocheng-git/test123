package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.competition.enums.NeedStatusEnum;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.service.INeeProcedureInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 需求流程审批Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class NeeProcedureInfoServiceImpl implements INeeProcedureInfoService {

    private final NeeProcedureInfoMapper baseMapper;

    /**
     * 查询需求流程审批
     */
    @Override
    public NeeProcedureInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求流程审批列表
     */
    @Override
    public TableDataInfo<NeeProcedureInfoVo> queryPageList(NeeProcedureInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        Page<NeeProcedureInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求流程审批列表
     */
    @Override
    public List<NeeProcedureInfoVo> queryList(NeeProcedureInfoBo bo) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeProcedureInfo> buildQueryWrapper(NeeProcedureInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeProcedureInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, NeeProcedureInfo::getUserId, bo.getUserId());
        lqw.eq(bo.getIterateModelId() != null, NeeProcedureInfo::getIterateModelId, bo.getIterateModelId());
        lqw.eq(bo.getDemandIterateId() != null, NeeProcedureInfo::getDemandIterateId, bo.getDemandIterateId());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandType()), NeeProcedureInfo::getDemandType, bo.getDemandType());
        lqw.eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeProcedureInfo::getBelongingField, bo.getBelongingField());
        lqw.eq(StringUtils.isNotBlank(bo.getTaskScene()), NeeProcedureInfo::getTaskScene, bo.getTaskScene());
        lqw.eq(StringUtils.isNotBlank(bo.getTaskDirection()), NeeProcedureInfo::getTaskDirection, bo.getTaskDirection());
        lqw.like(StringUtils.isNotBlank(bo.getDemandName()), NeeProcedureInfo::getDemandName, bo.getDemandName());
        lqw.eq(StringUtils.isNotBlank(bo.getTechniqueClass()), NeeProcedureInfo::getTechniqueClass, bo.getTechniqueClass());
        lqw.eq(StringUtils.isNotBlank(bo.getReleaseScope()), NeeProcedureInfo::getReleaseScope, bo.getReleaseScope());
        lqw.eq(StringUtils.isNotBlank(bo.getKeyWords()), NeeProcedureInfo::getKeyWords, bo.getKeyWords());
        lqw.eq(bo.getDeadline() != null, NeeProcedureInfo::getDeadline, bo.getDeadline());
        lqw.eq(bo.getDemandFileId() != null, NeeProcedureInfo::getDemandFileId, bo.getDemandFileId());
        lqw.eq(bo.getDataSetId() != null, NeeProcedureInfo::getDataSetId, bo.getDataSetId());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandDescribeText()), NeeProcedureInfo::getDemandDescribeText, bo.getDemandDescribeText());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandDescribeMind()), NeeProcedureInfo::getDemandDescribeMind, bo.getDemandDescribeMind());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandCheckState()), NeeProcedureInfo::getDemandCheckState, bo.getDemandCheckState());
        return lqw;
    }

    /**
     * 新增需求流程审批
     */
    @Override
    public Boolean insertByBo(NeeProcedureInfoBo bo) {
        NeeProcedureInfo add = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求流程审批
     */
    @Override
    public Boolean updateByBo(NeeProcedureInfoBo bo) {
        NeeProcedureInfo update = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeProcedureInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求流程审批
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public List<BizRelateNeedVo> getNameList() {
        List<NeeProcedureInfoVo> neeProcedureInfoVos = baseMapper.selectVoList(new LambdaQueryWrapper<NeeProcedureInfo>()
            .in(NeeProcedureInfo::getDemandCheckState, Arrays.asList(NeedStatusEnum.DEVELOPING.getCode() + "", NeedStatusEnum.WAIT_ISSUE.getCode() + ""))
            .select(NeeProcedureInfo::getId, NeeProcedureInfo::getDemandName));
        if (CollectionUtil.isEmpty(neeProcedureInfoVos)) {
            return Collections.emptyList();
        }
        return neeProcedureInfoVos.stream().map(item -> {
            BizRelateNeedVo needVo = new BizRelateNeedVo();
            needVo.setId(item.getId());
            needVo.setName(item.getDemandName());
            return needVo;
        }).collect(Collectors.toList());
    }
}
