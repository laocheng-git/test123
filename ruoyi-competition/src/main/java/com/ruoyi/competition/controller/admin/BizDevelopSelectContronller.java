package com.ruoyi.competition.controller.admin;

import cn.hutool.core.collection.CollectionUtil;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;
import com.ruoyi.competition.domain.vo.DevelopSelectDetailRespVo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.competition.enums.DevlopClassEnum;
import com.ruoyi.competition.service.*;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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
    private final IBizIndicatorSystemService bizIndicatorSystemService;
    private final IBizIndicatorSystemItemService bizIndicatorSystemItemService;
    private final ISysDictDataService dictDataService;
    private final INeeProcedureInfoService procedureInfoService;
    private final INeeDemandDeveloperInfoService neeDemandDeveloperInfoService;
    private final INeeDeveloperInfoBeforeService neeDeveloperInfoBeforeService;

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
/*
        List<BizSysUserVo> resultList = userService.selectUserListByCondition(reqBo.getUserName(), reqBo.getSex(), reqBo.getWorkPlace(), reqBo.getDeptName(), reqBo.getLocation(), reqBo.getTechnicalAdvantage(), reqBo.getFieldAdvantage());
        return R.ok(resultList);*/

        List<NeeDeveloperInfoBeforeVo> developerInfoBeforeVoList = neeDeveloperInfoBeforeService.selectList(reqBo);
//        List<NeeDeveloperInfoBeforeVo> developerInfoBeforeVoList = neeDeveloperInfoBeforeService.selectList(reqBo.getUserName(), reqBo.getSex(), reqBo.getWorkPlace(), reqBo.getDeptName(), reqBo.getLocation(), reqBo.getTechnicalAdvantage(), reqBo.getFieldAdvantage());
        return R.ok(developerInfoBeforeVoList);
    }

    /**
     * 获取人员详情
     */
    @GetMapping("/detail/{userId}")
    public R<DevelopSelectDetailRespVo> detail(@PathVariable Long userId) {
        DevelopSelectDetailRespVo detailRespVo = new DevelopSelectDetailRespVo();
        BizSysUserVo userByAccount = userService.getUserByAccount(userId.toString(), true);
        detailRespVo.setBizSysUserVo(userByAccount);

        if (userByAccount == null || StringUtils.isBlank(userByAccount.getFieldAdvantage())) {
            return R.ok(detailRespVo);
        }


        BizIndicatorSystemVo bizIndicatorSystemVo = bizIndicatorSystemService.querySelectDataByBizType();
       /* BizIndicatorSystemVo bizIndicatorSystemVo = bizIndicatorSystemService.selectSelectByField(userByAccount.getFieldAdvantage());
        if (bizIndicatorSystemVo==null) {
            log.info("{} 未找到匹配的指标体系", userByAccount.getFieldAdvantage());
            return R.ok(detailRespVo);
        }*/

        List<BizIndicatorSystemItemVo> itemVoList = bizIndicatorSystemItemService.queryListBySystemId(bizIndicatorSystemVo.getId());
        if (CollectionUtil.isEmpty(itemVoList)) {
            log.info("{} 未找到指标体系下的指标项", bizIndicatorSystemVo.getId());
            return R.ok(detailRespVo);
        }
        SysDictData dictDataQ = new SysDictData();
        dictDataQ.setDictType("technical_classification");
        List<SysDictData> dictDataList = dictDataService.selectDictDataList(dictDataQ);


        List<BizIndicatorSystemItemVo> level2List = itemVoList.stream().filter(item -> item.getNodeLevel() == 2L).collect(Collectors.toList());
        List<DevelopSelectDetailRespVo.Level2NodeVO> level2NodeList = this.convertToLevel2(level2List, userByAccount, dictDataList.size());
        detailRespVo.setLevel2Nodes(level2NodeList);
        List<DevelopSelectDetailRespVo.Level2_3NodeVO> level2_3NodeList = this.convertToLevel2_3(itemVoList);
        detailRespVo.setLevel2_3Nodes(level2_3NodeList);
        return R.ok(detailRespVo);
    }

    private List<DevelopSelectDetailRespVo.Level2_3NodeVO> convertToLevel2_3(List<BizIndicatorSystemItemVo> list) {
        return list.stream().filter(s -> s.getNodeLevel() == 2L).map(item -> {
            DevelopSelectDetailRespVo.Level2_3NodeVO nodeVO = new DevelopSelectDetailRespVo.Level2_3NodeVO();
            nodeVO.setLevel2Node(item.getId());
            nodeVO.setLevel2NodeName(item.getNodeName());
            nodeVO.setIndicatorClassId(item.getIndicatorClass());
            nodeVO.setIndicatorClassName(belongFieldMap.get(item.getIndicatorClass()+""));
            nodeVO.setLevel3Nodes(this.getChildList(item.getId(), list));
            return nodeVO;
        }).collect(Collectors.toList());
    }

    private List<DevelopSelectDetailRespVo.Level3Node> getChildList(Long id, List<BizIndicatorSystemItemVo> level3List) {
        return level3List.stream().filter(s -> s.getNodeParent().equals(id)).map(item -> {
            DevelopSelectDetailRespVo.Level3Node nodeVO = new DevelopSelectDetailRespVo.Level3Node();
            nodeVO.setLevel3Node(item.getId());
            nodeVO.setLevel3NodeName(item.getNodeName());
            nodeVO.setIndicatorClassId(item.getIndicatorClass());
            nodeVO.setIndicatorClassName(belongFieldMap.get(item.getIndicatorClass()+""));
            nodeVO.setScore(item.getIndicatorWeight());
            return nodeVO;
        }).collect(Collectors.toList());
    }

    private List<DevelopSelectDetailRespVo.Level2NodeVO> convertToLevel2(List<BizIndicatorSystemItemVo> list, BizSysUserVo userByAccount, int technicalSize) {
        List<DevelopSelectDetailRespVo.Level2NodeVO> resultList = new ArrayList<>();
        for (BizIndicatorSystemItemVo item : list) {
            DevelopSelectDetailRespVo.Level2NodeVO nodeVO = new DevelopSelectDetailRespVo.Level2NodeVO();
            nodeVO.setLevel2Node(item.getId());
            nodeVO.setLevel2NodeName(item.getNodeName());
            nodeVO.setIndicatorClassId(item.getIndicatorClass());
            nodeVO.setIndicatorWeight(item.getIndicatorWeight());
            nodeVO.setIndicatorClassName(belongFieldMap.get(item.getIndicatorClass()+""));

            String nodeName = item.getNodeName();
            if(DevlopClassEnum.TECHNICAL_SPECIALITY.getMsg().equals(nodeName)) {
                String fieldAdvantage = userByAccount.getFieldAdvantage();
                if (StringUtils.isBlank(fieldAdvantage)) {
                    nodeVO.setScore(0D);
                }
                int advantageLen = fieldAdvantage.split(",").length;
                nodeVO.setScore(item.getIndicatorWeight() * advantageLen / technicalSize);
            } else if (DevlopClassEnum.DEVELOPMENT_EFFICIENCY.getMsg().equals(nodeName)) {
                // 如果是赛事相关的查询赛事 ， 如果是新研、迭代看开发数据
                List<NeeProcedureInfo> neeProcedureInfoList = procedureInfoService.queryRelationFinishNeeInfoList(userByAccount.getUserId());
            } else {
                nodeVO.setScore(item.getIndicatorWeight());
            }
            resultList.add(nodeVO);
        }
        return resultList;
    }
}
