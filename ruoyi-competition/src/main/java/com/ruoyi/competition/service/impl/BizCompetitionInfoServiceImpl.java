package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.domain.vo.SysUserAvatarVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.bo.*;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.competition.repository.CompetitionInfoRepository;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import com.ruoyi.system.domain.SysOss;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.repository.SysUserRepository;
import com.ruoyi.system.service.ISysOssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * 赛事信息Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizCompetitionInfoServiceImpl implements IBizCompetitionInfoService {

    private final CompetitionInfoRepository competitionInfoRepository;
    private final BizCompetitionTeamMapper bizCompetitionTeamMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final BizCompetitionStatusLogMapper competitionStatusLogMapper;
    private final BizCompetitionTeamUserMapper bizCompetitionTeamUserMapper;
    private final BizCompetitionCollectMapper bizCompetitionCollectMapper;
    private final ISysOssService sysOssService;
    private final IBizCompetitionDatasetInfoService datasetInfoService;
    private final SysUserRepository userRepository;
    private final BizCompetitionResultMapper bizCompetitionResultMapper;
    private final NeeProcedureInfoMapper neeProcedureInfoMapper;
    private final NeeStateTracingMapper stateTracingMapper;

    private static Map<String, String> competitionTypeMap = new HashMap<>();
    private static Map<String, String> publishScopeMap = new HashMap<>();
    private static Map<String, String> competitionModeMap = new HashMap<>();
    private static Map<String, String> algorithmMethodMap = new HashMap<>();

    static {
        competitionTypeMap = convertDictDataToMap("dict_competition_type");
        publishScopeMap = convertDictDataToMap("publish_scope");
        competitionModeMap = convertDictDataToMap("competition_mode");
        algorithmMethodMap = convertDictDataToMap("competition_algorithm_method");
    }

    private static Map<String, String> convertDictDataToMap(String dictDataType) {
        List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, dictDataType);
        return dictDataList==null?new HashMap<>(): dictDataList.stream().collect(Collectors.toMap(SysDictData::getDictValue, SysDictData::getDictLabel));
    }

    /**
     * 查询赛事信息
     */
    @Override
    public BizCompetitionInfoVo queryById(Long id){
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(id);

        if (bizCompetitionInfoVo == null) {
            log.error("赛事信息不存在");
            return null;
        }
        BizCompetitionDatasetInfo datasetInfo = datasetInfoService.getUseOneDataset(id, CompetitionDataSetTypeEnum.DATASET);
        BizCompetitionDatasetInfo standardsetInfo = datasetInfoService.getUseOneDataset(id, CompetitionDataSetTypeEnum.STANDARD);
        if (datasetInfo !=null) {
            bizCompetitionInfoVo.setDatasetOssUrl(datasetInfo.getOssUrl());
            bizCompetitionInfoVo.setDatasetOssName(datasetInfo.getFileName());
            bizCompetitionInfoVo.setDatasetOssId(datasetInfo.getOssId());
        }

        if (standardsetInfo !=null) {
            bizCompetitionInfoVo.setStandardOssUrl(standardsetInfo.getOssUrl());
            bizCompetitionInfoVo.setStandardOssName(standardsetInfo.getFileName());
            bizCompetitionInfoVo.setStandardOssId(standardsetInfo.getOssId());
        }

        bizCompetitionInfoVo.setTypeName(competitionTypeMap.get(bizCompetitionInfoVo.getTypeId()+""));
        bizCompetitionInfoVo.setPublishScopeName(publishScopeMap.get(bizCompetitionInfoVo.getPublishScopeId()+""));
        bizCompetitionInfoVo.setModelTypeName(competitionModeMap.get(bizCompetitionInfoVo.getModelTypeId()+""));
        bizCompetitionInfoVo.setAlgorithmMethodName(algorithmMethodMap.get(bizCompetitionInfoVo.getAlgorithmMethod()+""));
        return bizCompetitionInfoVo;
    }

    /**
     * 查询赛事信息
     */
    @Override
    public BizCompetitionInfoVo queryApiDetailById(Long id){
        BizCompetitionInfoVo bizCompetitionInfoVo = queryById(id);

        if (bizCompetitionInfoVo == null) {
            log.error("赛事信息不存在");
            return null;
        }

        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            Long publishScopeId = bizCompetitionInfoVo.getPublishScopeId();
            if (!PublishScopeEnum.GK.getCode().equals(publishScopeId)) {
                throw new RuntimeException("未登录状态下只能查看公共赛事详情");
            }
        } else {
            SysUser sysUser = userRepository.selectById(userId);
            if (sysUser.getSecretLevel() == null) {
                log.info("用户涉密级别为空，返回空");
                return null;
            }

            // 如果涉密级别小于赛事要求，返回空
            if (sysUser.getSecretLevel() < bizCompetitionInfoVo.getPublishScopeId()) {
                log.info("用户涉密级别小于赛事要求，返回空");
                return null;
            }

            BizCompetitionCollect bizCompetitionCollect =bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>().eq(BizCompetitionCollect::getUserId, userId)
                .eq(BizCompetitionCollect::getBizId, id)
                .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMPETITION.getCode()).last("limit 1")
            );
            if (bizCompetitionCollect != null) {
                bizCompetitionInfoVo.setIsCollect(true);
                bizCompetitionInfoVo.setCollectId(bizCompetitionCollect.getId());
            }

            if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
                bizCompetitionInfoVo.setShowApplyButton(CommonYesOrNoEnum.YES.getCode());
                if (sysUser ==null || sysUser.getSecretLevel()<bizCompetitionInfoVo.getPublishScopeId()) {
                    bizCompetitionInfoVo.setShowApplyButton(CommonYesOrNoEnum.NO.getCode());
                } else {
                    BizCompetitionApply competitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
                        .eq(BizCompetitionApply::getCompetitionId, bizCompetitionInfoVo.getId())
                        .eq(BizCompetitionApply::getApplyUserId, userId)
                        .orderByDesc(BizCompetitionApply::getId)
                        .last("limit 1")
                    );
                    if (competitionApply !=null) {
                        bizCompetitionInfoVo.setApplyStatus(competitionApply.getApprovalStatus());
                        if (CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(competitionApply.getApprovalStatus()) || CompetitionApplyApprovalStatusEnum.WAIT.getCode().equals(competitionApply.getApprovalStatus())) {
                            bizCompetitionInfoVo.setShowApplyButton(CommonYesOrNoEnum.NO.getCode());
                        } else if (CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode().equals(competitionApply.getApprovalStatus())) {
                            bizCompetitionInfoVo.setApplyRejectReason(competitionApply.getApprovalOpinion());
                            bizCompetitionInfoVo.setOldApplyId(competitionApply.getId());
                        }
                    }
                }
            } else if (CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
                if (bizCompetitionInfoVo.getSubmitStartTime().getTime()<System.currentTimeMillis() && bizCompetitionInfoVo.getSubmitEndTime().getTime()>System.currentTimeMillis()) {
                    bizCompetitionInfoVo.setShowSubmitModelButton(true);
                }
            }
        }

        return bizCompetitionInfoVo;
    }

    @Override
    public List<BizCompetitionInfo> getBatchCompetitionIdList() {

        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getStatus,
                Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                    CompetitionStatusEnum.PASS.getCode(),
                    CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode())
            ).select(BizCompetitionInfo::getId, BizCompetitionInfo::getCompetitionName, BizCompetitionInfo::getCreateTime);
        lqw.orderByDesc(BizCompetitionInfo::getCreateTime);
        return competitionInfoRepository.selectList(lqw);
    }

    @Override
    public TableDataInfo<BizCompetitionInfoVo> relatedApiCompetitionPage(PageQuery pageQuery) {
        return null;
    }

    @Override
    public Boolean updateById(BizCompetitionInfo update) {
        return competitionInfoRepository.updateById( update)>0;
    }

    /**
     * 查询赛事信息列表
     */
    @Override
    public TableDataInfo<BizCompetitionInfoVo> queryPageList(BizCompetitionInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionInfoVo> result = competitionInfoRepository.selectVoPage(pageQuery.build(), lqw);
        if(result!=null && result.getTotal()>0 ) {
            for (BizCompetitionInfoVo record : result.getRecords()) {

                record.setTypeName(competitionTypeMap.get(record.getTypeId()+""));
                record.setPublishScopeName(publishScopeMap.get(record.getPublishScopeId()+""));
                record.setModelTypeName(competitionModeMap.get(record.getModelTypeId()+""));
                record.setAlgorithmMethodName(algorithmMethodMap.get(record.getAlgorithmMethod()+""));
            }
        }
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事信息列表
     */
    @Override
    public List<BizCompetitionInfoVo> queryList(BizCompetitionInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(bo);
        return competitionInfoRepository.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionInfo> buildQueryWrapper(BizCompetitionInfoBo bo) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getCompetitionName()), BizCompetitionInfo::getCompetitionName, bo.getCompetitionName());
        lqw.eq(bo.getId() != null, BizCompetitionInfo::getId, bo.getId());
        lqw.eq(bo.getTypeId() != null, BizCompetitionInfo::getTypeId, bo.getTypeId());
        lqw.eq(bo.getPublishScopeId() != null, BizCompetitionInfo::getPublishScopeId, bo.getPublishScopeId());
        lqw.eq(bo.getRegistrationStartTime() != null, BizCompetitionInfo::getRegistrationStartTime, bo.getRegistrationStartTime());
        lqw.eq(bo.getRegistrationEndTime() != null, BizCompetitionInfo::getRegistrationEndTime, bo.getRegistrationEndTime());
        lqw.eq(bo.getSubmitStartTime() != null, BizCompetitionInfo::getSubmitStartTime, bo.getSubmitStartTime());
        lqw.eq(bo.getSubmitEndTime() != null, BizCompetitionInfo::getSubmitEndTime, bo.getSubmitEndTime());
        lqw.eq(bo.getPublishResultStartTime() != null, BizCompetitionInfo::getPublishResultStartTime, bo.getPublishResultStartTime());
        lqw.eq(bo.getPublishResultEndTime() != null, BizCompetitionInfo::getPublishResultEndTime, bo.getPublishResultEndTime());
        lqw.eq(bo.getSubmitSourceCode() != null, BizCompetitionInfo::getSubmitSourceCode, bo.getSubmitSourceCode());
        lqw.eq(bo.getSubmitCompetitionInformation() != null, BizCompetitionInfo::getSubmitCompetitionInformation, bo.getSubmitCompetitionInformation());
        lqw.eq(bo.getStatus() != null, BizCompetitionInfo::getStatus, bo.getStatus());
        lqw.eq(bo.getApprovalStatus() != null, BizCompetitionInfo::getApprovalStatus, bo.getApprovalStatus());
        lqw.eq(bo.getApplyUserId() != null, BizCompetitionInfo::getApplyUserId, bo.getApplyUserId());
        lqw.eq(bo.getModelTypeId() != null, BizCompetitionInfo::getModelTypeId, bo.getModelTypeId());
        lqw.ge(bo.getApprovalFlag() != null, BizCompetitionInfo::getStatus, 1L);
        lqw.eq(StringUtils.isNotBlank(bo.getDevLanguage()), BizCompetitionInfo::getDevLanguage, bo.getDevLanguage());
        return lqw;
    }

    /**
     * 新增赛事信息
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long insertByBo(BizCompetitionInfoBo bo) {

        BizCompetitionInfo add = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(add);
        add.setCreateBy(LoginHelper.getNickName());
        add.setApplyUserId(LoginHelper.getUserId());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setApprovalStatus(CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode()); // 待审核
        add.setStatus(CompetitionStatusEnum.APPROVAL_ING.getCode()); // 审核中
        add.setViewNum(0L);
        add.setCollectNum(0L);
        add.setDatasetOssVersion(1L);
        add.setStandardOssVersion(1L);
        // 校验赛事名称不能重复
        this.checkRepeatName(add.getCompetitionName());
        // 对时间进行校验
        this.checkCompetitionTime(add);

        Long dataOssId = bo.getDataOssId();
        if (dataOssId != null) {
            SysOssVo sysOssVo = sysOssService.getById(dataOssId);
            add.setDataOssName(sysOssVo!=null?sysOssVo.getOriginalName():null);
        }

        if (StringUtils.isBlank(add.getDevLanguage())) {
            throw new ValidateParamException("请选择开发语言");
        }

        NeeProcedureInfo needVo = new NeeProcedureInfo();
        Long needId = add.getNeedId();
        if (needId != null) {
            needVo = neeProcedureInfoMapper.selectById(needId);
            String demandType = needVo.getDemandType();
            if (!DemandTypeEnum.SS.getName().equals(demandType)) {
                throw new ValidateParamException("非赛事相关需求");
            }
            Long demandCheckState = needVo.getDemandCheckState();
            if (!Arrays.asList(NeedStatusEnum.WAIT_ISSUE.getCode(), NeedStatusEnum.DEVELOPING.getCode()).contains(demandCheckState)) {
                throw new ValidateParamException("关联需求不存在或者状态异常");
            }
            // 校验需求是否被使用
            this.checkNeedUse(needId);

            String techniqueClass = needVo.getTechniqueClass();
            if (!add.getDevLanguage().equals(techniqueClass)) {
                throw new ValidateParamException("开发语言不一致");
            }
            add.setNeedJson(convertNeedJson(needVo));
            add.setNeedName(needVo!=null?needVo.getDemandName():null);
        }
        boolean flag = competitionInfoRepository.insert(add) > 0;
        if (flag) {
            Long datasetOssId = bo.getDatasetOss();
            Long standardOssId = bo.getStandardOss();

            this.insertDataSetData(add.getId(), datasetOssId, CompetitionDataSetTypeEnum.DATASET.getCode());
            this.insertDataSetData(add.getId(), standardOssId, CompetitionDataSetTypeEnum.STANDARD.getCode());

            Long id = add.getId();
            LoginUser loginUser = LoginHelper.getLoginUser();
            // 维护赛事状态
            this.addLog(loginUser, new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.CREATED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CREATED.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

            this.addLog(loginUser, new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .setStatusName(CompetitionLogStatusEnum.APPROVAL_ING.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

        }

        // 变更需求状态为 “开发中”
        if (needId !=null && needVo.getDemandCheckState().equals(NeedStatusEnum.WAIT_ISSUE.getCode())) {
            NeeProcedureInfo update = new NeeProcedureInfo();
            update.setDemandCheckState(NeedStatusEnum.DEVELOPING.getCode());
            neeProcedureInfoMapper.update(update, new LambdaUpdateWrapper<NeeProcedureInfo>()
                .eq(NeeProcedureInfo::getId, needVo.getId()));

            syncStateTracing(needId, null,  NeedStatusEnum.DEVELOPING.getCode());
        }
        return add.getId();
    }

    /**
     * 同步状态追踪数据
     * */
    public void syncStateTracing(Long demandId , String opinion , Long demandState){
        try {
            NeeStateTracing neeStateTracing = new NeeStateTracing();
            neeStateTracing.setDemandId(demandId)
                .setUserId(LoginHelper.getUserId())
                .setDemandState(demandState)
                .setOperationalBy(LoginHelper.getUsername())
                .setOperationalDatetime(new Date())
                .setOperationalOpinion(opinion)
                .setCreateBy(LoginHelper.getUsername())
                .setCreateTime(new Date());
            stateTracingMapper.insert(neeStateTracing);
        } catch (Exception e) {
            log.error("同步状态追踪数据异常", e);
        }
    }

    private void checkNeedUse(Long needId) {

        Long useNum = competitionInfoRepository.selectCount(new LambdaQueryWrapper<BizCompetitionInfo>().eq(BizCompetitionInfo::getNeedId, needId)
            .in(BizCompetitionInfo::getStatus, Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.REGISTRATION_ENDED.getCode(),
                CompetitionStatusEnum.RESULT_PUBLISHED.getCode()
//                ,CompetitionStatusEnum.FINISH.getCode()
            )));
       if (useNum >0) {
           throw new RuntimeException("需求已关联其他赛事");
       }
    }
    private void checkRepeatName(String competitionName) {
    }

    private String convertNeedJson(NeeProcedureInfo needVo) {
        BizRelateNeedVo bizRelateNeedVo = new BizRelateNeedVo();
        bizRelateNeedVo.setId(needVo.getId());
        bizRelateNeedVo.setName(needVo.getDemandName());
        // 需求描述
        bizRelateNeedVo.setNeedDesc(needVo.getDemandDescribeText());

        // 需求文件ID
        Long demandFileId = needVo.getDemandFileId();
        bizRelateNeedVo.setFileOssId(demandFileId);

        SysOssVo sysOssVo = sysOssService.getById(demandFileId);
        bizRelateNeedVo.setFileOssName(sysOssVo!=null?sysOssVo.getOriginalName():null);
        bizRelateNeedVo.setFileOssUrl(sysOssVo!=null?sysOssVo.getUrl():null);
        // 所属领域
        bizRelateNeedVo.setBelongField(needVo.getBelongingField());
        // 技术分类 techniqueClass
//        bizRelateNeedVo.setTechnicalClassId(needVo.getTechniqueClass()==null?null:Long.valueOf(needVo.getTechniqueClass()));
        bizRelateNeedVo.setTechniqueClass(needVo.getTechniqueClass());
        // 关键词
        bizRelateNeedVo.setKeyWords(needVo.getKeyWords());

        bizRelateNeedVo.setMindFile(needVo.getDemandDescribeMind());
        return JsonUtils.toJsonString(bizRelateNeedVo);
    }

    private void checkCompetitionTime(BizCompetitionInfo add) {

        // 报名开始时间
        Date registrationStartTime = add.getRegistrationStartTime();
        // 报名结束时间
        Date registrationEndTime = add.getRegistrationEndTime();
        // 作品提交开始时间
        Date submitStartTime = add.getSubmitStartTime();
        Date submitEndTime = add.getSubmitEndTime();

        Date publishResultStartTime = add.getPublishResultStartTime();
        Date publishResultEndTime = add.getPublishResultEndTime();


        if (registrationStartTime.getTime() > registrationEndTime.getTime()) {
            throw new ValidateParamException("报名开始时间不能大于报名结束时间");
        }

        if (submitStartTime.getTime() > submitEndTime.getTime()) {
            throw new ValidateParamException("作品提交开始时间不能大于作品提交结束时间");
        }

        if (publishResultStartTime.getTime() > publishResultEndTime.getTime()) {
            throw new ValidateParamException("结果公示开始时间不能大于结果公示结束时间");
        }

        if (registrationEndTime.getTime()>submitStartTime.getTime()) {
            throw new ValidateParamException("报名结束时间不能大于作品提交开始时间");
        }

        if (submitEndTime.getTime()>publishResultStartTime.getTime()) {
            throw new ValidateParamException("作品提交结束时间不能大于结果公示开始时间");
        }

        if (registrationStartTime.getTime()< System.currentTimeMillis()) {
            throw new ValidateParamException("报名开始时间不能小于当前时间");
        }
    }

    private void insertDataSetData(Long competitionId, Long ossId, Long datesetType) {
        SysOssVo sysOssVo = sysOssService.getById(ossId);
        BizCompetitionDatasetInfo bizCompetitionDatasetInfo = new BizCompetitionDatasetInfo()
            .setBizId(competitionId)
            .setBizType(CompetitionDataSetBizTypeEnum.COMPETITION.getCode())
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setFileName(sysOssVo.getOriginalName())
            .setFileType(DatasetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix()))
            .setUploadTime(new Date())
            .setVersion(1L)
            .setDataType(datesetType)
            .setUseFlag(CommonYesOrNoEnum.YES.getCode())
            .setOssId(ossId)
            .setOssUrl(sysOssVo.getUrl())
            .setUserId(LoginHelper.getUserId());
        bizCompetitionDatasetInfo.setCreateBy(LoginHelper.getUsername());
        bizCompetitionDatasetInfo.setCreateTime(new Date());
        datasetInfoService.insert(bizCompetitionDatasetInfo);
    }

    /**
     * 修改赛事信息
     */
    @Override
    public Boolean updateByBo(BizCompetitionInfoBo bo) {
        BizCompetitionInfo update = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(update);
        return competitionInfoRepository.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return competitionInfoRepository.deleteBatchIds(ids) > 0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean approvalPass(BizCompetitionInfoApprovalBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long status = bizCompetitionInfoVo.getStatus();
        if (!CompetitionStatusEnum.APPROVAL_ING.getCode().equals(status)) {
            throw new ValidateParamException("非赛事审核状态");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.PASS.getCode());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.PASS.getCode());
        update.setApprovalUserId(LoginHelper.getUserId());
        update.setApprovalTime(new Date());
        update.setApprovalUserName(LoginHelper.getUsername());
        update.setApprovalResult(CompetitionInfoApprovalStatusEnum.PASS.getMsg());
        update.setApprovalOpinion(bo.getOpinion());
        competitionInfoRepository.updateById(update);

        LoginUser loginUser = LoginHelper.getLoginUser();
        this.addLog(loginUser,new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.PASS.getCode())
            .setStatusName(CompetitionLogStatusEnum.PASS.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.PASS.getMsg())
            .setAuditOpinion(bo.getOpinion())
        );

        return true;
    }

    @Override
    public Boolean approvalReject(BizCompetitionInfoApprovalBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new ValidateParamException("赛事信息不存在");
        }

        if (!CompetitionStatusEnum.APPROVAL_ING.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new ValidateParamException("非赛事审核状态");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.NOT_PASS.getCode());
        update.setApprovalStatus(CompetitionInfoApprovalStatusEnum.REJECTED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        update.setApprovalUserId(LoginHelper.getUserId());
        update.setApprovalTime(new Date());
        update.setApprovalUserName(LoginHelper.getUsername());
        update.setApprovalResult(CompetitionInfoApprovalStatusEnum.REJECTED.getMsg());
        update.setApprovalOpinion(bo.getOpinion());
        competitionInfoRepository.updateById(update);
        LoginUser loginUser = LoginHelper.getLoginUser();
        this.addLog(loginUser,new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.NOT_PASS.getCode())
            .setStatusName(CompetitionLogStatusEnum.NOT_PASS.getMsg())
            .setAuditResult(CompetitionLogStatusEnum.NOT_PASS.getMsg())
            .setAuditOpinion(bo.getOpinion())
        );

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean invalid(BizCompetitionInfoInvalidBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.getCompetitionInfoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("赛事已开始报名,不能废弃赛事");
        }

        if (!CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode().equals(bizCompetitionInfoVo.getStatus())
            && !CompetitionStatusEnum.FINISH.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("非即将报名状态或完成状态，不能进行作废赛事");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.INVALID.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        competitionInfoRepository.updateById(update);

        LoginUser loginUser = LoginHelper.getLoginUser();
        this.addLog(loginUser,new BizCompetitionStatusLog()
            .setCompetitionId(bo.getId())
            .setStatusId(CompetitionLogStatusEnum.INVALID.getCode())
             .setStatusName(CompetitionLogStatusEnum.INVALID.getMsg())
        );

        // 作废成功后，要将赛事从用户收藏列表移除
        ForkJoinPool.commonPool().execute(()-> {
            this.removeFavData(bo.getId());
        });

        return true;
    }

    /**
     * 作废成功后，要将赛事从用户收藏列表移除
     * @param id
     */
    private void removeFavData(Long id) {
        bizCompetitionCollectMapper.delete(new LambdaQueryWrapper<BizCompetitionCollect>()
                                            .eq(BizCompetitionCollect::getBizId,id)
                                            .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMPETITION.getCode())
        );
    }

    private BizCompetitionInfoVo getCompetitionInfoById(Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.queryById(id);
        if (bizCompetitionInfoVo==null){
            return null;
        }
        // 处理报名
        Long status = bizCompetitionInfoVo.getStatus();
        Date registrationStartTime = bizCompetitionInfoVo.getRegistrationStartTime();
        Date registrationEndTime = bizCompetitionInfoVo.getRegistrationEndTime();
        if (CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode().equals(status)) {
            if (registrationStartTime.compareTo(new Date())<=0) {
                bizCompetitionInfoVo.setStatus(CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode());

                BizCompetitionInfo competitionInfoUpdate = new BizCompetitionInfo();
                competitionInfoUpdate.setId(id);
                competitionInfoUpdate.setStatus(bizCompetitionInfoVo.getStatus());
                competitionInfoRepository.updateById(competitionInfoUpdate);
                LoginUser loginUser = LoginHelper.getLoginUser();
                this.addLog(loginUser,new BizCompetitionStatusLog()
                        .setCompetitionId(id)
                        .setStatusId(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode())
                        .setStatusName(CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getMsg())
                        .setBusinessTime(registrationStartTime)
                );
            }
        } else  if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            if (registrationEndTime.compareTo(new Date())<=0) {
                bizCompetitionInfoVo.setStatus(CompetitionStatusEnum.REGISTRATION_ENDED.getCode());

                BizCompetitionInfo competitionInfoUpdate = new BizCompetitionInfo();
                competitionInfoUpdate.setId(id);
                competitionInfoUpdate.setStatus(bizCompetitionInfoVo.getStatus());
                competitionInfoRepository.updateById(competitionInfoUpdate);
                LoginUser loginUser = LoginHelper.getLoginUser();
                this.addLog(loginUser,new BizCompetitionStatusLog()
                    .setCompetitionId(id)
                    .setStatusId(CompetitionLogStatusEnum.REGISTRATION_ENDED.getCode())
                    .setStatusName(CompetitionLogStatusEnum.REGISTRATION_ENDED.getMsg())
                    .setBusinessTime(registrationEndTime)
                );
            }
        }
        return bizCompetitionInfoVo;
    }

    @Override
    public TableDataInfo<BizCompetitionInfoVo> queryApiList(ApiCompetiontionReqBo.CompetiontionInfoBo bo, PageQuery pageQuery) {
        BizCompetitionInfoBo query = new BizCompetitionInfoBo();
        BeanUtil.copyProperties(bo, query);
        LambdaQueryWrapper<BizCompetitionInfo> lqw = buildQueryWrapper(query);
        Long userId = LoginHelper.getUserId();
        SysUser sysUser = null;
        // 未登录状态
        if (userId == null) {
            // 只能查询M级低于等于用户的M级的赛事
            lqw.eq(BizCompetitionInfo::getPublishScopeId, PublishScopeEnum.GK.getCode());
        } else {
            sysUser = userRepository.selectById(userId);
            Long secretLevel = sysUser.getSecretLevel();
            // 只能查询M级低于等于用户的M级的赛事
            lqw.le(BizCompetitionInfo::getPublishScopeId, secretLevel);
        }
        lqw.ge(BizCompetitionInfo::getStatus,CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode());
        if (StringUtils.isNotBlank(bo.getDevLanguage())) {
            lqw.like(BizCompetitionInfo::getDevLanguage, bo.getDevLanguage());
        }
        Long orderType = bo.getOrderType();
        if (ApiCompetitionOrderTypeEnum.PUBLISH_TIME.getCode().equals(orderType)) {
            lqw.orderByDesc(BizCompetitionInfo::getCreateTime);
        } else if (ApiCompetitionOrderTypeEnum.HOT.getCode().equals(orderType)) {
//            lqw.orderByDesc(BizCompetitionInfo::getCollectNum);
            lqw.last(" order by (collect_num+ view_num + like_num + comment_num) desc ");
        } else {
            lqw.orderByDesc(BizCompetitionInfo::getCreateTime);
        }
        Page<BizCompetitionInfoVo> result = competitionInfoRepository.selectVoPage(pageQuery.build(), lqw);
        SysUser finalSysUser = sysUser;
        result.getRecords().forEach(record -> {
            record.setTypeName(competitionTypeMap.get(record.getTypeId()+""));
            record.setPublishScopeName(publishScopeMap.get(record.getPublishScopeId()+""));
            record.setModelTypeName(competitionModeMap.get(record.getModelTypeId()+""));

            String applyPassMemberAvatar = record.getApplyPassMemberAvatar();
            if (StringUtils.isNotBlank(applyPassMemberAvatar)) {
                record.setAvatarVoList(JsonUtils.parseArray(applyPassMemberAvatar, SysUserAvatarVo.class));
            }


            if (userId != null) {
                BizCompetitionCollect bizCompetitionCollect =bizCompetitionCollectMapper.selectOne(new LambdaQueryWrapper<BizCompetitionCollect>()
                    .eq(BizCompetitionCollect::getUserId, userId)
                    .eq(BizCompetitionCollect::getBizId, record.getId())
                    .eq(BizCompetitionCollect::getBizType, CollectTypeEnum.COMPETITION.getCode()).last("limit 1")
                );
                if (bizCompetitionCollect != null) {
                    record.setIsCollect(true);
                    record.setCollectId(bizCompetitionCollect.getId());
                }

                if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(record.getStatus())) {
                    record.setShowApplyButton(CommonYesOrNoEnum.YES.getCode());
                    if (finalSysUser ==null || finalSysUser.getSecretLevel()<record.getPublishScopeId()) {
                        record.setShowApplyButton(CommonYesOrNoEnum.NO.getCode());
                    } else {
                        BizCompetitionApply competitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
                            .eq(BizCompetitionApply::getCompetitionId, record.getId())
                            .eq(BizCompetitionApply::getApplyUserId, userId)
                            .orderByDesc(BizCompetitionApply::getId)
                            .last("limit 1")
                        );
                        if (competitionApply !=null) {
                            record.setApplyStatus(competitionApply.getApprovalStatus());
                            if (CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(competitionApply.getApprovalStatus()) || CompetitionApplyApprovalStatusEnum.WAIT.getCode().equals(competitionApply.getApprovalStatus())) {
                                record.setShowApplyButton(CommonYesOrNoEnum.NO.getCode());
                            } else if (CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode().equals(competitionApply.getApprovalStatus())) {
                                record.setApplyRejectReason(competitionApply.getApprovalOpinion());
                                record.setOldApplyId(competitionApply.getId());
                            }
                        }
                    }
                }
            }
        });
        return TableDataInfo.build(result);
    }

    @Override
    public List<BizCompetitionInfoVo> relatedCompetitionList() {
        Long userId = LoginHelper.getUserId();
        Set<Long> competitionIds = new HashSet<>();

        // 查询个人参与的竞赛
        List<BizCompetitionApply> personalApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.PERSONAL.getCode())
