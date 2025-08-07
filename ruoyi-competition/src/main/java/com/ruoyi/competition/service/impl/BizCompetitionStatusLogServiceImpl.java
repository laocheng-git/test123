package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionStatusLog;
import com.ruoyi.competition.domain.bo.BizCompetitionStatusLogBo;
import com.ruoyi.competition.domain.vo.BizCompetitionStatusLogVo;
import com.ruoyi.competition.enums.CompetitionLogStatusEnum;
import com.ruoyi.competition.mapper.BizCompetitionStatusLogMapper;
import com.ruoyi.competition.service.IBizCompetitionStatusLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 赛事状态追踪Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionStatusLogServiceImpl implements IBizCompetitionStatusLogService {

    private final BizCompetitionStatusLogMapper baseMapper;

    /**
     * 查询赛事状态追踪
     */
    @Override
    public BizCompetitionStatusLogVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事状态追踪列表
     */
    @Override
    public TableDataInfo<BizCompetitionStatusLogVo> queryPageList(BizCompetitionStatusLogBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionStatusLog> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionStatusLogVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事状态追踪列表
     */
    @Override
    public List<BizCompetitionStatusLogVo> queryList(BizCompetitionStatusLogBo bo) {
        LambdaQueryWrapper<BizCompetitionStatusLog> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionStatusLog> buildQueryWrapper(BizCompetitionStatusLogBo bo) {
        LambdaQueryWrapper<BizCompetitionStatusLog> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionStatusLog::getCompetitionId, bo.getCompetitionId());
        lqw.eq(bo.getStatusId() != null, BizCompetitionStatusLog::getStatusId, bo.getStatusId());
        lqw.like(StringUtils.isNotBlank(bo.getStatusName()), BizCompetitionStatusLog::getStatusName, bo.getStatusName());
        lqw.eq(bo.getOperateUserId() != null, BizCompetitionStatusLog::getOperateUserId, bo.getOperateUserId());
        lqw.like(StringUtils.isNotBlank(bo.getOperateUserName()), BizCompetitionStatusLog::getOperateUserName, bo.getOperateUserName());
        lqw.eq(bo.getOperateTime() != null, BizCompetitionStatusLog::getOperateTime, bo.getOperateTime());
        lqw.eq(StringUtils.isNotBlank(bo.getAuditResult()), BizCompetitionStatusLog::getAuditResult, bo.getAuditResult());
        lqw.eq(StringUtils.isNotBlank(bo.getAuditOpinion()), BizCompetitionStatusLog::getAuditOpinion, bo.getAuditOpinion());

        lqw.orderByAsc(BizCompetitionStatusLog::getCreateTime);
        return lqw;
    }

    /**
     * 新增赛事状态追踪
     */
    @Override
    public Boolean insertByBo(BizCompetitionStatusLogBo bo) {
        BizCompetitionStatusLog add = BeanUtil.toBean(bo, BizCompetitionStatusLog.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事状态追踪
     */
    @Override
    public Boolean updateByBo(BizCompetitionStatusLogBo bo) {
        BizCompetitionStatusLog update = BeanUtil.toBean(bo, BizCompetitionStatusLog.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionStatusLog entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事状态追踪
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public BizCompetitionStatusLogVo getApprovalPassDetail(Long competitionId) {

        BizCompetitionStatusLogVo competitionStatusLog = baseMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionStatusLog>()
            .eq(BizCompetitionStatusLog::getCompetitionId, competitionId)
            .eq(BizCompetitionStatusLog::getStatusId, CompetitionLogStatusEnum.PASS.getCode()).last("limit 1"));
        return competitionStatusLog;
    }

    @Override
    public BizCompetitionStatusLogVo getApprovalRejectDetail(Long competitionId) {
        BizCompetitionStatusLogVo competitionStatusLog = baseMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionStatusLog>()
            .eq(BizCompetitionStatusLog::getCompetitionId, competitionId)
            .eq(BizCompetitionStatusLog::getStatusId, CompetitionLogStatusEnum.NOT_PASS.getCode()).last("limit 1"));
        return competitionStatusLog;
    }
}
