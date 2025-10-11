package com.ruoyi.competition.controller.admin;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.service.IBizRelateNeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台管理—————赛事关联需求
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/relateNeed")
public class BizRelateNeedController extends BaseController {

    private final IBizRelateNeedService iBizRelateNeedService;


    /**
     * 关联需求列表
     * @return
     */
    @GetMapping("/getList")
    public R<List<BizRelateNeedVo>> getNameList(@RequestParam(required = false) Long id ) {

        List<BizRelateNeedVo> nameList = iBizRelateNeedService.getNameList(id);
        return R.ok(nameList);
    }

}
