package com.ruoyi.competition.strategy.demandDataSet;


import javax.annotation.PostConstruct;

/**
 * @author czz
 */
public abstract class AbstractDatasetHandler implements DatasetHandler {

    @PostConstruct
    public void init() {
        DatasetHandlerHolder.register(this.getBizType(), this);
    }
}
