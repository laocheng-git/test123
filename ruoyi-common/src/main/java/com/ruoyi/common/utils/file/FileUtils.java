package com.ruoyi.common.utils.file;

import cn.hutool.core.io.FileUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * 文件处理工具类
 *
 * @author Lion Li
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileUtils extends FileUtil {

    /**
     * 下载文件名重新编码
     *
     * @param response     响应对象
     * @param realFileName 真实文件名
     */
    public static void setAttachmentResponseHeader(HttpServletResponse response, String realFileName) throws UnsupportedEncodingException {
        String percentEncodedFileName = percentEncode(realFileName);

        StringBuilder contentDispositionValue = new StringBuilder();
        contentDispositionValue.append("attachment; filename=")
            .append(percentEncodedFileName)
            .append(";")
            .append("filename*=")
            .append("utf-8''")
            .append(percentEncodedFileName);

        response.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
        response.setHeader("Content-disposition", contentDispositionValue.toString());
        response.setHeader("download-filename", percentEncodedFileName);
    }

    /**
     * 百分号编码工具方法
     *
     * @param s 需要百分号编码的字符串
     * @return 百分号编码后的字符串
     */
    public static String percentEncode(String s) throws UnsupportedEncodingException {
        String encode = URLEncoder.encode(s, StandardCharsets.UTF_8.toString());
        return encode.replaceAll("\\+", "%20");
    }

    public static boolean createDir(String path) {
        File directory = new File(path);

        // 检查目录是否已存在
        if (directory.exists()) {
            return directory.isDirectory();
        }

        // 递归创建所有父级目录
        return directory.mkdirs();
    }

    /**
     * 递归复制文件夹
     * @param sourcePath 源文件夹路径
     * @param targetPath 目标文件夹路径
     * @return 是否复制成功
     */
    public static boolean copyFolderRecursively(String sourcePath, String targetPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path target = Paths.get(targetPath);

            if (!Files.exists(source)) {
                System.err.println("源文件夹不存在: " + sourcePath);
                return false;
            }

            // 递归复制
            Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs)
                    throws IOException {
                    Path targetDir = target.resolve(source.relativize(dir));
                    Files.createDirectories(targetDir);
                    System.out.println("创建目录: " + targetDir);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                    Path targetFile = target.resolve(source.relativize(file));
                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("复制文件: " + file + " -> " + targetFile);
                    return FileVisitResult.CONTINUE;
                }
            });

            return true;

        } catch (IOException e) {
            System.err.println("复制过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 递归删除文件夹
     */
    /**
     * 删除以指定前缀开头的文件夹
     * @param rootPath 要遍历的目录
     * @param prefix 文件夹名前缀
     */
    public static void deleteFoldersByPrefix(String rootPath, String prefix) {
        try {
            Path root = Paths.get(rootPath);

            if (!Files.exists(root)) {
                System.out.println("目录不存在: " + rootPath);
                return;
            }

            if (!Files.isDirectory(root)) {
                System.out.println("指定路径不是文件夹: " + rootPath);
                return;
            }

            System.out.println("开始遍历文件夹: " + rootPath);

            // 遍历目录树
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    // 在访问目录前检查是否匹配
                    String folderName = dir.getFileName().toString();

                    // 检查是否以 "user_1111" 开头
                    if (folderName.startsWith(prefix)) {
                        try {
                            System.out.println("找到匹配的文件夹: " + dir);
                            deleteFolderRecursively(dir);
                            System.out.println("成功删除: " + dir);
                            // 跳过已删除文件夹的后续遍历
                            return FileVisitResult.SKIP_SUBTREE;
                        } catch (IOException e) {
                            System.err.println("删除文件夹失败: " + dir + ", 错误: " + e.getMessage());
                        }
                    }

                    return FileVisitResult.CONTINUE;
                }
            });

        } catch (IOException e) {
            System.err.println("遍历过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 递归删除文件夹及其所有内容
     */
    private static void deleteFolderRecursively(Path path) throws IOException {
        Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc)
                throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * 递归删除文件夹
     */
    /**
     * 删除以指定前缀开头的文件夹
     * @param path 要遍历的目录
     */
    public static void deleteFolders(String path) {
        try {
            Path root = Paths.get(path);

            if (!Files.exists(root)) {
                System.out.println("目录不存在: " + path);
                return;
            }

            // 遍历目录树
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                    deleteFolderRecursively(dir);
                    return FileVisitResult.CONTINUE;
                }
            });

        } catch (IOException e) {
            System.err.println("遍历过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
