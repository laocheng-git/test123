package com.ruoyi.test;

import io.ipfs.api.IPFS;
import io.ipfs.multihash.Multihash;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class IpfsTest {
    private static final String IPFS_URL = "/ip4/192.168.1.203/tcp/5001"; // IPFS node address
    private static final String IPFS_GATEWAY = "http://192.168.1.203:8080";

    // 常见文件类型的魔数字典
    private static final Map<String, String> MAGIC_NUMBERS = new HashMap<>();

    static {
        // 图片类型
        MAGIC_NUMBERS.put("FFD8FF", "image/jpeg");
        MAGIC_NUMBERS.put("89504E47", "image/png");
        MAGIC_NUMBERS.put("47494638", "image/gif");
        MAGIC_NUMBERS.put("49492A00", "image/tiff");
        MAGIC_NUMBERS.put("4D4D002A", "image/tiff");
        MAGIC_NUMBERS.put("52494646", "image/webp");

        // 文档类型
        MAGIC_NUMBERS.put("25504446", "application/pdf");
        MAGIC_NUMBERS.put("D0CF11E0", "application/msword"); // DOC, XLS, PPT


        // 压缩文件
        MAGIC_NUMBERS.put("504B0304", "application/zip"); // ZIP, DOCX, XLSX
        MAGIC_NUMBERS.put("52617221", "application/x-rar");
        MAGIC_NUMBERS.put("377ABCAF271C", "application/x-7z");
        MAGIC_NUMBERS.put("xxxxxxxx", "application/x-tar");
        MAGIC_NUMBERS.put("1F8B08", "application/gzip");
        MAGIC_NUMBERS.put("425A68", "application/x-bzip2");
        MAGIC_NUMBERS.put("FD377A585A00", "application/x-xz");
        MAGIC_NUMBERS.put("1F8B08", "application/gzip");
        MAGIC_NUMBERS.put("52617221", "application/x-rar");
        MAGIC_NUMBERS.put("52617221", "application/x-rar");


        // 音频视频类型
        MAGIC_NUMBERS.put("49443303", "audio/mpeg");
        MAGIC_NUMBERS.put("664C6143", "audio/flac");
        MAGIC_NUMBERS.put("4F676753", "audio/ogg");
        MAGIC_NUMBERS.put("000001BA", "video/mpeg");
        MAGIC_NUMBERS.put("000001B3", "video/mpeg");
        MAGIC_NUMBERS.put("66747970", "video/mp4");

        // 可执行文件
        MAGIC_NUMBERS.put("7F454C46", "application/x-executable"); // ELF
        MAGIC_NUMBERS.put("4D5A9000", "application/x-dosexec"); // EXE
    }
    public static void main(String[] args) throws IOException {

        IPFS ipfs = new IPFS(IPFS_URL);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58("Qma7wePdecR2UAYQHQj3KUtUFdsx7fkfi6oXwDdZ4KfmWk");


        String fileType = detectFileTypeFromIPFS("Qma7wePdecR2UAYQHQj3KUtUFdsx7fkfi6oXwDdZ4KfmWk", IPFS_GATEWAY);
        System.out.println("File Type: " + fileType);
        byte[] fileData = ipfs.cat(fileHash);

        // 创建目标文件路径
        String fileName = "aaa.tar";
        String filePath = "D:/Program Files/Desktop/13x/ipfs/"+fileName;
        File ipfsFile = new File(filePath);

        // 确保目录存在
        if (!ipfsFile.getParentFile().exists()) {
            ipfsFile.getParentFile().mkdirs();
        }

        // 将数据写入文件
        try (FileOutputStream fos = new FileOutputStream(ipfsFile)) {
            fos.write(fileData);
        }
    }

    /**
     * 从IPFS网关获取文件并检测类型
     */
    public static String detectFileTypeFromIPFS(String cid, String gateway) throws IOException {
        String url = gateway + "/ipfs/" + cid;

        try (InputStream inputStream = fetchFromIPFS(url)) {
            byte[] header = new byte[8];
            int bytesRead = inputStream.read(header, 0, 8);

            if (bytesRead < 2) {
                return "unknown/unknown";
            }

            return detectFileTypeFromBytes(header);
        }
    }

    /**
     * 从字节数组检测文件类型
     */
    public static String detectFileTypeFromBytes(byte[] bytes) {
        // 转换为十六进制字符串
        StringBuilder hexBuilder = new StringBuilder();
        for (int i = 0; i < Math.min(bytes.length, 8); i++) {
            hexBuilder.append(String.format("%02X", bytes[i] & 0xFF));
        }
        String hexHeader = hexBuilder.toString();

        // 检查魔数
        for (Map.Entry<String, String> entry : MAGIC_NUMBERS.entrySet()) {
            if (hexHeader.startsWith(entry.getKey())) {
                return entry.getValue();
            }
        }

        // 检查文本文件
        if (isTextFile(bytes)) {
            return "text/plain";
        }

        return "application/octet-stream";
    }


    /**
     * 检测是否为文本文件
     */
    private static boolean isTextFile(byte[] bytes) {
        for (int i = 0; i < Math.min(bytes.length, 1024); i++) {
            byte b = bytes[i];
            // 文本文件通常只包含可打印ASCII字符和换行符
            if (b < 32 && b != 9 && b != 10 && b != 13) {
                return false;
            }
            if (b > 126) {
                return false; // 非ASCII字符
            }
        }
        return true;
    }

    /**
     * 从IPFS网关获取文件流
     */
    private static InputStream fetchFromIPFS(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Range", "bytes=0-7"); // 只请求前8个字节
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        int responseCode = connection.getResponseCode();
        if (responseCode != 200 && responseCode != 206) {
            throw new IOException("HTTP error: " + responseCode);
        }

        return connection.getInputStream();
    }
}
