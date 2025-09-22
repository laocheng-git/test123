package com.ruoyi.competition.strategy.modelScore.impl;

import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.utils.FileUtils;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.LinuxExtractFileUtils;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.vo.AutoScoreSubmitLlmReq;
import com.ruoyi.competition.domain.vo.AutoScoreSubmitRsp;
import com.ruoyi.competition.enums.AutoScoreTaskStatusEnums;
import com.ruoyi.competition.enums.CompetitionAlgorithmMethodEnum;
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
import com.ruoyi.competition.repository.CompetitionDatasetInfoRepository;
import com.ruoyi.competition.strategy.modelScore.AbstractModelScoreHandler;
import io.ipfs.api.IPFS;
import io.ipfs.multihash.Multihash;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
@Component("textQaSmantic")
public class TextQaSmanticHandler extends AbstractModelScoreHandler {


    private final BizCompetitionModelMapper baseMapper;
    private final CompetitionDatasetInfoRepository competitionDatasetInfoRepository;

    @Value("${ipfs.ip4Url}")
    private String ipfsIp4Url;
    @Value("${autoScore.docker.resourceDir}")
    private String dockerResourceDir;
    @Value("${autoScore.docker.targetDir}")
    private String dockerTargetDir;
    @Value("${autoScore.callBackUrl}")
    private String callBackUrl;
    @Value("${autoScore.submitUrl}")
    private String submitUrl;
    @Value("${ipfs.predCid.text_qa_semantic}")
    private String predVal;
    /**
     * 获取算法
     *
     * @return
     */
    @Override
    public String getAlgorithmMethod() {
        return CompetitionAlgorithmMethodEnum.TEXT_QA_SEMANTIC.getCode();
    }

