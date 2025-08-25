package com.ruoyi.competition.strategy.demandDataSet;


import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author czz
 */
public class DatasetHandlerHolder {

    private static final ConcurrentMap<String, DatasetHandler> HOLDER = new ConcurrentHashMap<>();

    public static void register(String type, DatasetHandler handler) {
        HOLDER.putIfAbsent(type, handler);
    }

    public static DatasetHandler fetch(String type) {
        return HOLDER.get(type);
    }


}
