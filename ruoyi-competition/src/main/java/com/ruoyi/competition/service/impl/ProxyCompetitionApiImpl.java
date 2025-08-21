package com.ruoyi.competition.service.impl;

import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import com.ruoyi.competition.service.IProxyCompetitionApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author zhangyd
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class ProxyCompetitionApiImpl implements IProxyCompetitionApi {

    private final IBizCompetitionInfoService bizCompetitionInfoService;

    @Override
    public BizCompetitionInfoVo queryById(Long id) {
        return bizCompetitionInfoService.queryById( id);
    }

    @Override
    public Boolean updateById(BizCompetitionInfo update) {
        return bizCompetitionInfoService.updateById(update);
    }
}