    @Override
    public void autoScore(Long modelId, Long competitionId, String ipfsCid, String folderName) {
// 处理模型信息
        try {
            this.processFile(ipfsCid, competitionId, folderName);
            log.info("处理模型hashVal {}", folderName);

            /**
             * {
             *   "action": "pipeline",
             *   "workspace": "/data/examples/text_qa_semantic",
             *   "params": {
             *     "additionalProp1": {},
             *     "llm":{
             *         "model":"qwen/Qwen2.5-32B-Instruct",
             *         "base_url":"http://192.168.1.218:9998/v1",
             *         "api_key":"EMPTY",
             *         "timeout":120,
             *         "max_retries":1,
             *         "temperature":0
             *     },
             *     "embeddings":{
             *         "model":"bge-m3",
             *         "base_url":"http://192.168.1.247:11435/v1",
             *         "api_key":"ollama",
             *         "timeout":120,
             *         "provider": "ollama"
             *     }
             *   },
             *   "callback_url": "http://172.16.29.78:9009/callback"
             * }
             */

            AutoScoreSubmitLlmReq autoScoreSubmitReq = new AutoScoreSubmitLlmReq();
            autoScoreSubmitReq.setAction("pipeline");
            autoScoreSubmitReq.setWorkspace(dockerTargetDir+  folderName);
            autoScoreSubmitReq.setCallback_url(callBackUrl);
            Map<String,Object> params = new HashMap<>();
            params.put("additionalProp1", "{}");
            LlmVO llmVO = new LlmVO();
            EmbeddingVO embeddings = new EmbeddingVO();
            params.put("llm", llmVO);
            params.put("embeddings", embeddings);
            autoScoreSubmitReq.setParams( params);

            String taskIdResult = HttpUtil.post(submitUrl, JsonUtils.toJsonString(autoScoreSubmitReq));

            AutoScoreSubmitRsp autoScoreSubmitRsp = JsonUtils.parseObject(taskIdResult, AutoScoreSubmitRsp.class);
            log.info("请求结果-----{}", JsonUtils.toJsonString(autoScoreSubmitRsp));

            String taskId = autoScoreSubmitRsp.getData().getTask_id();
            log.info("请求结果task_id ----->>>>> {}", taskId);

            if (autoScoreSubmitRsp.getOk()) {
                BizCompetitionModel model = new BizCompetitionModel();
                model.setAutoScoreTaskId(taskId);
                model.setId(modelId);
                model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.RUNNING.getCode());
                model.setAutoScoreTaskResult(JsonUtils.toJsonString(autoScoreSubmitRsp));
                baseMapper.updateById(model);
            } else {
                BizCompetitionModel model = new BizCompetitionModel();
                model.setAutoScoreTaskId(taskId);
                model.setId(modelId);
                model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.FAIL.getCode());
                model.setAutoScoreTaskResult(JsonUtils.toJsonString(autoScoreSubmitRsp));
                model.setAutoScoreRemark("自动评分任务失败");
                baseMapper.updateById(model);
            }
        } catch (Exception e) {
            log.error("处理模型信息异常", e);

            BizCompetitionModel model = new BizCompetitionModel();
            model.setAutoScoreTaskId(null);
            model.setId(modelId);
            model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.FAIL.getCode());
            model.setAutoScoreTaskResult(null);
            model.setAutoScoreRemark("自动评分任务失败出现异常："+e.getMessage());
            baseMapper.updateById(model);
        }
    }

    /**
     * 处理 文件
     * @param ipfsCid
     * @param competitionId
     * @param folderName
     * @return
     */
    private void processFile(String ipfsCid, Long competitionId, String folderName) throws Exception{

        log.info("---------------------->>>> 开始处理模型评分文件 ---------------------->>>>");
        String dirPath = dockerResourceDir + folderName +"/";
        // 0 创建文件夹
        File uniqueFolder = createUniqueFolder(folderName);
        log.info("---------------------->>>> 1 创建子文件夹input , output ---------------------->>>>");
        File inputDir = new File(uniqueFolder, "input");
        File outputDir = new File(uniqueFolder, "output");
        inputDir.mkdirs();
        outputDir.mkdirs();
        // 1、ipfs下载文件
        Map<String,Object> ipfsMap = downloadFileFromIPFS(ipfsCid, dirPath);
        File ipfsFile = (File) ipfsMap.get("ipfsFile");
        String fileType = (String)ipfsMap.get("fileType");
        // todo: 将pred文件放到input文件夹
        downPredFile(predVal, dirPath+"/input/");
        // 2、处理压缩文件
        LinuxExtractFileUtils.extractFile(ipfsFile, inputDir, fileType);
//        extractTarFile(ipfsFile, inputDir);
//        renameImageFile(extractedFolder);
        // 3、处理标准集结果
        File standardSetFile = downloadFileFromMinIO(competitionId, inputDir.getAbsolutePath()+"/");

        // Copy the extracted image into input directory
        Files.move(new File(inputDir, "image.tar").toPath(), new File(dirPath, "image.tar").toPath());
        Files.copy(new File(inputDir, "pred.csv").toPath(), new File(dirPath+"/output", "pred.csv").toPath());

        // Copy the standard set file into the resource directory
//        Files.copy(standardSetFile.toPath(), new File(inputDir, standardSetFile.getName()).toPath());

        // Step 6: Generate meta.json file
        generateMetaJson(uniqueFolder, folderName);

    }

    private void generateMetaJson(File uniqueFolder, String hashVal) throws IOException {
        log.info("---------------------->>>> 6 创建meta.json文件 ---------------------->>>>");
        JobConfiguration jobConfig = new JobConfiguration();

        // 设置基本属性
        jobConfig.job_id = "job-qa-semantic-001";
        jobConfig.task_type = "text";
        jobConfig.scorer = "text_qa_semantic";
        jobConfig.input_uri = "file://./input";
        jobConfig.output_uri = "file://./output";
        jobConfig.time_limit = 1200;

        // 创建并设置Resources对象
        Resources resources = new Resources();
        resources.cpu = 1;
        resources.memory = "2Gi";
        resources.gpus = 0;
        jobConfig.resources = resources;

        // 创建并设置Container对象
        Container container = new Container();
        container.image = "image.tar";
        container.cmd = new String[]{"python", "run.py"};

        // 设置环境变量
        Map<String, String> env = new HashMap<>();
        env.put("PYTHONUNBUFFERED", "1");
        container.env = env;

        container.shm_size = "1Gi";
        container.gpus = 0;
        container.network_policy = "none";
        jobConfig.container = container;

        // Write to file using Jackson
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(uniqueFolder, "meta.json"), jobConfig);

        System.out.println("meta.json file has been created.");
    }


    private void downPredFile(String ipfsCid, String dirPath) throws IOException {
        log.info("---------------------->>>> 1、ipfs下载pred文件至input文件夹 ---------------------->>>>");
        IPFS ipfs = new IPFS(ipfsIp4Url);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58(ipfsCid);
        byte[] fileData = ipfs.cat(fileHash);

        // 创建目标文件路径
        String fileName = "pred.csv";
        String filePath = dirPath+fileName;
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

    private File createUniqueFolder(String hashVal) {
        log.info("---------------------->>>> 0 开始创建文件 ---------------------->>>>");
        File uniqueFolder = new File(dockerResourceDir + hashVal);

        if (!uniqueFolder.exists()) {
            uniqueFolder.mkdirs();
        }

        return uniqueFolder;
    }

    private File downloadFileFromMinIO(Long competitionId, String dirPath) {
        log.info("---------------------->>>> 3、处理标准集结果 ---------------------->>>>");
        BizCompetitionDatasetInfo useDatasetInfo = competitionDatasetInfoRepository.getUseDatasetInfo(competitionId);
        String fileName = useDatasetInfo.getFileName();
        String fileUrl = useDatasetInfo.getOssUrl();
        File file = null;
        try {
            // 创建 URL 对象
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // 设置请求方法为 GET
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);  // 设置连接超时
            connection.setReadTimeout(5000);  // 设置读取超时

            // 连接到 URL
            connection.connect();
            file = new File(dirPath + fileName);
            // 获取文件内容的输入流
            InputStream inputStream = connection.getInputStream();
            FileOutputStream outputStream = new FileOutputStream(file);

            // 读取字节并写入本地文件
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // 关闭流
            inputStream.close();
            outputStream.close();

            log.info("File downloaded to: " + dirPath + fileName);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }

    private void renameImageFile(File extractedFolder) {
        log.info("---------------------->>>> 2-2、重命名文件 ---------------------->>>>");
        File imageFile = new File(extractedFolder, "image.tar");
        if (imageFile.exists()) {
            File renamedFile = new File(extractedFolder, "image.tar");
            imageFile.renameTo(renamedFile);
        }
    }

    private void extractTarFile(File tarFile, File inputDir) throws Exception {
        log.info("---------------------->>>> 2、处理压缩文件 ---------------------->>>>");
       /* File destDir = new File(dirPath+"extracted");
        if (!destDir.exists()) destDir.mkdirs();*/

        ProcessBuilder processBuilder = new ProcessBuilder("tar", "-xvf", tarFile.getAbsolutePath(), "-C", inputDir.getAbsolutePath());
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        // 读取 tar 输出日志（可选）
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.info("[tar] {}", line);
            }
        }

        // 等待执行完成
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("解压失败，exitCode=" + exitCode);
        }

        log.info("文件已成功解压到目录: {}", inputDir.getAbsolutePath());
        if (tarFile.exists()) {
            tarFile.delete();
        }
