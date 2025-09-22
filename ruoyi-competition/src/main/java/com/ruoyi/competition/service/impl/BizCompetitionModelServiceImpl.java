package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.PersonalHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.TeamHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
import com.ruoyi.competition.repository.CompetitionDatasetInfoRepository;
import com.ruoyi.competition.service.*;
import com.ruoyi.competition.strategy.modelScore.ModelScoreHandler;
import com.ruoyi.competition.strategy.modelScore.ModelScoreHandlerHolder;
import com.ruoyi.system.repository.SysUserRepository;
import io.ipfs.api.IPFS;
import io.ipfs.multihash.Multihash;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 模型Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizCompetitionModelServiceImpl implements IBizCompetitionModelService {

    private final BizCompetitionModelMapper baseMapper;
    private final IProxyCompetitionApi proxyCompetitionApi;
    private final SysUserRepository userRepository;
    private final IBizCompetitionTeamService bizCompetitionTeamService;
    private final IBizCompetitionApplyService bizCompetitionApplyService;
    private final IBizCompetitionTeamUserService bizCompetitionTeamUserService;
    private final CompetitionDatasetInfoRepository competitionDatasetInfoRepository;

    /*private static final String IPFS_URL = "/ip4/192.168.1.203/tcp/5001"; // IPFS node address
    private static final String RESOURCE_DIR = "/app/model_workspace/";
    private static final String SUBMIT_DIR = "/data/examples/";*/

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

    /**
     * 查询模型
     */
    @Override
    public BizCompetitionModelVo queryById(Long id){
        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        if (bizCompetitionModelVo == null) {
            throw new ValidateParamException("模型不存在");
        }
        Long bizType = bizCompetitionModelVo.getBizType();
        String memberJson = bizCompetitionModelVo.getMemberJson();
        if (StringUtils.isNotBlank(memberJson)) {
            if (CompetitionBizTypeEnum.PERSONAL.getCode().equals(bizType)) {
                BizSysUserVo sysUser = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                bizCompetitionModelVo.setSubmitPersonData(sysUser);
            } else {
                TeamInfoVO teamInfoVO = JsonUtils.parseObject(memberJson, TeamInfoVO.class);
                bizCompetitionModelVo.setSubmitTeamData(teamInfoVO.getBizCompetitionTeamVo());
                bizCompetitionModelVo.setTeamMemberList(teamInfoVO.getTeamMemberList());
            }
        }
        bizCompetitionModelVo.setCompetitionJson(null);
        bizCompetitionModelVo.setMemberJson( null);
        return bizCompetitionModelVo;
    }

    /**
     * 查询模型列表
     */
    @Override
    public TableDataInfo<BizCompetitionModelVo> queryPageList(BizCompetitionModelBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionModelVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        if (result != null && result.getTotal()>0) {
            for (BizCompetitionModelVo record : result.getRecords()) {
                String competitionJson = record.getCompetitionJson();
                if (StringUtils.isNotBlank(competitionJson)) {
                    BizCompetitionInfoVo competitionInfoVo = JsonUtils.parseObject(competitionJson, BizCompetitionInfoVo.class);
                    record.setModelTypeName(competitionInfoVo.getModelTypeName());
                    record.setTypeName(competitionInfoVo.getTypeName());
                    record.setCompetitionJson(null);
                    record.setMemberJson(null);
                }
            }
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型列表
     */
    @Override
    public List<BizCompetitionModelVo> queryList(BizCompetitionModelBo bo) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionModel> buildQueryWrapper(BizCompetitionModelBo bo) {
        LambdaQueryWrapper<BizCompetitionModel> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCompetitionId() != null, BizCompetitionModel::getCompetitionId, bo.getCompetitionId());
        lqw.eq(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionModel::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getCompetitionTypeId()!=null, BizCompetitionModel::getCompetitionTypeId, bo.getCompetitionTypeId());
        lqw.eq(bo.getBizId() != null, BizCompetitionModel::getBizId, bo.getBizId());
        lqw.eq(bo.getBizType() != null, BizCompetitionModel::getBizType, bo.getBizType());
        lqw.like(StringUtils.isNotBlank(bo.getBizName()), BizCompetitionModel::getBizName, bo.getBizName());
        lqw.eq(bo.getSubmitTime() != null, BizCompetitionModel::getSubmitTime, bo.getSubmitTime());
        lqw.eq(bo.getScore() != null, BizCompetitionModel::getScore, bo.getScore());
        lqw.eq(bo.getCompetitionApplyUserId() != null, BizCompetitionModel::getCompetitionApplyUserId, bo.getCompetitionApplyUserId());
        return lqw;
    }

    /**
     * 新增模型
     */
    @Override
    public Boolean insertByBo(BizCompetitionModelBo bo) {
        BizCompetitionModel add = BeanUtil.toBean(bo, BizCompetitionModel.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改模型
     */
    @Override
    public Boolean updateByBo(BizCompetitionModelBo bo) {
        BizCompetitionModel update = BeanUtil.toBean(bo, BizCompetitionModel.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionModel entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public Boolean submitTeamModel(ApiUserReqBo.SubmitTeamModelBo bo) {

        // todo: 提交到第三方

        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new ValidateParamException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new ValidateParamException("非赛事提交时间段");
        }

        if (bizCompetitionInfoVo.getSubmitStartTime().getTime()>=System.currentTimeMillis() || bizCompetitionInfoVo.getSubmitEndTime().getTime()<=System.currentTimeMillis()) {
            throw new ValidateParamException("非赛事提交时间段");
        }

        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }

        BizCompetitionApply lastApply = bizCompetitionApplyService.selectLastByCompetitionIdAndBizId(bizCompetitionInfoVo.getId(),CompetitionModelTypeEnum.TEAM.getCode(), bo.getTeamId());

        if (lastApply == null) {
            throw new ValidateParamException("未报名");
        }
        if (!CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(lastApply.getApprovalStatus())) {
            throw new ValidateParamException("报名未通过审核");
        }

        if (!bizCompetitionTeamVo.getLeaderUserId().equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("只有队长可以提交");
        }

        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();
        String modelFileHash = bo.getFileHash();

        // todo:根据文件下载地址

        /*Long runFileUrlId = bo.getRunFileUrlId();
        SysOssVo runFileOss = sysOssService.getById(runFileUrlId);
        if (runFileOss == null) {
            throw new RuntimeException("模型运行文件信息不存在");
        }

        Long sourceFileUrlId = bo.getSourceFileUrlId();
        SysOssVo sourceFileOss = sysOssService.getById(sourceFileUrlId);
        if (sourceFileOss == null) {
            throw new RuntimeException("模型源代码文件信息不存在");
        }*/
        String algorithmMethod = bizCompetitionInfoVo.getAlgorithmMethod();
        if (StringUtils.isBlank(algorithmMethod)) {
            throw new ValidateParamException("算法方法不存在");
        }

        CompetitionAlgorithmMethodEnum objByCode = CompetitionAlgorithmMethodEnum.getObjByCode(algorithmMethod);
        if (objByCode == null) {
            throw new ValidateParamException("算法方法不存在");
        }

        TeamInfoVO teamInfoVO = new TeamInfoVO();
        teamInfoVO.setBizCompetitionTeamVo(bizCompetitionTeamVo);
        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserService.selectVoListByTeamId(bo.getTeamId());
        if (bizCompetitionTeamUserVoList.isEmpty()) {
            throw new ValidateParamException("队伍成员不存在");
        }

        // todo: 校验IPFS文件是否存在
        try {
            IPFS ipfs = new IPFS(ipfsIp4Url);
            // 将字符串 CID 转换为 Multihash 对象
            Multihash fileHash = Multihash.fromBase58(bo.getFileHash());
            if (fileHash == null) {
                throw new ValidateParamException("IPFS文件不存在");
            }
            byte[] fileData = ipfs.cat(fileHash);
            if (fileData == null) {
                throw new ValidateParamException("IPFS文件不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ValidateParamException("IPFS文件不存在");
        }



        String folderName = bo.getCompetitionId() + "_" + bo.getTeamId() + "_" + System.currentTimeMillis();
        String hashVal = toSHA256(folderName);


        List<Long> userIdList = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
        List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
        List<BizSysUserVo> sysUserVos = BeanUtil.copyToList(sysUsers, BizSysUserVo.class);
        teamInfoVO.setTeamMemberList(sysUserVos);
        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());

        model.setBizId(bo.getTeamId());

        model.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
        model.setModelFileUrl(modelFileUrl);
        model.setModelFileUserName(userName);
        model.setModelFilePassword(password);
        model.setModelFileHash(modelFileHash);
        model.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        model.setBizName(bizCompetitionTeamVo.getTeamName());

        model.setBizType(CompetitionBizTypeEnum.TEAM.getCode());
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());
        model.setCompetitionApplyUserId(bizCompetitionInfoVo.getApplyUserId());
        model.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        model.setMemberJson(JsonUtils.toJsonString(teamInfoVO));
        model.setAutoScoreDirPath(hashVal);
        model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.WAIT_PROCESS.getCode());
        int result = baseMapper.insert(model);
        if (result>0) {
            Long modelId = model.getId();

            ForkJoinPool.commonPool().execute(()-> {
                try {
                    ModelScoreHandler fetch = ModelScoreHandlerHolder.fetch(objByCode.getCode());
                    fetch.autoScore(modelId, bo.getCompetitionId(), bo.getFileHash(), hashVal);
                } catch (Exception e) {
                    log.error("异步处理模型失败，modelId: {}", modelId, e);
                }
            });
        }

        return result>0;
    }

    private void autoScoreTask(Long modelId, Long competitionId, String ipfsCid, String folderName) throws Exception {
        // 处理模型信息
        this.processFile(ipfsCid, competitionId, folderName);
        log.info("处理模型hashVal {}", folderName);

        AutoScoreSubmitReq autoScoreSubmitReq = new AutoScoreSubmitReq();
        autoScoreSubmitReq.setAction("pipeline");
        autoScoreSubmitReq.setWorkspace(dockerTargetDir+  folderName);
        autoScoreSubmitReq.setCallback_url(callBackUrl);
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
        File ipfsFile = downloadFileFromIPFS(ipfsCid, dirPath);
        // 2、处理压缩文件
        extractTarFile(ipfsFile, inputDir);
//        renameImageFile(extractedFolder);
        // 3、处理标准集结果
        File standardSetFile = downloadFileFromMinIO(competitionId, inputDir.getAbsolutePath()+"/");

        // Copy the extracted image into input directory
        Files.move(new File(inputDir, "image.tar").toPath(), new File(dirPath, "image.tar").toPath());

        // Copy the standard set file into the resource directory
//        Files.copy(standardSetFile.toPath(), new File(inputDir, standardSetFile.getName()).toPath());

        // Step 6: Generate meta.json file
        generateMetaJson(uniqueFolder, folderName);

    }

    private void generateMetaJson(File uniqueFolder, String hashVal) throws IOException {
        log.info("---------------------->>>> 6 创建meta.json文件 ---------------------->>>>");
        AutoScoreMetaJson.Resources resources = new AutoScoreMetaJson.Resources();
        resources.setCpu(1);
        resources.setMemory("1Gi");
        resources.setGpus(0);
        // Create container object
        AutoScoreMetaJson.Container container = new AutoScoreMetaJson.Container();
        container.setImage("image.tar");
        container.setCmd(Arrays.asList(
            "python",
            "-c",
            "import csv,os;os.makedirs('output',exist_ok=True);open('output/pred.csv','w').write(open('input/gt.csv').read())"
        ));

        // Create the JobMeta object
        AutoScoreMetaJson jobMeta = new AutoScoreMetaJson();
        jobMeta.setJob_id(hashVal);
        jobMeta.setTask_type("text");
        jobMeta.setScorer("classification_f1");
        jobMeta.setInput_uri("file://./input");
        jobMeta.setOutput_uri("file://./output");
        jobMeta.setTime_limit(60);
        jobMeta.setResources(resources);
        jobMeta.setContainer(container);

        // Write to file using Jackson
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(uniqueFolder, "meta.json"), jobMeta);

        System.out.println("meta.json file has been created.");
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

    private File downloadFileFromIPFS(String ipfsCid, String dirPath) throws Exception {
        log.info("---------------------->>>> 1、ipfs下载文件 ---------------------->>>>");
        IPFS ipfs = new IPFS(ipfsIp4Url);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58(ipfsCid);
        byte[] fileData = ipfs.cat(fileHash);

        // 创建目标文件路径
        String fileName = "aaa.tar.gz";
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
        return ipfsFile;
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

    @Override
    public Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo)  {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new ValidateParamException("赛事未通过审核");
        }

        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new ValidateParamException("非赛事提交时间段");
        }

        if (bizCompetitionInfoVo.getSubmitStartTime().getTime()>=System.currentTimeMillis()
                        || bizCompetitionInfoVo.getSubmitEndTime().getTime()<=System.currentTimeMillis()) {
            throw new ValidateParamException("非赛事提交时间段");
        }

        BizCompetitionApply lastApply = bizCompetitionApplyService.selectLastByCompetitionIdAndBizId(bo.getCompetitionId(), CompetitionModelTypeEnum.PERSONAL.getCode(),LoginHelper.getUserId());

        if (lastApply==null) {
            throw new ValidateParamException("未报名");
        }
        if (!CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(lastApply.getApprovalStatus())) {
            throw new ValidateParamException("报名未通过审核");
        }

        Long userId = LoginHelper.getUserId();
        SysUser sysUser = userRepository.selectById(userId);
        if (sysUser == null) {
            throw new ValidateParamException("用户不存在");
        }

        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();
        String modelFileHash = bo.getFileHash();
        // todo:根据文件下载地址
        String folderName = bo.getCompetitionId() + "_" + userId + "_" + System.currentTimeMillis();
        String hashVal = toSHA256(folderName);

        // todo: 校验IPFS文件是否存在
        try {
            IPFS ipfs = new IPFS(ipfsIp4Url);
            // 将字符串 CID 转换为 Multihash 对象
            Multihash fileHash = Multihash.fromBase58(bo.getFileHash());
            if (fileHash == null) {
                throw new ValidateParamException("IPFS文件不存在");
            }
            byte[] fileData = ipfs.cat(fileHash);
            if (fileData == null) {
                throw new ValidateParamException("IPFS文件不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ValidateParamException("IPFS文件不存在");
        }

      /*  Long runFileUrlId = bo.getRunFileUrlId();
        SysOssVo runFileOss = sysOssService.getById(runFileUrlId);
        if (runFileOss == null) {
            throw new RuntimeException("模型运行文件信息不存在");
        }

        Long sourceFileUrlId = bo.getSourceFileUrlId();
        SysOssVo sourceFileOss = sysOssService.getById(sourceFileUrlId);
        if (sourceFileOss == null) {
            throw new RuntimeException("模型源代码文件信息不存在");
        }*/

        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);

        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setBizId(LoginHelper.getUserId());

        model.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
      /*  model.setRunFileId(runFileUrlId);
        model.setRunFileName(runFileOss.getOriginalName());
        model.setRunFileUrl(runFileOss.getUrl());
        model.setSourceFileId(sourceFileUrlId);
        model.setSourceFileName(sourceFileOss.getOriginalName());
        model.setSourceFileUrl(sourceFileOss.getUrl());*/
        model.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        model.setBizName(LoginHelper.getUsername());

        model.setModelFileUrl(modelFileUrl);
        model.setModelFileUserName(userName);
        model.setModelFilePassword(password);
        model.setModelFileHash(modelFileHash);

        model.setBizType(CompetitionBizTypeEnum.PERSONAL.getCode());
        model.setSubmitTime(new Date());
        model.setCreateBy(LoginHelper.getUsername());
        model.setCreateTime(new Date());
        model.setDelFlag(DelFlagEnum.NORMAL.getCode());
        model.setCompetitionApplyUserId(bizCompetitionInfoVo.getApplyUserId());
        model.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        model.setMemberJson(JsonUtils.toJsonString(sysUserVo));
        model.setAutoScoreDirPath(hashVal);
        model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.WAIT_PROCESS.getCode());
        int insert = baseMapper.insert(model);

        if (insert>0) {
            Long modelId = model.getId();
            ForkJoinPool.commonPool().execute(()-> {
                try {
                    this.autoScoreTask(modelId, bo.getCompetitionId(), bo.getFileHash(), hashVal);
                } catch (Exception e) {
                    log.error("异步处理模型失败，modelId: {}", modelId, e);
                }
            });
        }
        return insert>0;
    }

    @Override
    public List<BizCompetitionModelVo> queryScoreList(ApiUserReqBo.ScoreBo bo) {
        return null;
    }

    @Override
    public BizCompetitionTeamModelVo teamDetail(Long id) {

        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        Long teamId = bizCompetitionModelVo.getBizId();
        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamService.queryById(teamId);
        if (bizCompetitionTeamVo == null) {
            throw new ValidateParamException("队伍不存在");
        }
        String memberJson = bizCompetitionModelVo.getMemberJson();
        TeamInfoVO memberVos = JsonUtils.parseObject(memberJson, TeamInfoVO.class);
        BizCompetitionTeamModelVo detail = new BizCompetitionTeamModelVo();
        detail.setTeamId(teamId);
        detail.setTeamName(bizCompetitionTeamVo.getTeamName());
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
        detail.setTeamVo(memberVos.getBizCompetitionTeamVo());
        detail.setTeamUserVos(memberVos.getTeamMemberList());
        return detail;
    }

    @Override
    public BizCompetitionPersonalModelVo personalDetail(Long id) {
        BizCompetitionModelVo bizCompetitionModelVo = baseMapper.selectVoById(id);
        String memberJson = bizCompetitionModelVo.getMemberJson();
        BizSysUserVo bizSysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
        BizCompetitionPersonalModelVo detail = new BizCompetitionPersonalModelVo();
        BeanUtils.copyProperties(bizCompetitionModelVo, detail);
        detail.setSysUserVo(bizSysUserVo);
        return detail;
    }

    @Override
    public List<CompetitionTeamHighScoreModelVo> getTeamHighScoreList(TeamHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        String teamName = bo.getTeamName();
        //todo:校验过了公布结束时间
        List<BizCompetitionModelVo> bizCompetitionModelList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
                                                                        .eq(BizCompetitionModel::getCompetitionId, bo.getCompetitionId())
                                                                        .like(StringUtils.isNotBlank(teamName),BizCompetitionModel::getBizName, teamName)
                                                                        .eq(BizCompetitionModel::getBizType, bizCompetitionInfoVo.getModelTypeId()));

        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            // 空集合
            return Collections.emptyList();
        }

       /* for (BizCompetitionModelVo modelVo : bizCompetitionModelList) {
            Double score = modelVo.getScore();
            if (score == null) {
                throw new ValidateParamException("存在模型还没有自动分数,请稍后操作");
            }
        }*/
        // 获取每个人的最高分， 并给最后结果从高到底排序
        Map<Long, BizCompetitionModelVo> teamHighestScoreMap = bizCompetitionModelList.stream()
            .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
            .collect(Collectors.toMap(
                BizCompetitionModelVo::getBizId, // 按teamId分组
                Function.identity(), // 保存实体
                (model1, model2) ->
                {
                    if (model1.getScore().compareTo(model2.getScore())==0) {
                        return model1.getSubmitTime().after(model2.getSubmitTime())? model1 : model2;
                    }
                    return model1.getScore().compareTo(model2.getScore())>0 ? model1 : model2; // 保留分数高的
                }
            ));
        // 转换为CompetitionHighScoreModelVo并按分数降序排序
        return teamHighestScoreMap.values().stream()
            .map(model -> {
                CompetitionTeamHighScoreModelVo vo = new CompetitionTeamHighScoreModelVo();
                BeanUtils.copyProperties(model, vo);
                vo.setTeamId(model.getBizId());
                vo.setTeamName(model.getBizName());
                // 可以在这里添加团队信息等其他字段
                vo.setModelId(model.getId());
                return vo;
            })
            .sorted((team1, team2) -> Double.compare(team2.getScore(), team1.getScore()))
            .collect(Collectors.toList());
    }

    @Override
    public List<CompetitionPersonalHighScoreModelVo> getPersonalHighScoreList(PersonalHighScoreModelReqBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getCompetitionId());
        if(bizCompetitionInfoVo == null){
            throw new ValidateParamException("赛事信息不存在");
        }
        String userName = bo.getUserName();
        String workPlace = bo.getWorkPlace();
        String deptName = bo.getDeptName();
        Long status = bizCompetitionInfoVo.getStatus();
        //todo:校验过了公布结束时间

        List<BizCompetitionModelVo> bizCompetitionModelList = baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
            .eq(BizCompetitionModel::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionModel::getBizType, bizCompetitionInfoVo.getModelTypeId()));


        if (CollectionUtil.isEmpty(bizCompetitionModelList)) {
            // 空集合
            return Collections.emptyList();
        }
        List<BizCompetitionModelVo> competitionModelList = new ArrayList<>();
        if (StringUtils.isBlank(userName)) {
            competitionModelList = bizCompetitionModelList;
        } else {
            for (BizCompetitionModelVo bizCompetitionModelVo : bizCompetitionModelList) {
                String memberJson = bizCompetitionModelVo.getMemberJson();
                BizSysUserVo sysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                if (sysUserVo !=null && sysUserVo.getUserName().contains(userName)) {
                    competitionModelList.add(bizCompetitionModelVo);
                }
            }
        }

        // 获取每个人的最高分， 并给最后结果从高到底排序
        Map<Long, BizCompetitionModelVo> personHighestScoreMap = competitionModelList.stream()
            .filter(model -> model.getBizId() != null && model.getScore() != null) // 过滤掉空值
            .collect(Collectors.toMap(
                BizCompetitionModelVo::getBizId, // 按personId分组
                Function.identity(), // 保存实体
                (model1, model2) -> model1.getScore() >= model2.getScore() ? model1 : model2 // 保留分数高的
            ));
        // 转换为CompetitionHighScoreModelVo并按分数降序排序
        return personHighestScoreMap.values().stream()
            .map(model -> {
                CompetitionPersonalHighScoreModelVo vo = new CompetitionPersonalHighScoreModelVo();
                BeanUtils.copyProperties(model, vo);
                String memberJson = model.getMemberJson();
                if (StringUtils.isNotBlank(memberJson)) {
                    BizSysUserVo sysUserVo = JsonUtils.parseObject(memberJson, BizSysUserVo.class);
                    vo.setUserVo(sysUserVo);
                }
                vo.setModelId(model.getId());
                vo.setUserId(model.getBizId());
                return vo;
            })
            .sorted(Comparator.comparing(CompetitionPersonalHighScoreModelVo::getScore).reversed()) // 按分数降序排序
            .collect(Collectors.toList());

    }

    @Override
    public BizCompetitionModelVo selectByTaskId(String task_id) {
        return baseMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionModel>().eq(BizCompetitionModel::getAutoScoreTaskId, task_id).last("limit 1"));
    }

    @Override
    public void updateById(BizCompetitionModel model) {
        baseMapper.updateById( model);
    }
}
