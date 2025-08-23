package com.ruoyi.competition.controller.demand;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.vo.GenerateDescriptionsVo;
import com.ruoyi.competition.service.OllamaOperateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ollama操作controller
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/ollamaOperate")
public class OllamaOperateController extends BaseController {

    private final OllamaOperateService ollamaOperateService;

    /**
     * 根据关键字生成需求描述
     * */
    @GetMapping("/generateDescriptionsByKeyWords")
    public R<String> insertRecord(GenerateDescriptionsVo vo) {
        return R.ok("SUCCESS", ollamaOperateService.generateDescriptionsByKeyWords(vo));
    }

}
