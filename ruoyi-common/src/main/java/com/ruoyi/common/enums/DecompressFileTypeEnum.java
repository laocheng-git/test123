package com.ruoyi.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 压缩文件类型
 */
@Getter
@AllArgsConstructor
public enum DecompressFileTypeEnum {

    /**
     *  static {
     *         // 文件类型魔数映射
     *         MAGIC_NUMBERS.put("FFD8FF", "image/jpeg");
     *         MAGIC_NUMBERS.put("89504E47", "image/png");
     *         MAGIC_NUMBERS.put("47494638", "image/gif");
     *         MAGIC_NUMBERS.put("25504446", "application/pdf");
     *         MAGIC_NUMBERS.put("504B0304", "application/zip");
     *         MAGIC_NUMBERS.put("52617221", "application/x-rar-compressed");
     *         MAGIC_NUMBERS.put("377ABCAF271C", "application/x-7z-compressed");
     *         MAGIC_NUMBERS.put("1F8B08", "application/gzip");
     *         MAGIC_NUMBERS.put("425A68", "application/x-bzip2");
     *         MAGIC_NUMBERS.put("FD377A585A00", "application/x-xz");
     *
     *         // MIME类型到文件扩展名的映射
     *         EXTENSION_MAP.put("image/jpeg", "jpg");
     *         EXTENSION_MAP.put("image/png", "png");
     *         EXTENSION_MAP.put("image/gif", "gif");
     *         EXTENSION_MAP.put("application/pdf", "pdf");
     *         EXTENSION_MAP.put("application/zip", "zip");
     *         EXTENSION_MAP.put("application/x-rar-compressed", "rar");
     *         EXTENSION_MAP.put("application/x-7z-compressed", "7z");
     *         EXTENSION_MAP.put("application/gzip", "gz");
     *         EXTENSION_MAP.put("application/x-bzip2", "bz2");
     *         EXTENSION_MAP.put("application/x-xz", "xz");
     *         EXTENSION_MAP.put("text/plain", "txt");
     *         EXTENSION_MAP.put("text/html", "html");
     *         EXTENSION_MAP.put("application/json", "json");
     *     }
     */


    ZIP("504B0304", "zip","application/zip"),
    RAR("52617221", "rar", "application/x-rar-compressed"),
    FILE_7Z("377ABCAF271C", "7z", "application/x-7z-compressed"),
    GZIP("1F8B08", "gzip", "application/gzip"),
    BZIP2("425A68", "bzip2", "application/x-bzip2"),
    XZ("FD377A585A00", "xz", "application/x-xz"),
    TAR("7573746172", "tar", "application/x-tar"); // ustar

    /**
     * 压缩文件魔术值
     */
    private String magicCode;

    /**
     * 文件类型
     */
    private String fileType;

    private String mine;
}
