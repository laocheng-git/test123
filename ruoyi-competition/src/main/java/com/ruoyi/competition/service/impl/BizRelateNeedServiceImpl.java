package com.ruoyi.competition.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.competition.enums.CompetitionStatusEnum;
import com.ruoyi.competition.enums.DemandTypeEnum;
import com.ruoyi.competition.enums.NeedStatusEnum;
import com.ruoyi.competition.mapper.NeeProcedureInfoMapper;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizRelateNeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 赛事关联需求Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@RequiredArgsConstructor
@Service
public class BizRelateNeedServiceImpl implements IBizRelateNeedService {

    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final CompetitionInfoRepository competitionInfoRepository;


    @Override
    public List<BizRelateNeedVo> getNameList(Long id) {
        List<NeeProcedureInfoVo> neeProcedureInfoVos = neeProcedureInfoMapper.selectVoList(new LambdaQueryWrapper<NeeProcedureInfo>()
            .eq(NeeProcedureInfo::getDemandType, DemandTypeEnum.SS.getName())
            .eq(NeeProcedureInfo::getUserId, LoginHelper.getUserId())
            .eq(id!=null,NeeProcedureInfo::getId, id)
            .in(NeeProcedureInfo::getDemandCheckState, Arrays.asList(NeedStatusEnum.DEVELOPING.getCode() + "", NeedStatusEnum.WAIT_ISSUE.getCode() + ""))
            .select(NeeProcedureInfo::getId, NeeProcedureInfo::getDemandName, NeeProcedureInfo::getTechniqueClass));
        if (CollectionUtil.isEmpty(neeProcedureInfoVos)) {
            return Collections.emptyList();
        }

        List<Long> needIdList = neeProcedureInfoVos.stream().map(NeeProcedureInfoVo::getId).collect(Collectors.toList());
        List<BizCompetitionInfoVo> bizCompetitionInfoVos = competitionInfoRepository.selectVoList(new LambdaQueryWrapper<BizCompetitionInfo>().in(BizCompetitionInfo::getNeedId, needIdList)
            .in(BizCompetitionInfo::getStatus, Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.REGISTRATION_ENDED.getCode(),
                CompetitionStatusEnum.RESULT_PUBLISHED.getCode(),
                CompetitionStatusEnum.FINISH.getCode()
            )));
        List<Long> useNeedIdList = bizCompetitionInfoVos.stream().map(BizCompetitionInfoVo::getNeedId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(useNeedIdList)) {
            neeProcedureInfoVos = neeProcedureInfoVos.stream().filter(item -> !useNeedIdList.contains(item.getId())).collect(Collectors.toList());
        }
        return neeProcedureInfoVos.stream().map(item -> {
            BizRelateNeedVo needVo = new BizRelateNeedVo();
            needVo.setId(item.getId());
            needVo.setName(item.getDemandName());
            needVo.setTechniqueClass(item.getTechniqueClass());
            return needVo;
        }).collect(Collectors.toList());
    }
}
