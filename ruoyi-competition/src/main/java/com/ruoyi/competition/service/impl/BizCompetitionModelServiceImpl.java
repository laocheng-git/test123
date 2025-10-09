package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.EncryptionUtils;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.LinuxExtractFileUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.competition.domain.BizCompetitionApply;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.PersonalHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.TeamHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.BizCompetitionModelMapper;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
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

    @Value("${ipfs.ip4Url}")
    private String ipfsIp4Url;

    @Value("${antiCheat.callBackUrl}")
    private String antiCheatCallBackUrl;
    @Value("${antiCheat.compareJobUrl}")
    private String antiCheatCompareJobUrl;

    @Value("${antiCheat.docker.corpusePath}")
    private String corpusePath;
    @Value("${antiCheat.docker.incomingPath}")
    private String incomingPath;
    @Value("${antiCheat.docker.tmpPath}")
    private String anticodeCheatTmpPath;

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
    public Boolean submitTeamModel(ApiUserReqBo.SubmitTeamModelBo bo) throws Exception {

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

        Long teamId = bo.getTeamId();
        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();
        String modelFileHash = bo.getFileHash();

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

        String cheatReq = null;
        String cheatResp = null;
        String cheatJobId = null;
        String devLanguage = bizCompetitionInfoVo.getDevLanguage();
        Long submitSourceCode = bizCompetitionInfoVo.getSubmitSourceCode();
        Long competitionInfoId = bizCompetitionInfoVo.getId();
        // 如果提交源码 需要对源码进行反作弊校验
        if (submitSourceCode == 1L) {
            // 建立临时目录 temp用于存放解压文件 ， 只获取源码
            // 解压IPFS文件路径，将源码放入到指定路径中
            String tmpPath = anticodeCheatTmpPath + teamId+"_"+System.currentTimeMillis();
            String competitionInfoIdStr = "competition_"+ competitionInfoId;
            String userIdStr = "team_"+ teamId+"_"+System.currentTimeMillis();
            String thisIncomingPath = incomingPath + competitionInfoIdStr+"/"+userIdStr;
            String thisCorpusPath = corpusePath + competitionInfoIdStr;

            log.info("递归删除 thisIncomingPath {}", incomingPath+competitionInfoIdStr);
            FileUtils.deleteFoldersByPrefix(incomingPath+competitionInfoIdStr, "team_"+ teamId);
            log.info("递归删除 thisCorpusPath {}", thisCorpusPath);
            FileUtils.deleteFoldersByPrefix(thisCorpusPath, "user_"+ teamId);

            // 递归创建路径
            FileUtils.createDir(tmpPath);
            FileUtils.createDir(thisIncomingPath);

            log.info("创建CorpusPath================ {}", thisCorpusPath);
            File corpusPath = new File(thisCorpusPath);
            if (!corpusPath.exists()) {
                corpusPath.mkdirs();
            }



            // 将临时目录下文件 移动到incoming目录下
            // 1、ipfs下载文件
            Map<String,Object> ipfsMap = downloadFileFromIPFS(modelFileHash, tmpPath);
            File ipfsFile = (File) ipfsMap.get("ipfsFile");
            String fileType = (String)ipfsMap.get("fileType");
            // 2、处理压缩文件
            File tempDir = new File(tmpPath);
            LinuxExtractFileUtils.extractFile(ipfsFile, tempDir, fileType);

            String sourceCodePath = tmpPath + "/source_code";
            String thisIncomingPathStr = thisIncomingPath + "/source_code";
            FileUtils.copyFolderRecursively(sourceCodePath, thisIncomingPathStr);

            FileUtils.deleteFolders(tmpPath);
            log.info("删除临时路径");

            // 提交代码的目录路径
            String submissionDir = "incoming/"+competitionInfoIdStr+"/"+userIdStr;
            // todo: 创建incoming目录文件夹
            // todo: 创建corpus目录文件夹， 通过后写入到目录中
            List<String> corpusDirs = Arrays.asList("corpus/"+competitionInfoIdStr);
            AntiCheatTaskJobReq.Options options = new AntiCheatTaskJobReq.Options();
            AntiCheatTaskJobReq.Thresholds thresholds = new AntiCheatTaskJobReq.Thresholds();
            options.setThresholds(thresholds);
            AntiCheatTaskJobReq.Weights weights = new AntiCheatTaskJobReq.Weights();
            options.setWeights(weights);

            AntiCheatTaskJobReq antiCheatTaskJobReq = new AntiCheatTaskJobReq();
            antiCheatTaskJobReq.setSubmission_dir(submissionDir);
            antiCheatTaskJobReq.setCorpus_dirs(corpusDirs);
            antiCheatTaskJobReq.setCallback_url(antiCheatCallBackUrl);
            antiCheatTaskJobReq.setOptions( options);
            antiCheatTaskJobReq.setLanguage(devLanguage);
            cheatReq = JsonUtils.toJsonString(antiCheatTaskJobReq);
            log.info("反作弊作业请求:{}", cheatReq);
            String cheatResult = HttpUtil.post(antiCheatCompareJobUrl, cheatReq);
            log.info("反作弊作业结果:{}", cheatResult);
            cheatResp = cheatResult;
            AntiCheatTaskJobResp antiCheatTaskJobResp = JsonUtils.parseObject(cheatResult, AntiCheatTaskJobResp.class);
            if (!antiCheatTaskJobResp.getOk()) {
                throw new ValidateParamException("反作弊作业失败");
            }
            String job_id = antiCheatTaskJobResp.getData().getJob_id();
            cheatJobId = job_id;
        }

        String folderName = bo.getCompetitionId() + "_" + bo.getTeamId() + "_" + System.currentTimeMillis();
        String hashVal = EncryptionUtils.toSHA256(folderName);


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
        model.setAntiCheatStatus(AntiCheatTaskStatusEnum.RUNNING.getCode());
        model.setAntiCheatReq(cheatReq);
        model.setAntiCheatResp(cheatResp);
        model.setAntiCheatJobId(cheatJobId);
        int result = baseMapper.insert(model);
       /* if (result>0) {
            Long modelId = model.getId();

            ForkJoinPool.commonPool().execute(()-> {
                try {
                    ModelScoreHandler fetch = ModelScoreHandlerHolder.fetch(objByCode.getCode());
                    fetch.autoScore(modelId, bo.getCompetitionId(), bo.getFileHash(), hashVal);
                } catch (Exception e) {
                    log.error("异步处理模型失败，modelId: {}", modelId, e);
                }
            });
        }*/

        return result>0;
    }

    @Override
    public Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo) throws Exception {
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
        String algorithmMethod = bizCompetitionInfoVo.getAlgorithmMethod();
        CompetitionAlgorithmMethodEnum objByCode = CompetitionAlgorithmMethodEnum.getObjByCode(algorithmMethod);
        if (objByCode == null) {
            throw new ValidateParamException("算法方法不存在");
        }

        String userName = bo.getUserName();
        String password = bo.getPassword();
        String modelFileUrl = bo.getModelFileUrl();
        String modelFileHash = bo.getFileHash();
        String folderName = bo.getCompetitionId() + "_" + userId + "_" + System.currentTimeMillis();
        String hashVal = EncryptionUtils.toSHA256(folderName);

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

        String cheatReq = null;
        String cheatResp = null;
        String cheatJobId = null;
        String devLanguage = bizCompetitionInfoVo.getDevLanguage();
        Long submitSourceCode = bizCompetitionInfoVo.getSubmitSourceCode();
        Long competitionInfoId = bizCompetitionInfoVo.getId();
        // 如果提交源码 需要对源码进行反作弊校验
        if (submitSourceCode == 1L) {
            // 建立临时目录 temp用于存放解压文件 ， 只获取源码
            // 解压IPFS文件路径，将源码放入到指定路径中
            String tmpPath = anticodeCheatTmpPath + userId+"_"+System.currentTimeMillis();
            String competitionInfoIdStr = "competition_"+ competitionInfoId;
            String userIdStr = "user_"+ userId+"_"+System.currentTimeMillis();
            String thisIncomingPath = incomingPath + competitionInfoIdStr+"/"+userIdStr;
            String thisCorpusPath = corpusePath + competitionInfoIdStr;

            log.info("递归删除 thisIncomingPath {}", incomingPath+competitionInfoIdStr);
            FileUtils.deleteFoldersByPrefix(incomingPath+competitionInfoIdStr, "user_"+ userId);
            log.info("递归删除 thisCorpusPath {}", thisCorpusPath);
            FileUtils.deleteFoldersByPrefix(thisCorpusPath, "user_"+ userId);

            // 递归创建路径
            FileUtils.createDir(tmpPath);
            FileUtils.createDir(thisIncomingPath);

            log.info("创建CorpusPath================ {}", thisCorpusPath);
            File corpusPath = new File(thisCorpusPath);
            if (!corpusPath.exists()) {
                corpusPath.mkdirs();
            }



            // 将临时目录下文件 移动到incoming目录下
            // 1、ipfs下载文件
            Map<String,Object> ipfsMap = downloadFileFromIPFS(modelFileHash, tmpPath);
            File ipfsFile = (File) ipfsMap.get("ipfsFile");
            String fileType = (String)ipfsMap.get("fileType");
            // 2、处理压缩文件
            File tempDir = new File(tmpPath);
            LinuxExtractFileUtils.extractFile(ipfsFile, tempDir, fileType);

            String sourceCodePath = tmpPath + "/source_code";
            String thisIncomingPathStr = thisIncomingPath + "/source_code";
            FileUtils.copyFolderRecursively(sourceCodePath, thisIncomingPathStr);

            FileUtils.deleteFolders(tmpPath);
            log.info("删除临时路径");

            // 提交代码的目录路径
            String submissionDir = "incoming/"+competitionInfoIdStr+"/"+userIdStr;
            // todo: 创建incoming目录文件夹
            // todo: 创建corpus目录文件夹， 通过后写入到目录中
            List<String> corpusDirs = Arrays.asList("corpus/"+competitionInfoIdStr);
            AntiCheatTaskJobReq.Options options = new AntiCheatTaskJobReq.Options();
            AntiCheatTaskJobReq.Thresholds thresholds = new AntiCheatTaskJobReq.Thresholds();
            options.setThresholds(thresholds);
            AntiCheatTaskJobReq.Weights weights = new AntiCheatTaskJobReq.Weights();
            options.setWeights(weights);

            AntiCheatTaskJobReq antiCheatTaskJobReq = new AntiCheatTaskJobReq();
            antiCheatTaskJobReq.setSubmission_dir(submissionDir);
            antiCheatTaskJobReq.setCorpus_dirs(corpusDirs);
            antiCheatTaskJobReq.setCallback_url(antiCheatCallBackUrl);
            antiCheatTaskJobReq.setOptions( options);
            antiCheatTaskJobReq.setLanguage(devLanguage);
            cheatReq = JsonUtils.toJsonString(antiCheatTaskJobReq);
            log.info("反作弊作业请求:{}", cheatReq);
            String cheatResult = HttpUtil.post(antiCheatCompareJobUrl, cheatReq);
            log.info("反作弊作业结果:{}", cheatResult);
            cheatResp = cheatResult;
            AntiCheatTaskJobResp antiCheatTaskJobResp = JsonUtils.parseObject(cheatResult, AntiCheatTaskJobResp.class);
            if (!antiCheatTaskJobResp.getOk()) {
                throw new ValidateParamException("反作弊作业失败");
            }
            String job_id = antiCheatTaskJobResp.getData().getJob_id();
            cheatJobId = job_id;
        }

        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);

        BizCompetitionModel model = new BizCompetitionModel();
        model.setCompetitionId(bo.getCompetitionId());
        model.setBizId(LoginHelper.getUserId());

        model.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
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
        model.setAntiCheatStatus(AntiCheatTaskStatusEnum.RUNNING.getCode());
        model.setAntiCheatReq(cheatReq);
        model.setAntiCheatResp(cheatResp);
        model.setAntiCheatJobId(cheatJobId);
        int insert = baseMapper.insert(model);

        if (insert>0) {

           /* Long modelId = model.getId();
            ForkJoinPool.commonPool().execute(()-> {
                try {
                    ModelScoreHandler fetch = ModelScoreHandlerHolder.fetch(objByCode.getCode());
                    fetch.autoScore(modelId, bo.getCompetitionId(), bo.getFileHash(), hashVal);
                } catch (Exception e) {
                    log.error("异步处理模型失败，modelId: {}", modelId, e);
                }
            });*/
        }
        return insert>0;
    }

    private Map<String, Object> downloadFileFromIPFS(String ipfsCid, String dirPath) throws Exception{
        log.info("---------------------->>>> 1、ipfs下载文件 ---------------------->>>>");
        IPFS ipfs = new IPFS(ipfsIp4Url);
        // 将字符串 CID 转换为 Multihash 对象
        Multihash fileHash = Multihash.fromBase58(ipfsCid);
        byte[] fileData = ipfs.cat(fileHash);

        String fileType = com.ruoyi.common.utils.FileUtils.getFileType(fileData);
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

    @Override
    public BizCompetitionModelVo queryByAntiCheatJobId(String jobId) {
        return baseMapper.selectVoOne(new LambdaQueryWrapper<BizCompetitionModel>().eq(BizCompetitionModel::getAntiCheatJobId, jobId).last("limit 1"));
    }

    @Override
    public void autoScore(BizCompetitionModelVo model) {
        Long modelId = model.getId();
        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(model.getCompetitionId());
        String algorithmMethod = bizCompetitionInfoVo.getAlgorithmMethod();
        CompetitionAlgorithmMethodEnum objByCode = CompetitionAlgorithmMethodEnum.getObjByCode(algorithmMethod);
        if (objByCode == null) {
            throw new ValidateParamException("算法方法不存在");
        }
        Long bizId = model.getBizId();
        String folderName = model.getCompetitionId() + "_" + bizId + "_" + System.currentTimeMillis();
        String hashVal = EncryptionUtils.toSHA256(folderName);
        ForkJoinPool.commonPool().execute(()-> {
            try {
                ModelScoreHandler fetch = ModelScoreHandlerHolder.fetch(objByCode.getCode());
                fetch.autoScore(modelId, model.getCompetitionId(), model.getModelFileHash(), hashVal);
            } catch (Exception e) {
                log.error("异步处理模型失败，modelId: {}", modelId, e);
            }
        });
    }

    @Override
    public void copyCheatSourceCode(BizCompetitionModelVo modelVo) {
        String antiCheatReq = modelVo.getAntiCheatReq();
        log.info("antiCheatReq====>>> {}", antiCheatReq);
        AntiCheatTaskJobReq antiCheatTaskJobReq = JsonUtils.parseObject(antiCheatReq, AntiCheatTaskJobReq.class);
        log.info("antiCheatTaskJobReq====>>> {}", JsonUtils.toJsonString(antiCheatTaskJobReq));
        String submissionDir = antiCheatTaskJobReq.getSubmission_dir();
        String incoming = submissionDir.replace("incoming", "");
        String sourceCodePath = incomingPath + incoming+"/source_code";
        String targetPath = corpusePath + incoming + "/source_code";
        FileUtils.copyFolderRecursively(sourceCodePath, targetPath);

        log.info("复制源码成功至 corpus路径");
    }
}
