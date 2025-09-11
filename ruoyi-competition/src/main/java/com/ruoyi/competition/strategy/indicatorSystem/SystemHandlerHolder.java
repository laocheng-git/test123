package com.ruoyi.competition.strategy.indicatorSystem;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangyd
 */
public class SystemHandlerHolder {

    private static final ConcurrentMap<String, SystemHandler> HOLDER = new ConcurrentHashMap<>();

    public static void register(String type, SystemHandler handler) {
        HOLDER.putIfAbsent(type, handler);
    }

    public static SystemHandler fetch(String type) {
        return HOLDER.get(type);
    }


}
