package com.ruoyi.common.utils;

import java.text.DecimalFormat;

public class DoubleUtils {

    public static Double randomScale2Value(Integer min, Integer max) {
        double randomValue = min + (Math.random() * (max- min));

        // 保留两位小数
        DecimalFormat df = new DecimalFormat("0.00");
        String formattedValue = df.format(randomValue);
        return Double.valueOf(formattedValue);
    }
}
