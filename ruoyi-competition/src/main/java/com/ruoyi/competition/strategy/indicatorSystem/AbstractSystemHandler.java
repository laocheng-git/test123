package com.ruoyi.competition.strategy.indicatorSystem;

import javax.annotation.PostConstruct;

/**
 * @author zhangyd
 */
public abstract class AbstractSystemHandler implements SystemHandler {

    @PostConstruct
    public void init() {
        SystemHandlerHolder.register(this.getBizType(), this);
    }
}
