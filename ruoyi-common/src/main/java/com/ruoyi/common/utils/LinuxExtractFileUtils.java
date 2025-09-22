package com.ruoyi.common.utils;

import java.io.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * linux环境解压操作工具类
 */
public class LinuxExtractFileUtils {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LinuxExtractFileUtils.class);


    /**
     * 根据文件类型进行解压
     * @param file 文件
     * @param inputDir 解压目标目录
     * @param fileType 文件类型（例如：tar, zip）
     * @throws Exception
     */
    public static void extractFile(File file, File inputDir, String fileType) throws Exception {
        log.info("---------------------->>>> 2、处理压缩文件 ---------------------->>>>");

        switch (fileType.toLowerCase()) {
            case "tar":
                extractTarFile(file, inputDir);
                break;
            case "tar.gz":
                extractTarGzFile(file, inputDir);
                break;
            case "gzip":
                extractTarGzFile(file, inputDir);
                break;
            case "zip":
                extractZipFile(file, inputDir);
                break;
            case "gz":
                extractGzFile(file, inputDir);
                break;
            default:
                throw new IllegalArgumentException("不支持的文件类型: " + fileType);
        }
    }

    /**
     * 解压 .tar.gz 文件
     * @param gzFile 要解压的 tar.gz 文件
     * @param inputDir 解压到的目标目录
     * @throws IOException
     */
    public static void extractTarGzFile(File gzFile, File inputDir) throws Exception {
        log.info("解压 tar.gz 文件: {}", gzFile.getName());

        // 解压 .gz 文件
        File tempTarFile = new File(inputDir, gzFile.getName().replace(".gz", ""));
        try (GZIPInputStream gzipInputStream = new GZIPInputStream(new FileInputStream(gzFile));
             FileOutputStream fileOutputStream = new FileOutputStream(tempTarFile)) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzipInputStream.read(buffer)) > 0) {
                fileOutputStream.write(buffer, 0, len);
            }
        }

        // 解压 tar 文件
        extractTarFile(tempTarFile, inputDir);

        // 解压完成后删除临时 tar 文件
        if (tempTarFile.exists()) {
            tempTarFile.delete();
        }
    }

    /**
     * 解压 tar 文件
     * @param tarFile 要解压的 tar 文件
     * @param inputDir 解压到的目标目录
     * @throws IOException
     */
    private static void extractTarFile(File tarFile, File inputDir) throws IOException, InterruptedException {
        log.info("解压 tar 文件: {}", tarFile.getName());

        ProcessBuilder processBuilder = new ProcessBuilder("tar", "-xvf", tarFile.getAbsolutePath(), "-C", inputDir.getAbsolutePath());
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        // 读取 tar 输出日志
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.info("[tar] {}", line);
            }
        }

        // 等待执行完成
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("解压 tar 文件失败，exitCode=" + exitCode);
        }

        log.info("tar 文件已成功解压到目录: {}", inputDir.getAbsolutePath());
        // 解压后删除原始 tar 文件
        if (tarFile.exists()) {
            tarFile.delete();
        }
    }

    /**
     * 解压 zip 文件
     * @param zipFile 要解压的 zip 文件
     * @param inputDir 解压到的目标目录
     * @throws IOException
     */
    private static void extractZipFile(File zipFile, File inputDir) throws IOException {
        log.info("解压 zip 文件: {}", zipFile.getName());

        // 创建目标解压目录
        if (!inputDir.exists()) {
            inputDir.mkdirs();
        }

        // 使用 Java 内置的 ZipInputStream 解压 zip 文件
        try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                File newFile = new File(inputDir, entry.getName());
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zipInputStream.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zipInputStream.closeEntry();
            }
        }

        log.info("zip 文件已成功解压到目录: {}", inputDir.getAbsolutePath());
        // 解压后删除原始 zip 文件
        if (zipFile.exists()) {
            zipFile.delete();
        }
    }

    /**
     * 解压 gz 文件
     * @param gzFile 要解压的 gz 文件
     * @param inputDir 解压到的目标目录
     * @throws IOException
     */
    private static void extractGzFile(File gzFile, File inputDir) throws IOException {
        log.info("解压 gz 文件: {}", gzFile.getName());

        // 创建目标解压目录
        if (!inputDir.exists()) {
            inputDir.mkdirs();
        }

        // 使用 GZIPInputStream 解压 gz 文件
        try (GZIPInputStream gzipInputStream = new GZIPInputStream(new FileInputStream(gzFile));
             FileOutputStream fileOutputStream = new FileOutputStream(new File(inputDir, gzFile.getName().replace(".gz", "")))) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzipInputStream.read(buffer)) > 0) {
                fileOutputStream.write(buffer, 0, len);
            }
        }

        log.info("gz 文件已成功解压到目录: {}", inputDir.getAbsolutePath());
        // 解压后删除原始 gz 文件
        if (gzFile.exists()) {
            gzFile.delete();
        }
    }
}
