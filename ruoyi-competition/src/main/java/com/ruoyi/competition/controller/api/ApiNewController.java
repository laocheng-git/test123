package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.competition.domain.bo.BizNewsBo;
import com.ruoyi.competition.domain.vo.BizNewsVo;
import com.ruoyi.competition.enums.NewsStatusEnum;
import com.ruoyi.competition.service.IBizNewsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhangyd
 */
@Tag(name = "用户端接口————赛事新闻Controller", description = "用户端接口————赛事新闻")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/news")
public class ApiNewController extends BaseController {

    private final IBizNewsService bizNewsService;


    /**
     * 新闻列表
     * @return
     */
    @RequestMapping("/list")
    public R<List<BizNewsVo>> list() {
        BizNewsBo bizNewsBo = new BizNewsBo();
        bizNewsBo.setStatus(NewsStatusEnum.RELEASE.getCode());
        return R.ok(bizNewsService.queryList(bizNewsBo));
    }
}
