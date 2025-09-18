package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.NeeDemandStatisticsVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;

import java.util.Collection;
import java.util.List;

/**
 * 需求流程审批Service接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface INeeProcedureInfoService {

    /**
     * 查询需求流程审批
     */
    NeeProcedureInfoVo queryById(Long id);

    /**
     * 查询需求流程审批列表
     */
    TableDataInfo<NeeProcedureInfoVo> queryPageList(NeeProcedureInfoBo bo, PageQuery pageQuery);

    /**
     * 需求提报（全部--按热度排序）
     */
    TableDataInfo<NeeProcedureInfoVo> allDemandList(NeeProcedureInfoBo bo, PageQuery pageQuery);

    /**
     * 需求整合下发列表
     */
    List<NeeProcedureInfoVo> demandIntegrationList(NeeProcedureInfoBo bo);

    /**
     * 需求任务管理列表
     */
    List<NeeProcedureInfoVo> demandTaskList(NeeProcedureInfoBo bo);

    /**
     * 获取整合需求流程状态
     * */
    Long getIntegrateDemandState(List<Long> ids);

    /**
     * 查询需求流程审批列表
     */
    List<NeeProcedureInfoVo> queryList(NeeProcedureInfoBo bo);

    /**
     * 需求整合查询需求列表
     */
    List<NeeProcedureInfoVo> integrateDemandList(NeeProcedureInfoBo bo);

    /**
     * 新增需求流程审批
     */
    Long insertByBo(NeeProcedureInfoBo bo);

    /**
     * 需求整合+模型遴选
     */
    Boolean demandIntegration(NeeProcedureInfoBo bo);

    /**
     * 需求下发
     */
    Boolean demandDistribution(NeeProcedureInfoBo bo);

    /**
     * 需求迭代
     */
    Boolean demandIterate(NeeProcedureInfoBo bo);

    /**
     * 撤销需求
     */
    Boolean cancelDemand(Long id);

    /**
     * 修改需求流程审批
     */
    Boolean updateByBo(NeeProcedureInfoBo bo, String codeType);

    /**
     * 批量审批
     */
    Boolean batchApproval(List<NeeProcedureInfoBo> boList);

    /**
     * 校验并批量删除需求流程审批信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 需求统计
     */
    NeeDemandStatisticsVo DemandStatistics(NeeProcedureInfoBo bo);

    List<NeeProcedureInfo> queryRelationFinishNeeInfoList(Long userId);
}
