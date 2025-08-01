package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionInfoBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Tag(name = "赛事Controller", description = "赛事")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/competition")
public class ApiCompetitionController extends BaseController {

    private final IBizCompetitionInfoService bizCompetitionInfoService;

    /**
     * 赛事列表
     * @param apiCompetiontionInfoBo
     * @return
     */
    @PostMapping("/list")
    public R<List<BizCompetitionInfoVo>> list(@RequestBody ApiCompetiontionInfoBo apiCompetiontionInfoBo) {

       return R.ok(bizCompetitionInfoService.queryApiList(apiCompetiontionInfoBo));
    };
}
