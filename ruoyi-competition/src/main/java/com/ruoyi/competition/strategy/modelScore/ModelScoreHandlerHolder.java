package com.ruoyi.competition.strategy.modelScore;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class ModelScoreHandlerHolder {

    private static final ConcurrentMap<String, ModelScoreHandler> HOLDER = new ConcurrentHashMap<>();

    public static void register(String algorithmMethod, ModelScoreHandler handler) {
        HOLDER.putIfAbsent(algorithmMethod, handler);
    }

    public static ModelScoreHandler fetch(String algorithmMethod) {
        return HOLDER.get(algorithmMethod);
    }
}
