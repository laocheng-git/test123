package com.ruoyi.common.utils;

import org.apache.tika.Tika;

public class FileUtils {

    // 获取文件类型
    public static String getFileType(byte[] fileData)  {
        try {
            Tika tika = new Tika();
            return tika.detect(fileData).split("/")[1]; // 获取文件的扩展类型（例如 tar, zip）
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }



}