//        return destDir;
    }

    private Map<String,Object> downloadFileFromIPFS(String ipfsCid, String dirPath) throws Exception {
        log.info("---------------------->>>> 1、ipfs下载文件 ---------------------->>>>");
        IPFS ipfs = new IPFS(ipfsIp4Url);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58(ipfsCid);
        byte[] fileData = ipfs.cat(fileHash);

        String fileType = FileUtils.getFileType(fileData);
        log.info("检测到文件类型: {}", fileType);
        if (fileType==null) {
            throw new IOException("不支持的解压格式: " + fileType);
        }

        Map<String,Object> resultMap = new HashMap<>();
        // 创建目标文件路径
        String fileName = "template."+fileType;
        String filePath = dirPath+fileName;
        File ipfsFile = new File(filePath);

        // 确保目录存在
        if (!ipfsFile.getParentFile().exists()) {
            ipfsFile.getParentFile().mkdirs();
        }

        // 将数据写入文件
        try (FileOutputStream fos = new FileOutputStream(ipfsFile)) {
            fos.write(fileData);
        }
        resultMap.put("fileType", fileType);
        resultMap.put("ipfsFile", ipfsFile);
        return resultMap;
    }

    /**
     * 使用 SHA-256 对字符串进行哈希处理
     * @param input 输入字符串
     * @return SHA-256 哈希值的十六进制表示
     */
    private String toSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 算法不可用", e);
        }
    }

    @Data
    public static class JobConfiguration {
        public String job_id;
        public String task_type;
        public String scorer;
        public String input_uri;
        public String output_uri;
        public int time_limit;
        public Resources resources;
        public Container container;
    }

    // Resources inner class
    @Data
    public static class Resources {
        public int cpu;
        public String memory;
        public int gpus;
    }

    // Container inner class
    @Data
    public static class Container {
        public String image;
        public String[] cmd;
        public Map<String, String> env;
        public String shm_size;
        public int gpus;
        public String network_policy;
    }

    @Data
    public static class LlmVO {
        private String model="qwen/Qwen2.5-32B-Instruct";
        private String base_url="http://192.168.1.218:9998/v1";
        private String api_key="EMPTY";
        private Integer timeout=120;
        private Integer max_retries=1;
        private Integer temperature=0;
    }

    @Data
    public static class EmbeddingVO {
        private String model = "bge-m3";
        private String base_url = "http://192.168.1.247:11435/v1";
        private String api_key = "ollama";
        private Integer timeout = 120;
        private String provider = "ollama";
    }
}
