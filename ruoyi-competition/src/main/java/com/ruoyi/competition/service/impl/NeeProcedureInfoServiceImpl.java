package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.constant.DemandUpdateType;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.NeeStateTracing;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.NeedLogStatusEnum;
import com.ruoyi.competition.enums.NeedStatusEnum;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.mapper.NeeStateTracingMapper;
import com.ruoyi.competition.service.INeeProcedureInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private final NeeStateTracingMapper stateTracingMapper;

    /**
     * 查询需求流程审批
     */
    @Override
    public NeeProcedureInfoVo queryById(Long id){
        //查询关联的流程审批信息
        List<NeeStateTracing> stateList = stateTracingMapper.selectList(new LambdaQueryWrapper<NeeStateTracing>()
            .eq(NeeStateTracing::getDemandId, id)
            /*.eq(NeeStateTracing::getUserId , LoginHelper.getUserId())*/);
        NeeProcedureInfoVo neeProcedureInfoVo = baseMapper.selectVoById(id);
        neeProcedureInfoVo.setListStateTracing(stateList);
        return neeProcedureInfoVo;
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
        lqw.like(StringUtils.isNotBlank(bo.getKeyWords()), NeeProcedureInfo::getKeyWords, bo.getKeyWords());
        lqw.eq(bo.getDeadline() != null, NeeProcedureInfo::getDeadline, bo.getDeadline());
        lqw.eq(bo.getDemandFileId() != null, NeeProcedureInfo::getDemandFileId, bo.getDemandFileId());
        lqw.eq(bo.getDataSetId() != null, NeeProcedureInfo::getDataSetId, bo.getDataSetId());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandDescribeText()), NeeProcedureInfo::getDemandDescribeText, bo.getDemandDescribeText());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandDescribeMind()), NeeProcedureInfo::getDemandDescribeMind, bo.getDemandDescribeMind());
        lqw.eq(bo.getDemandCheckState() != null, NeeProcedureInfo::getDemandCheckState, bo.getDemandCheckState());
        if(bo.getStartTime() != null && bo.getEntTime() != null){
            lqw.between(NeeProcedureInfo::getCreateTime , bo.getStartTime() , bo.getEntTime());
        }
        return lqw;
    }

    /**
     * 新增需求流程审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(NeeProcedureInfoBo bo) {
        NeeProcedureInfo add = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        validEntityBeforeSave(add);
        add.setDemandCheckState(NeedStatusEnum.WAIT_FEEDBACK.getCode())
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setDemandFileId(bo.getDemandFileId())  //需求文件
            .setDataSetId(bo.getDataSetId())    //数据集
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            //同步状态追踪数据
            this.syncStateTracing(add, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_CREATE.getCode());//已创建
        }
        return flag;
    }

    /**
     * 修改需求流程审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(NeeProcedureInfoBo bo, String codeType) {
        NeeProcedureInfo update = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        switch (codeType) {
            case DemandUpdateType.WAIT_FEEDBACK:
                update.setDemandCheckState(NeedStatusEnum.WAIT_FEEDBACK.getCode()); //待反馈
                break;
            case DemandUpdateType.WAIT_CHECK:
                update.setDemandCheckState(NeedStatusEnum.WAIT_CHECK.getCode()); //待核对
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_FEEDBACK.getCode());//已反馈
                break;
            case DemandUpdateType.WAIT_CONFIRM:
                update.setDemandCheckState(NeedStatusEnum.WAIT_CONFIRM.getCode()); //待确认
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_CHECK.getCode());//已核对
                break;
            case DemandUpdateType.WAIT_APPROVE:
                update.setDemandCheckState(NeedStatusEnum.WAIT_APPROVE.getCode()); //待审核
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_CONFIRM.getCode());//已确认
                break;
            case DemandUpdateType.WAIT_ISSUE:
                update.setDemandCheckState(NeedStatusEnum.WAIT_ISSUE.getCode()); //待下发
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_REVIEW.getCode());//已审核
                break;
            case DemandUpdateType.DEVELOPING:
                update.setDemandCheckState(NeedStatusEnum.DEVELOPING.getCode()); //开发中
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_ISSUE.getCode());//已下发
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.UNDER_DEVELOPMENT.getCode());//开发中
                break;
            case DemandUpdateType.COMPLETED:
                update.setDemandCheckState(NeedStatusEnum.COMPLETED.getCode()); //已完成
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.FINISHED.getCode());//已完成
                break;
                //TODO 以下状态追踪信息待确认
            case DemandUpdateType.CANCEL_NEED:
                update.setDemandCheckState(NeedStatusEnum.CANCEL_NEED.getCode()); //撤销需求
                break;
            case DemandUpdateType.MANAGER_REJECT:
                update.setDemandCheckState(NeedStatusEnum.MANAGER_REJECT.getCode()); //反馈驳回
                break;
            case DemandUpdateType.AUDIT_REJECT:
                update.setDemandCheckState(NeedStatusEnum.AUDIT_REJECT.getCode()); //审核驳回
                break;
            default:
                throw new RuntimeException("修改需求状态异常，请联系管理员。");
        }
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

    /**
     * 同步状态追踪数据
     * */
    public void syncStateTracing(NeeProcedureInfo add , String opinion , Long demandState){
        NeeStateTracing neeStateTracing = new NeeStateTracing();
        neeStateTracing.setDemandId(add.getId())
            .setUserId(LoginHelper.getUserId())
            .setDemandState(demandState)
            .setOperationalBy(LoginHelper.getUsername())
            .setOperationalDatetime(new Date())
            .setOperationalOpinion(opinion)
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        stateTracingMapper.insert(neeStateTracing);
    }
}
