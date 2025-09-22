package com.ruoyi.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;

public class DoubleUtils {

    public static Double randomScale2Value(Integer min, Integer max) {
        double randomValue = min + (Math.random() * (max- min));

        // 保留两位小数
        DecimalFormat df = new DecimalFormat("0.00");
        String formattedValue = df.format(randomValue);
        return Double.valueOf(formattedValue);
    }

    /**
     * 保留两位小数
     *
     * @param value 需要处理的数值
     * @return 保留两位小数后的结果
     */
    public static Double formatTwoDecimal(Double value) {
        if (value == null) {
            return null;
        }
        BigDecimal bigDecimal = new BigDecimal(value);
        return bigDecimal.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
