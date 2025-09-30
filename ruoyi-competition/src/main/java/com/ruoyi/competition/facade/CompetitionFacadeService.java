package com.ruoyi.competition.facade;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.BizEcoCommunity;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoBo;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.api.ApiTeamReqBo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class CompetitionFacadeService {

    private final IBizCompetitionInfoService iBizCompetitionInfoService;
    private final IBizCompetitionModelService bizCompetitionModelService;
    private final IBizCompetitionCollectService bizCompetitionCollectService;
    private final IBizCompetitionTeamApplyService applyService;
    private final IBizEcoCommunityService bizEcoCommunityService;

    public TableDataInfo<BizCompetitionInfoVo> page(BizCompetitionInfoBo bo, PageQuery pageQuery) {
        return iBizCompetitionInfoService.queryPageList(bo, pageQuery);
    }

    public BizCompetitionInfoVo queryById(Long competitionId) {
        return iBizCompetitionInfoService.queryById(competitionId);
    }

    public List<BizCompetitionInfo> getBatchCompetitionIdList() {
        return iBizCompetitionInfoService.getBatchCompetitionIdList();
    }


    public Boolean submitTeamModel(ApiUserReqBo.SubmitTeamModelBo bo) throws Exception {
        return bizCompetitionModelService.submitTeamModel(bo);
    }

    public Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo) throws Exception {
        return bizCompetitionModelService.submitPersonalModel(bo);
    }

    public TableDataInfo<BizCompetitionModelVo> queryModelPageList(BizCompetitionModelBo modelBo, PageQuery pageQuery) {
        return bizCompetitionModelService.queryPageList(modelBo, pageQuery);
    }

    public List<BizCompetitionInfoVo> relatedCompetitionList() {
        return iBizCompetitionInfoService.relatedCompetitionList();
    }

    public List<BizCompetitionInfoVo> myCollectCompetitionList(Long bizType) {
        return bizCompetitionCollectService.myCollectCompetitionList(bizType);
    }

    public List<BizEcoCommunityVo> myCollectCommentList(Long bizType) {
        return bizCompetitionCollectService.myCollectCommentList(bizType);
    }

    public List<BizCompetitionTeamApplyVo> applyList() {
        return applyService.applyList();
    }

    public boolean applyPass(ApiTeamReqBo.ApplyPassBo bo) {
        return applyService.applyPass(bo);
    }

    public boolean applyRefuse(ApiTeamReqBo.ApplyRefuseBo bo) {
        return applyService.applyRefuse(bo);
    }

    public List<BizEcoCommunityVo> selectCommentListByIds(List<Long> ids) {
        return bizEcoCommunityService.selectVoList(new LambdaQueryWrapper<BizEcoCommunity>()
            .in(BizEcoCommunity::getId, ids)
            .orderByDesc(BizEcoCommunity::getCreateTime));
    }
}
