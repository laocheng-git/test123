package com.ruoyi.common.utils;

import java.io.InputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class IpfsUtils {

    private final static String IPFS_GATEWAYS = "http://192.168.1.203:8080";

    private static final Map<String, String> MAGIC_NUMBERS = new HashMap<>();
    static {
        // 压缩文件类型的魔数
        MAGIC_NUMBERS.put("504B0304", "zip");
        MAGIC_NUMBERS.put("52617221", "rar");
        MAGIC_NUMBERS.put("377ABCAF271C", "7z");
        MAGIC_NUMBERS.put("1F8B08", "gzip");
        MAGIC_NUMBERS.put("425A68", "bzip2");
        MAGIC_NUMBERS.put("FD377A585A00", "xz");
        MAGIC_NUMBERS.put("7573746172", "tar"); // ustar
    }
    /**
     * 检测文件类型
     */
    public static String detectFileTypeFromCID(String cid) {
        try {
            String url = IPFS_GATEWAYS + "/ipfs/" + cid;
            byte[] header = fetchFileHeader(url, 12); // 读取12字节用于检测
            return detectFileTypeFromBytes(header);
        } catch (Exception e) {
            System.out.println("Gateway " + IPFS_GATEWAYS + " failed: " + e.getMessage());
            // 继续尝试下一个网关
        }
        return null;
    }


    /**
     * 获取文件头部字节
     */
    private static byte[] fetchFileHeader(String url, int headerSize) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Range", "bytes=0-" + (headerSize - 1));
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        int responseCode = connection.getResponseCode();
        if (responseCode != 200 && responseCode != 206) {
            throw new IOException("HTTP error: " + responseCode);
        }

        try (InputStream inputStream = connection.getInputStream()) {
            byte[] header = new byte[headerSize];
            int bytesRead = inputStream.read(header);

            if (bytesRead < headerSize) {
                byte[] truncatedHeader = new byte[bytesRead];
                System.arraycopy(header, 0, truncatedHeader, 0, bytesRead);
                return truncatedHeader;
            }

            return header;
        }
    }

    /**
     * 从字节数组检测文件类型
     */
    private static String detectFileTypeFromBytes(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return "unknown";
        }

        StringBuilder hexBuilder = new StringBuilder();
        for (byte b : bytes) {
            hexBuilder.append(String.format("%02X", b & 0xFF));
        }
        String hexHeader = hexBuilder.toString();

        // 检查压缩文件类型
        for (Map.Entry<String, String> entry : MAGIC_NUMBERS.entrySet()) {
            if (hexHeader.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "unknown";
    }

    /**
     * 判断是否为压缩文件类型
     */
    private static boolean isCompressedFileType(String fileType) {
        return MAGIC_NUMBERS.containsValue(fileType) ||
            fileType.equals("tar.gz") ||
            fileType.equals("tar.bz2") ||
            fileType.equals("tar.xz");
    }

}