//            .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
            .eq(BizCompetitionApply::getBizId, userId)
        );
        Map<Long, BizCompetitionApply> personalAppliesMap = new HashMap<>();
        Map<Long, BizCompetitionApply> teamAppliesMap = new HashMap<>();

        if (CollectionUtil.isNotEmpty(personalApplies)) {
            // 按赛事ID分组，取每组最新的一条记录
            personalAppliesMap = personalApplies.stream()
                .collect(Collectors.groupingBy(
                    BizCompetitionApply::getCompetitionId,
                    Collectors.collectingAndThen(
                        Collectors.maxBy(Comparator.comparing(BizCompetitionApply::getId)),
                        Optional::get
                    )
                ));
            competitionIds.addAll(personalAppliesMap.keySet());
        }


        // 查询团队参与的竞赛
        List<BizCompetitionTeamUserVo> teamUserList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>()
            .eq(BizCompetitionTeamUser::getUserId, userId));

        if (!teamUserList.isEmpty()) {
            List<Long> teamIds = teamUserList.stream()
                .map(BizCompetitionTeamUserVo::getTeamId)
                .collect(Collectors.toList());

            List<BizCompetitionApply> teamApplies = bizCompetitionApplyMapper.selectList(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.TEAM.getCode())
//                .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
                .in(BizCompetitionApply::getBizId, teamIds)
            );

            if (CollectionUtil.isNotEmpty(teamApplies)) {
                teamAppliesMap = teamApplies.stream()
                    .collect(Collectors.groupingBy(
                        BizCompetitionApply::getCompetitionId,
                        Collectors.collectingAndThen(
                            Collectors.maxBy(Comparator.comparing(BizCompetitionApply::getId)),
                            Optional::get
                        )
                    ));
                competitionIds.addAll(teamAppliesMap.keySet());
            }
        }

        // 根据竞赛ID查询竞赛信息
        if (competitionIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<BizCompetitionInfoVo> bizCompetitionInfoVos = competitionInfoRepository.selectVoList(new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getId, competitionIds)
            .eq(BizCompetitionInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
            .orderByDesc(BizCompetitionInfo::getCreateTime)
        );

        if (CollectionUtil.isEmpty(bizCompetitionInfoVos)) {
            return Collections.emptyList();
        }

        List<BizCompetitionInfoVo> reesultList = new ArrayList<>();
        for (BizCompetitionInfoVo item : bizCompetitionInfoVos) {

            BizCompetitionInfoVo record = queryById(item.getId());

            Long competitionStatus = record.getStatus();
            BizCompetitionApply bizCompetitionApply = null;
            Long modelTypeId = record.getModelTypeId();
            if (CompetitionModelTypeEnum.PERSONAL.getCode().equals(modelTypeId)) {
                bizCompetitionApply = personalAppliesMap.get(item.getId());
            } else  if (CompetitionModelTypeEnum.TEAM.getCode().equals(modelTypeId)) {
                bizCompetitionApply = teamAppliesMap.get(item.getId());
            }

            if (bizCompetitionApply == null) {
                continue;
            }

            record.setOldApplyId(bizCompetitionApply.getId());
            record.setApplyStatus(bizCompetitionApply.getApprovalStatus());

            // 报名结束后 是否展示下载资料
            if (CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(record.getStatus()) && bizCompetitionApply !=null
                            && CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
                Long dataOssId = record.getDataOssId();
                if (dataOssId != null) {
                    record.setShowDownDataFileButton(true);
                }
                record.setShowSubmitOnlineButton(true);
                record.setShowDataSetButton(true);
            }

            // 正在报名
            if (CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(record.getStatus()) && bizCompetitionApply !=null) {
                if (CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
                    record.setApplyRejectReason(bizCompetitionApply.getApprovalOpinion());
                }
            }

            // 是否展示提交模型按钮
            Long status = record.getStatus();
            if (CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(status) && record.getSubmitStartTime().getTime() < System.currentTimeMillis()
                            && CompetitionApplyApprovalStatusEnum.PASS.getCode().equals(bizCompetitionApply.getApprovalStatus())) {
                if (bizCompetitionApply !=null) {
                    if (record.getSubmitStartTime().getTime()<System.currentTimeMillis() && record.getSubmitEndTime().getTime()>System.currentTimeMillis()) {
                        record.setShowModelScoreButton(true);
                    }
                    if (bizCompetitionApply.getApplyUserId().equals(userId)) {
                        if (record.getSubmitStartTime().getTime()<System.currentTimeMillis() && record.getSubmitEndTime().getTime()>System.currentTimeMillis()) {
                            record.setShowSubmitModelButton(true);
                        }
                    }
                }
            }
            if (CompetitionModelTypeEnum.TEAM.getCode().equals(record.getModelTypeId())) {
               /* BizCompetitionApply apply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
                    .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.TEAM.getCode())
                    .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
                    .eq(BizCompetitionApply::getCompetitionId, record.getId())
                    .eq(BizCompetitionApply::getApplyUserId, userId).last("limit 1"));
                if (apply !=null) {*/
                    record.setTeamId(bizCompetitionApply.getBizId());
                    record.setTeamName(bizCompetitionApply.getBizName());
//                }
            }
            reesultList.add(record);
        }
        return reesultList;


    }

    @Override
    public Boolean teamApply(ApiCompetiontionReqBo.TeamApplyBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.queryById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long modelTypeId = bizCompetitionInfoVo.getModelTypeId();
        if (!CompetitionModelTypeEnum.TEAM.getCode().equals(modelTypeId)) {
            throw new RuntimeException("非团队赛事");
        }
        BizCompetitionTeamVo bizCompetitionTeamVo = bizCompetitionTeamMapper.selectVoById(bo.getTeamId());
        if (bizCompetitionTeamVo == null) {
            throw new RuntimeException("团队信息不存在");
        }

        Long status = bizCompetitionInfoVo.getStatus();
        if (!CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            throw new ValidateParamException("非赛事报名时间");
        }

        if (bo.getApplyFileId() == null && bizCompetitionInfoVo.getSubmitCompetitionInformation()==1L) {
            throw new RuntimeException("请上传参赛资料");
        }

        this.checkTeamSecretLevel(bizCompetitionInfoVo.getPublishScopeId(), bo.getTeamId());
        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, bo.getTeamId()));
        int size = bizCompetitionTeamUserVoList.size();
        if (size < bizCompetitionInfoVo.getTeamNum()) {
            throw new RuntimeException("团队人数不足,达不到赛事要求");
        }

        BizCompetitionApply bizCompetitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.TEAM.getCode())
            .eq(BizCompetitionApply::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionApply::getBizId, bo.getTeamId()).last("limit 1"));

        if (bizCompetitionApply != null && !bizCompetitionApply.getApprovalStatus().equals(CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode())) {
            throw new RuntimeException("已报名");
        }

        List<Long> userIdList = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
        for (Long aLong : userIdList) {
            BizCompetitionApply memberApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.TEAM.getCode())
                .eq(BizCompetitionApply::getCompetitionId, bo.getCompetitionId())
                .ne(BizCompetitionApply::getBizId, bo.getTeamId())
                .in(BizCompetitionApply::getApprovalStatus, Arrays.asList(CompetitionApplyApprovalStatusEnum.WAIT.getCode(), CompetitionApplyApprovalStatusEnum.PASS.getCode()))
                .like(BizCompetitionApply::getApplyMemberJson, aLong).last("limit 1")
            );
            if (memberApply!=null) {
                SysUser sysUser = userRepository.selectById(aLong);
                throw new RuntimeException("团队成员"+sysUser.getAccount() + " : "+sysUser.getUserName()+"在队伍【"+memberApply.getBizName()+"】已报名此赛事");
            }
        }


        String applyFileName = null;
        String applyFileUrl = null;
        Long applyFileId = bo.getApplyFileId();
        if (applyFileId != null) {
            SysOss sysOss = sysOssService.getOssById(applyFileId);
            if (sysOss == null) {
                throw new RuntimeException("报名资料不存在");
            }
            applyFileName = sysOss.getOriginalName();
            applyFileUrl = sysOss.getUrl();
        }
        String userIdStr = userIdList.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));
        List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
        List<BizSysUserVo> sysUserVos = BeanUtil.copyToList(sysUsers, BizSysUserVo.class);

        // todo：删除旧的报名信息
      /* if (bizCompetitionApply != null) {
           bizCompetitionApplyMapper.deleteById(bizCompetitionApply.getId());
       }*/

        BizCompetitionApply apply = new BizCompetitionApply();
        apply.setCompetitionId(bo.getCompetitionId());
        apply.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
        apply.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        apply.setBizType(CompetitionModelTypeEnum.TEAM.getCode());
        apply.setBizId(bo.getTeamId());
        apply.setBizName(bizCompetitionTeamVo.getTeamName());
        apply.setCreateBy(LoginHelper.getUsername());
        apply.setCreateTime(new Date());
        apply.setApplyTime(new Date());
        apply.setApplyFileId(applyFileId);
        apply.setApplyFileName(applyFileName);
        apply.setApplyFileUrl(applyFileUrl);
        apply.setApprovalUserId(LoginHelper.getUserId());
        apply.setApprovalStatus(CompetitionApplyApprovalStatusEnum.WAIT.getCode());
        apply.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        apply.setLeaderId(LoginHelper.getUserId());
        apply.setTeamMember(userIdStr);
        TeamInfoVO teamInfoVO = new TeamInfoVO();
        teamInfoVO.setBizCompetitionTeamVo(bizCompetitionTeamVo);
        teamInfoVO.setTeamMemberList(sysUserVos);
        apply.setApplyMemberJson(JsonUtils.toJsonString(teamInfoVO));
        apply.setCompetitionCreateId(bizCompetitionInfoVo.getApplyUserId());
        apply.setApplyUserId(LoginHelper.getUserId());
        apply.setDelFlag(DelFlagEnum.NORMAL.getCode());
        return bizCompetitionApplyMapper.insert(apply)>0;
    }

    /**
     * 检查涉密级别是否符合要求
     * @param scopeId
     * @param teamId
     */
    private void checkTeamSecretLevel(Long scopeId, Long teamId) {
        if (scopeId == null || teamId == null) {
            return;
        }
        List<BizCompetitionTeamUserVo> bizCompetitionTeamUserVoList = bizCompetitionTeamUserMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, teamId));
        List<Long> userIdList = bizCompetitionTeamUserVoList.stream().map(BizCompetitionTeamUserVo::getUserId).collect(Collectors.toList());
        List<SysUser> sysUsers = userRepository.selectUserListByIds(userIdList);
        Long minValue = sysUsers.stream().map(SysUser::getSecretLevel).min(Long::compareTo).orElse(null);
        if (scopeId>minValue) {
            throw new RuntimeException("团队成员密级低于赛事要求密级,不能报名");
        }
    }

    /**
     * 检查涉密级别是否符合要求
     * @param scopeId
     * @param userId
     */
    private void checkPersonalSecretLevel(Long scopeId, Long userId) {
        if (scopeId == null || userId == null) {
            return;
        }
        SysUser sysUser = userRepository.selectById(userId);
        Long minValue = sysUser.getSecretLevel();
        if (scopeId>minValue) {
            throw new RuntimeException("密级低于赛事要求密级,不能报名");
        }
    }

    @Override
    public Boolean personalApply(ApiCompetiontionReqBo.PersonalApplyBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.queryById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        Long modelTypeId = bizCompetitionInfoVo.getModelTypeId();
        if (!CompetitionModelTypeEnum.PERSONAL.getCode().equals(modelTypeId)) {
            throw new RuntimeException("非个人赛事");
        }

        this.checkPersonalSecretLevel(bizCompetitionInfoVo.getPublishScopeId(), LoginHelper.getUserId());

        Long status = bizCompetitionInfoVo.getStatus();
        if (!CompetitionLogStatusEnum.REGISTRATION_IN_PROGRESS.getCode().equals(status)) {
            throw new ValidateParamException("非赛事报名时间");
        }

        if (bo.getApplyFileId() == null && bizCompetitionInfoVo.getSubmitCompetitionInformation()==1L) {
            throw new RuntimeException("请上传参赛资料");
        }

        BizCompetitionApply bizCompetitionApply = bizCompetitionApplyMapper.selectOne(new LambdaQueryWrapper<BizCompetitionApply>()
            .eq(BizCompetitionApply::getBizType, CompetitionModelTypeEnum.PERSONAL.getCode())
            .eq(BizCompetitionApply::getCompetitionId, bo.getCompetitionId())
            .eq(BizCompetitionApply::getBizId, LoginHelper.getUserId())
            .orderByDesc(BizCompetitionApply::getId)
            .last("limit 1"));

        if (bizCompetitionApply != null && !bizCompetitionApply.getApprovalStatus().equals(CompetitionApplyApprovalStatusEnum.NOT_PASS.getCode())) {
            throw new RuntimeException("已报名");
        }

        String applyFileName = null;
        String applyFileUrl = null;
        Long applyFileId = bo.getApplyFileId();
        if (applyFileId != null) {
            SysOss sysOss = sysOssService.getOssById(applyFileId);
            if (sysOss == null) {
                throw new RuntimeException("报名资料不存在");
            }
            applyFileName = sysOss.getOriginalName();
            applyFileUrl = sysOss.getUrl();
        }

        SysUser sysUser = userRepository.selectById(LoginHelper.getUserId());
        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);
        BizCompetitionApply apply = new BizCompetitionApply();
        apply.setCompetitionId(bo.getCompetitionId());
        apply.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
        apply.setCompetitionTypeId(bizCompetitionInfoVo.getTypeId());
        apply.setBizType(CompetitionModelTypeEnum.PERSONAL.getCode());
        apply.setBizId(LoginHelper.getUserId());
        apply.setBizName(LoginHelper.getUsername());
        apply.setApplyTime(new Date());
        apply.setCreateBy(LoginHelper.getUsername());
        apply.setCreateTime(new Date());
        apply.setApplyFileId(applyFileId);
        apply.setApplyFileName(applyFileName);
        apply.setApplyFileUrl(applyFileUrl);
        apply.setDelFlag(DelFlagEnum.NORMAL.getCode());
        apply.setApprovalUserId(LoginHelper.getUserId());
        apply.setApprovalStatus(CompetitionApplyApprovalStatusEnum.WAIT.getCode());
        apply.setCompetitionJson(JsonUtils.toJsonString(bizCompetitionInfoVo));
        apply.setApplyMemberJson(JsonUtils.toJsonString(sysUserVo));
        apply.setCompetitionCreateId(bizCompetitionInfoVo.getApplyUserId());
        apply.setApplyUserId(LoginHelper.getUserId());
        return bizCompetitionApplyMapper.insert(apply)>0;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean collect(ApiCompetiontionReqBo.CollectBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.queryById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        LoginUser loginUser = LoginHelper.getLoginUser();

        // 1. 构造收藏记录
        BizCompetitionCollect collect = new BizCompetitionCollect();
        collect.setBizId(bo.getCompetitionId());
        collect.setBizType(CollectTypeEnum.COMPETITION.getCode());
        collect.setUserId(LoginHelper.getUserId());
        collect.setCreateBy(loginUser.getUsername());
        collect.setCreateTime(new Date());
        collect.setDelFlag(DelFlagEnum.NORMAL.getCode());
        collect.setUserId(loginUser.getUserId());
        collect.setBizContentJson(JsonUtils.toJsonString(bizCompetitionInfoVo));

        try {
            // 2. 插入收藏（利用唯一索引保证幂等性）
            bizCompetitionCollectMapper.insert(collect);
        } catch (Exception e) {
            throw new RuntimeException("您已收藏过此赛事");
        }


        ForkJoinPool.commonPool().execute(() -> {
            try {
                BizCompetitionInfo comUpdate = new BizCompetitionInfo();
                comUpdate.setId(bo.getCompetitionId());
                comUpdate.setCollectNum(bizCompetitionInfoVo.getCollectNum() == null ? 1 : bizCompetitionInfoVo.getCollectNum() + 1);
                competitionInfoRepository.updateById(comUpdate);
            } catch (Exception e) {
                log.error("异步更新收藏数量失败", e);
            }
        });
        return true;
    }

    @Override
    public Boolean cancelCollect(ApiCompetiontionReqBo.CancelCollectBo bo) {
       BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getCompetitionId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        int rows = bizCompetitionCollectMapper.delete(
            new LambdaQueryWrapper<BizCompetitionCollect>()
                .eq(BizCompetitionCollect::getId, bo.getId())
                .eq(BizCompetitionCollect::getUserId, LoginHelper.getUserId())
        );

        if (rows == 0) {
            throw new RuntimeException("只能取消自己的收藏或收藏信息不存在");
        }

      /*  return baseMapper.update(null, new LambdaUpdateWrapper<BizEcoCommunity>()
            .setSql("collect_num = IF(collect_num > 0, collect_num - 1, 0)")
            .set(BizEcoCommunity::getUpdateBy, LoginHelper.getUsername())
            .set(BizEcoCommunity::getUpdateTime, new Date())
            .eq(BizEcoCommunity::getId, bo.getId())
        )>0;*/

        ForkJoinPool.commonPool().execute(() -> {
            try {
                BizCompetitionInfo comUpdate = new BizCompetitionInfo();
                comUpdate.setId(bo.getCompetitionId());
                comUpdate.setCollectNum(bizCompetitionInfoVo.getCollectNum() == null ? 0 : bizCompetitionInfoVo.getCollectNum() - 1);
                competitionInfoRepository.updateById(comUpdate);
            } catch (Exception e) {
                // 记录日志或进行其他错误处理
                log.error("异步更新评论数失败", e);
            }
        });
        return rows>0;
    }

    @Override
    public Boolean publish(BizCompetitionInfoPublishBo bo) {

        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        if (CompetitionLogStatusEnum.CANCELED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            throw new RuntimeException("赛事已超过作品提交时间，已取消");
        }


        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(bizCompetitionInfoVo.getApprovalStatus())) {
            throw new RuntimeException("未审批通过赛事不能进行发布");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        competitionInfoRepository.updateById(update);

        LoginUser loginUser = LoginHelper.getLoginUser();
        ForkJoinPool.commonPool().execute(()-> {
            this.addLog(loginUser, new BizCompetitionStatusLog()
                .setCompetitionId(bo.getId())
                .setStatusId(CompetitionLogStatusEnum.WAIT_FOR_REGISTRATION.getCode())
                .setStatusName(CompetitionLogStatusEnum.WAIT_FOR_REGISTRATION.getMsg())
            );
        });
        return true;
    }

    @Override
    public Boolean revoke(BizCompetitionInfoRevokeBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode().equals(approvalStatus)) {
            throw new RuntimeException("非审核中状态，不能进行撤销");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        competitionInfoRepository.updateById(update);
        LoginUser loginUser = LoginHelper.getLoginUser();
        ForkJoinPool.commonPool().execute(()-> {
            this.addLog(loginUser, new BizCompetitionStatusLog()
                .setCompetitionId(bo.getId())
                .setStatusId(CompetitionLogStatusEnum.CANCELED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg())
                .setAuditResult(CompetitionLogStatusEnum.CANCELED.getMsg())
                .setAuditOpinion(bo.getReason())
            );
        });

        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean cancel(BizCompetitionInfoCancelBo bo) {
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(bo.getId());
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }

        Long approvalStatus = bizCompetitionInfoVo.getApprovalStatus();
        if (!CompetitionInfoApprovalStatusEnum.PASS.getCode().equals(approvalStatus)) {
            throw new RuntimeException("非审核通过状态，不能进行取消");
        }

        BizCompetitionInfo update = new BizCompetitionInfo();
        update.setId(bo.getId());
        update.setStatus(CompetitionStatusEnum.CANCELED.getCode());
        update.setUpdateBy(LoginHelper.getUsername());
        update.setUpdateTime(new Date());
        competitionInfoRepository.updateById(update);
        LoginUser loginUser = LoginHelper.getLoginUser();
        ForkJoinPool.commonPool().execute(()-> {
            this.addLog(loginUser,new BizCompetitionStatusLog()
                .setCompetitionId(bo.getId())
                .setStatusId(CompetitionLogStatusEnum.CANCELED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CANCELED.getMsg())
                .setAuditResult(CompetitionLogStatusEnum.CANCELED.getMsg())
                .setAuditOpinion(bo.getReason())
            );
        });
        return true;
    }

    @Override
    public Boolean view(Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionInfoRepository.selectVoById(id);
        if (bizCompetitionInfoVo == null) {
            log.error("赛事 {} 信息不存在", id);
            return true;
        }

        ForkJoinPool.commonPool().execute(()-> {
            BizCompetitionInfo update = new BizCompetitionInfo();
            update.setId(id);
            update.setViewNum(bizCompetitionInfoVo.getViewNum() + 1);
            competitionInfoRepository.updateById(update);
        });
        return true;
    }

    @Override
    public Long reSubmit(BizCompetitionInfoReSubmitBo bo) {
        BizCompetitionInfo add = BeanUtil.toBean(bo, BizCompetitionInfo.class);
        validEntityBeforeSave(add);
        add.setCreateBy(LoginHelper.getUsername());
        add.setApplyUserId(LoginHelper.getUserId());
        add.setCreateTime(new Date());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setApprovalStatus(CompetitionInfoApprovalStatusEnum.WAIT_FOR_APPROVAL.getCode()); // 待审核
        add.setStatus(CompetitionStatusEnum.APPROVAL_ING.getCode()); // 审核中
        add.setViewNum(0L);
        add.setCollectNum(0L);

        // 校验时间
        this.checkCompetitionTime(add);

        List<DataOssVO> dataOssList = bo.getDataOssList();
        if (CollectionUtil.isNotEmpty(dataOssList)) {
            DataOssVO dataOssVO = dataOssList.get(0);
            add.setDataOssName(dataOssVO.getName());
            add.setDataOssId(dataOssVO.getOssId());
        }


        boolean flag = competitionInfoRepository.insert(add) > 0;
        if (flag) {

            // 复制标准集和数据集
            Long competitionId = bo.getCompetitionId();
            List<BizCompetitionDatasetInfo> datasetInfoList= datasetInfoService.queryRelateList(competitionId, CompetitionDataSetTypeEnum.DATASET);
            List<BizCompetitionDatasetInfo> standardInfoList= datasetInfoService.queryRelateList(competitionId, CompetitionDataSetTypeEnum.STANDARD);
           /* List<BizCompetitionDatasetInfo> datasetInfoList= datasetInfoService.queryRelateList(competitionId, CompetitionDataSetTypeEnum.DATASET)
                            .eq(BizCompetitionDatasetInfo::getDataType, CompetitionDataSetTypeEnum.DATASET)
                            .eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId));
            List<BizCompetitionDatasetInfo> standardsetInfoList = datasetInfoMapper.selectList(new LambdaQueryWrapper<BizCompetitionDatasetInfo>()
                .eq(BizCompetitionDatasetInfo::getDataType, CompetitionDataSetTypeEnum.STANDARD)
                .eq(BizCompetitionDatasetInfo::getCompetitionId, competitionId));*/
            for (BizCompetitionDatasetInfo item : datasetInfoList) {
                item.setId(null);
                item.setBizId(add.getId());
                datasetInfoService.insert(item);
            }
            for (BizCompetitionDatasetInfo item : standardInfoList) {
                item.setId(null);
                item.setBizId(add.getId());
                datasetInfoService.insert(item);
            }

            Long id = add.getId();
            LoginUser loginUser = LoginHelper.getLoginUser();
            // 维护赛事状态
            this.addLog(loginUser,new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.CREATED.getCode())
                .setStatusName(CompetitionLogStatusEnum.CREATED.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

            this.addLog(loginUser,new BizCompetitionStatusLog()
                .setCompetitionId(id)
                .setStatusId(CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .setStatusName(CompetitionLogStatusEnum.APPROVAL_ING.getMsg())
                .setAuditResult(CompetitionApplyApprovalStatusEnum.WAIT.getMsg())
            );

        }
        return add.getId();
    }

    @Override
    public BizCompetitionInfoApprovalDetailVo getApprovalDetailById(Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = this.queryById(id);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("数据不存在！");
        }
        BizCompetitionInfoApprovalDetailVo detailVo = new BizCompetitionInfoApprovalDetailVo();
        BeanUtil.copyProperties(bizCompetitionInfoVo,detailVo);
        Long applyUserId = detailVo.getApplyUserId();
        SysUser sysUser = userRepository.selectById(applyUserId);
        BizSysUserVo sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);

        String needJson = bizCompetitionInfoVo.getNeedJson();
        if (!StringUtils.isBlank(needJson)) {
            BizRelateNeedVo bizRelateNeedVo = JsonUtils.parseObject(needJson, BizRelateNeedVo.class);
            detailVo.setBizRelateNeedVo(bizRelateNeedVo);
        }
        detailVo.setSysUser(sysUserVo);
        return detailVo;
    }


    @Override
    public Boolean publishTeamResult(Long competitionId,List<CompetitionTeamResultBo> list) {
        // 删除旧的结果
        List<BizCompetitionResultVo> bizCompetitionTeamResultVos = bizCompetitionResultMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionResult>()
                            .eq(BizCompetitionResult::getCompetitionId, competitionId).eq(BizCompetitionResult::getBizType, CompetitionBizTypeEnum.TEAM.getCode()));
        if (CollectionUtil.isNotEmpty(bizCompetitionTeamResultVos)) {
            List<Long> resultIdList = bizCompetitionTeamResultVos.stream().map(BizCompetitionResultVo::getId).collect(Collectors.toList());
            bizCompetitionResultMapper.deleteBatchIds(resultIdList);
        }

        List<BizCompetitionResult> resultList = new ArrayList<>();
        for (CompetitionTeamResultBo resultBo : list) {
            BizCompetitionResult result = new BizCompetitionResult();
            BeanUtil.copyProperties(resultBo, result);
            result.setId(null);
            result.setCreateBy(LoginHelper.getUsername());
            result.setCreateTime(new Date());
            result.setTopScore(resultBo.getScore());
            result.setDelFlag(DelFlagEnum.NORMAL.getCode());
            result.setModelId(resultBo.getId());
            result.setBizType(CompetitionBizTypeEnum.TEAM.getCode());
            result.setBizName(resultBo.getTeamName());
            result.setBizId(resultBo.getTeamId());
            resultList.add(result);
        }
        return bizCompetitionResultMapper.insertBatch(resultList);
    }

    @Override
    public Boolean publishPersonalScore(Long competitionId,List<CompetitionPersonalResultBo> list) {
        // 删除旧的结果
        List<BizCompetitionResultVo> bizCompetitionTeamResultVos = bizCompetitionResultMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionResult>()
            .eq(BizCompetitionResult::getCompetitionId, competitionId)
            .eq(BizCompetitionResult::getBizType, CompetitionBizTypeEnum.PERSONAL.getCode()));
        if (CollectionUtil.isNotEmpty(bizCompetitionTeamResultVos)) {
            List<Long> resultIdList = bizCompetitionTeamResultVos.stream().map(BizCompetitionResultVo::getId).collect(Collectors.toList());
            bizCompetitionResultMapper.deleteBatchIds(resultIdList);
        }

        List<BizCompetitionResult> resultList = new ArrayList<>();
        for (CompetitionPersonalResultBo resultBo : list) {
            BizCompetitionResult result = new BizCompetitionResult();
            BeanUtil.copyProperties(resultBo, result);
            result.setId(null);
            result.setCreateBy(LoginHelper.getUsername());
            result.setCreateTime(new Date());
            result.setTopScore(resultBo.getScore());
            result.setDelFlag(DelFlagEnum.NORMAL.getCode());
            result.setModelId(resultBo.getId());
            result.setBizType(CompetitionBizTypeEnum.PERSONAL.getCode());
            result.setBizName(resultBo.getUserName());
            result.setBizId(resultBo.getUserId());
            resultList.add(result);
        }
        return bizCompetitionResultMapper.insertBatch(resultList);
    }

    @Override
    public BizCompetitionInfoVo getApprovalPassDetail(Long id) {
        return this.queryById(id);
    }

    @Override
    public BizCompetitionInfoVo getApprovalRejectDetail(Long id) {
        return this.queryById(id);
    }

    @Override
    public List<CompetitionInfoNameVo> getNameList(String competitionName) {
        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getStatus, Arrays.asList(
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.REGISTRATION_ENDED.getCode(),
                CompetitionStatusEnum.RESULT_PUBLISHED.getCode(),
                CompetitionStatusEnum.FINISH.getCode(),
                CompetitionStatusEnum.CANCELED.getCode(),
                CompetitionStatusEnum.INVALID.getCode()
                ))
            .eq(BizCompetitionInfo::getApplyUserId, LoginHelper.getUserId())
            .like(StringUtils.isNotBlank(competitionName),BizCompetitionInfo::getCompetitionName, competitionName)
            .select(BizCompetitionInfo::getId,BizCompetitionInfo::getCompetitionName);
        List<BizCompetitionInfoVo> bizCompetitionInfoVos = competitionInfoRepository.selectVoList(lqw);
        return bizCompetitionInfoVos.stream().map(vo -> new CompetitionInfoNameVo()
            .setId(vo.getId())
            .setCompetitionName(vo.getCompetitionName())
        ).collect(Collectors.toList());
    }

    @Override
    public List<CompetitionInfoNameVo> getNameListForDataSet(String competitionName) {

        /**
         * 1、 数据集：  “审核中”、“审核通过”、“即将报名”
         * 2、 标准集： “审核中”、“审核通过”、“即将报名”、“正在报名”
         */
        LambdaQueryWrapper<BizCompetitionInfo> lqw = new LambdaQueryWrapper<BizCompetitionInfo>()
            .in(BizCompetitionInfo::getStatus, Arrays.asList(CompetitionStatusEnum.APPROVAL_ING.getCode(),
                CompetitionStatusEnum.PASS.getCode(),
                CompetitionStatusEnum.REGISTRATION_IN_PROGRESS.getCode(),
                CompetitionStatusEnum.WAIT_FOR_REGISTRATION.getCode()
            ))
            .eq(BizCompetitionInfo::getApplyUserId, LoginHelper.getUserId())
            .like(StringUtils.isNotBlank(competitionName),BizCompetitionInfo::getCompetitionName, competitionName)
            .select(BizCompetitionInfo::getId,BizCompetitionInfo::getCompetitionName);
        List<BizCompetitionInfoVo> bizCompetitionInfoVos = competitionInfoRepository.selectVoList(lqw);
        return bizCompetitionInfoVos.stream().map(vo -> new CompetitionInfoNameVo()
            .setId(vo.getId())
            .setCompetitionName(vo.getCompetitionName())
        ).collect(Collectors.toList());
    }

    private void addLog(LoginUser loginUser, BizCompetitionStatusLog competitionStatusLog) {
        String userName = null;
        Long userId = null;
        if (loginUser != null) {
            userName = loginUser.getNickName();
            userId = loginUser.getUserId();
        } else {
            userName = LoginHelper.getNickName();
            userId = LoginHelper.getUserId();
        }
        competitionStatusLog.setCreateBy(loginUser.getNickName());
        competitionStatusLog.setCreateTime(new Date());
        if (!CompetitionLogStatusEnum.APPROVAL_ING.getCode().equals(competitionStatusLog.getStatusId())) {
            competitionStatusLog.setOperateTime(new Date());
            competitionStatusLog.setOperateUserId(userId);
            competitionStatusLog.setOperateUserName(userName);
        }
        competitionStatusLog.setDelFlag(DelFlagEnum.NORMAL.getCode());
        competitionStatusLogMapper.insert(competitionStatusLog);

        // 当审批通过时，将审批中的状态修改为已删除
        if (CompetitionLogStatusEnum.PASS.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.NOT_PASS.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.INVALID.getCode().equals(competitionStatusLog.getStatusId())
            || CompetitionLogStatusEnum.CANCELED.getCode().equals(competitionStatusLog.getStatusId())
        ) {
            LambdaUpdateWrapper<BizCompetitionStatusLog> updateWrapper = new LambdaUpdateWrapper<BizCompetitionStatusLog>()
                .set(BizCompetitionStatusLog::getDelFlag, DelFlagEnum.DELETED.getCode())
                .eq(BizCompetitionStatusLog::getCompetitionId, competitionStatusLog.getCompetitionId())
                .eq(BizCompetitionStatusLog::getStatusId, CompetitionLogStatusEnum.APPROVAL_ING.getCode())
                .eq(BizCompetitionStatusLog::getDelFlag, DelFlagEnum.NORMAL.getCode());
            competitionStatusLogMapper.update(null, updateWrapper);
        }
    }
}
