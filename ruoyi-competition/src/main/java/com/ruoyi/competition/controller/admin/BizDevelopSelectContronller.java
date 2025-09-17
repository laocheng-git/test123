package com.ruoyi.competition.controller.admin;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.NeeDeveloperScore;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.domain.vo.DevelopSelectDetailRespVo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.competition.domain.vo.NeeDeveloperScoreVo;
import com.ruoyi.competition.jobs.DevelopCalcScoreJob;
import com.ruoyi.competition.mapper.NeeDeveloperScoreMapper;
import com.ruoyi.competition.service.INeeDeveloperInfoBeforeService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 后台管理—————开发者遴选
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/develop/selector")
public class BizDevelopSelectContronller {

    private final ISysUserService userService;
    private final INeeDeveloperInfoBeforeService neeDeveloperInfoBeforeService;
    private final NeeDeveloperScoreMapper neeDeveloperScoreMapper;
    private final DevelopCalcScoreJob developCalcScoreJob;


    private static Map<String, String> belongFieldMap = new HashMap<>();

    static {
        belongFieldMap = convertDictDataToMap("belong_field");
    }

    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }
    /**
     * 人员匹配
     */
    @PostMapping("/matchUser")
    public R<List<NeeDeveloperInfoBeforeVo>> matchUser(@RequestBody DevelopSelectMatchReqBo reqBo) {
        List<NeeDeveloperInfoBeforeVo> developerInfoBeforeVoList = neeDeveloperInfoBeforeService.selectList(reqBo);

        if (CollectionUtil.isNotEmpty(developerInfoBeforeVoList)) {
            int allSize = developerInfoBeforeVoList.size();
            List<NeeDeveloperInfoBeforeVo> collect = developerInfoBeforeVoList.stream().filter(item -> item.getAbilityEvaluation() != null).collect(Collectors.toList());
            if (allSize != collect.size()) {
                developCalcScoreJob.calcScore();
            }
            developerInfoBeforeVoList = neeDeveloperInfoBeforeService.selectList(reqBo);
        }
        return R.ok(developerInfoBeforeVoList);
    }

    /**
     * 获取人员详情
     */
    @GetMapping("/detail/{userId}")
    public R<DevelopSelectDetailRespVo> detail(@PathVariable Long userId) {
        DevelopSelectDetailRespVo detailRespVo = new DevelopSelectDetailRespVo();
        NeeDeveloperInfoBeforeVo neeDeveloperInfoBeforeVo = neeDeveloperInfoBeforeService.queryById(userId);
        detailRespVo.setNeeDeveloperInfoBeforeVo(neeDeveloperInfoBeforeVo);

        NeeDeveloperScoreVo neeDeveloperScoreVo = neeDeveloperScoreMapper.selectVoOne(new LambdaQueryWrapper<NeeDeveloperScore>().eq(NeeDeveloperScore::getUserId, userId)
            .orderByDesc(NeeDeveloperScore::getCreateTime)
            .last("limit 1")
        );
        if (neeDeveloperScoreVo == null) {
            developCalcScoreJob.calcScore();

            neeDeveloperScoreVo = neeDeveloperScoreMapper.selectVoOne(new LambdaQueryWrapper<NeeDeveloperScore>().eq(NeeDeveloperScore::getUserId, userId)
                .orderByDesc(NeeDeveloperScore::getCreateTime)
                .last("limit 1")
            );
        }

        if (neeDeveloperScoreVo !=null) {
            String level2ScoreJson = neeDeveloperScoreVo.getLevel2ScoreJson();
            String level3ScoreJson = neeDeveloperScoreVo.getLevel3ScoreJson();

            List<DevelopSelectDetailRespVo.Level2NodeVO> level2NodeVOList = JsonUtils.parseArray(level2ScoreJson, DevelopSelectDetailRespVo.Level2NodeVO.class);
            List<DevelopSelectDetailRespVo.Level2_3NodeVO> level3NodeVOList = JsonUtils.parseArray(level3ScoreJson, DevelopSelectDetailRespVo.Level2_3NodeVO.class);

            detailRespVo.setLevel2Nodes(level2NodeVOList);
            detailRespVo.setLevel2_3Nodes(level3NodeVOList);
        }


        return R.ok(detailRespVo);
    }

}
