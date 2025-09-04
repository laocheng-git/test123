package com.ruoyi.test;

import io.ipfs.api.IPFS;
import io.ipfs.multihash.Multihash;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class IpfsTest {
    private static final String IPFS_URL = "/ip4/192.168.1.203/tcp/5001"; // IPFS node address
    public static void main(String[] args) throws IOException {

        IPFS ipfs = new IPFS(IPFS_URL);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58("Qma7wePdecR2UAYQHQj3KUtUFdsx7fkfi6oXwDdZ4KfmWk");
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
}
