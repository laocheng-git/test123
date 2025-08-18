package com.ruoyi.competition.strategy.dataset;

import javax.annotation.PostConstruct;

/**
 * @author zhangyd
 */
public abstract class AbstractDatasetHandler implements DatasetHandler {

    @PostConstruct
    public void init() {
        DatasetHandlerHolder.register(this.getBizType(), this);
    }
}
