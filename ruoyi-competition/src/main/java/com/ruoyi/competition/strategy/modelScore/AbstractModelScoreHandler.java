package com.ruoyi.competition.strategy.modelScore;


import javax.annotation.PostConstruct;

public abstract class AbstractModelScoreHandler implements ModelScoreHandler{

    @PostConstruct
    public void init() {
        ModelScoreHandlerHolder.register(this.getAlgorithmMethod(), this);
    }
}
