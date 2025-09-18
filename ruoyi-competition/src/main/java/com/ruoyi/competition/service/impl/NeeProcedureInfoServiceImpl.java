package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.config.milvus.MilvusDemandClient;
import com.ruoyi.competition.constant.DemandUpdateType;
import com.ruoyi.competition.domain.*;
import com.ruoyi.competition.domain.bo.NeeDemandDeveloperInfoBo;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.domain.vo.NeeDemandQuantityVo;
import com.ruoyi.competition.domain.vo.NeeDemandStatisticsVo;
import com.ruoyi.competition.enums.*;
import com.ruoyi.competition.mapper.*;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import com.ruoyi.competition.service.INeeProcedureInfoService;
import com.ruoyi.system.domain.vo.SysOssVo;
import com.ruoyi.system.repository.SysUserRepository;
import com.ruoyi.system.service.ISysOssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * 需求流程审批Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class NeeProcedureInfoServiceImpl implements INeeProcedureInfoService {

    private final NeeProcedureInfoMapper baseMapper;
    private final NeeStateTracingMapper stateTracingMapper;
    private final IBizEcoCommunityService IBizEcoCommunityService;
    private final BizCompetitionInfoMapper bizCompetitionInfoMapper;
    private final BizCompetitionApplyMapper bizCompetitionApplyMapper;
    private final BizCompetitionModelMapper bizCompetitionModelMapper;
    private final ISysOssService sysOssService;
    private final MilvusDemandClient milvusClient;
    private final NeeDataSetMapper neeDataSetMapper;
    private final NeeSelectionModelInofMapper neeSelectionModelInofMapper;
    private final NeeDemandDeveloperInfoMapper neeDemandDeveloperInfoMapper;
    private final SysUserRepository userRepository;

    /**
     * 查询需求流程审批详情
     */
    @Override
    public NeeProcedureInfoVo queryById(Long id){
        NeeProcedureInfoVo neeProcedureInfoVo = this.getDetailsMsg(id);
        //原始需求、整合需求相互关联数据
        String integreteDemandId = neeProcedureInfoVo.getIntegreteDemandId();
        if(StringUtils.isNotBlank(integreteDemandId)){//原始需求id集合
            List<Long> result = Arrays.stream(integreteDemandId.split(","))
                .map(Long::parseLong)  // 将每个字符串转换为 Long
                .collect(Collectors.toList());
            List<NeeProcedureInfoVo> neeProcedureInfoVoList = new ArrayList<>();
            result.forEach(item -> {
                neeProcedureInfoVoList.add(this.getDetailsMsg(item));
            });
            if(!neeProcedureInfoVoList.isEmpty()){
                neeProcedureInfoVo.setNeeProcedureInfoVoList(neeProcedureInfoVoList);
            }
        }
        return neeProcedureInfoVo;
    }
    /**
     * 获取详情数据
     * */
    public NeeProcedureInfoVo getDetailsMsg(Long id){
        //需求详情数据查询
        NeeProcedureInfoVo neeProcedureInfoVo = baseMapper.selectVoById(id);
        //查询关联的流程审批信息
        List<NeeStateTracing> stateList = stateTracingMapper.selectList(new LambdaQueryWrapper<NeeStateTracing>()
            .eq(NeeStateTracing::getDemandId, id));
//            .eq(NeeStateTracing::getUserId , LoginHelper.getUserId()));
        if(!stateList.isEmpty()){
            neeProcedureInfoVo.setListStateTracing(stateList);
        }

        //查询关联的遴选模型数据
        List<NeeSelectionModelInof> selectModelsList = neeSelectionModelInofMapper.selectList(new LambdaQueryWrapper<NeeSelectionModelInof>()
            .eq(NeeSelectionModelInof::getDemandId, id));
        if(selectModelsList != null){
            neeProcedureInfoVo.setListNeeSelectionModelInfoVo(selectModelsList);
        }

        //查询关联的需求互动信息
        TableDataInfo<ApiCommunityTreeVo> treeList = IBizEcoCommunityService.demandTreeList(id);
        if(treeList != null){
            neeProcedureInfoVo.setListApiCommunityTreeVo(treeList);
        }

        //需求开发开发人员信息
        List<NeeDemandDeveloperInfo> neeDemandDeveloperInfoList = neeDemandDeveloperInfoMapper.selectList(new LambdaQueryWrapper<NeeDemandDeveloperInfo>()
            .eq(NeeDemandDeveloperInfo::getDemandId, id)
        );
        if(treeList != null){
            neeProcedureInfoVo.setNeeDemandDeveloperInfoList(neeDemandDeveloperInfoList);
        }

        //赛事需求
        List<BizCompetitionInfoVo> listBizCompetitionInfo = bizCompetitionInfoMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionInfo>()
            .eq(BizCompetitionInfo::getNeedId, id)
            .eq(BizCompetitionInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(!listBizCompetitionInfo.isEmpty()){
            Long matchId = listBizCompetitionInfo.get(0).getId();//赛事id
            //赛事需求详情数据---参赛人员信息
            List<BizCompetitionApplyVo> listBizCompetitionApply = bizCompetitionApplyMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionApply>()
                .eq(BizCompetitionApply::getCompetitionId, matchId)
                .eq(BizCompetitionApply::getApprovalStatus, CompetitionApplyApprovalStatusEnum.PASS.getCode())
                .eq(BizCompetitionApply::getDelFlag, DelFlagEnum.NORMAL.getCode())
            );
            if(!listBizCompetitionApply.isEmpty()){
                neeProcedureInfoVo.setListBizCompetitionApply(listBizCompetitionApply);
            }
            //赛事需求详情数据---参赛模型信息
            List<BizCompetitionModelVo> listBizCompetitionModel = bizCompetitionModelMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionModel>()
                .eq(BizCompetitionModel::getCompetitionId, matchId)
                .eq(BizCompetitionModel::getDelFlag, DelFlagEnum.NORMAL.getCode())
            );
            if(!listBizCompetitionModel.isEmpty()){
                neeProcedureInfoVo.setListBizCompetitionModel(listBizCompetitionModel);
            }
        }

        return neeProcedureInfoVo;
    }

    /**
     * 查询需求列表（分页）
     */
    @Override
    public TableDataInfo<NeeProcedureInfoVo> queryPageList(NeeProcedureInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        lqw.orderByDesc(NeeProcedureInfo::getCreateTime);
        Page<NeeProcedureInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 需求提报（全部--按热度排序）
     */
    @Override
    public TableDataInfo<NeeProcedureInfoVo> allDemandList(NeeProcedureInfoBo bo, PageQuery pageQuery) {
        //查评论数前三
        LambdaQueryWrapper<NeeProcedureInfo> top3Wrapper = new LambdaQueryWrapper<>();
        top3Wrapper.gt(NeeProcedureInfo::getCommentNum, 0L)
            .orderByDesc(NeeProcedureInfo::getCommentNum)
            .orderByDesc(NeeProcedureInfo::getCreateTime)
            .last("LIMIT 3");
        List<NeeProcedureInfoVo> top3List = baseMapper.selectVoList(top3Wrapper);
        // 提取前三的 ID
        List<Long> top3Ids = top3List.stream()
            .map(NeeProcedureInfoVo::getId)
            .collect(Collectors.toList());
        // 查剩余的按时间排序
        LambdaQueryWrapper<NeeProcedureInfo> restWrapper = new LambdaQueryWrapper<>();
        if (!top3Ids.isEmpty()) {
            restWrapper.notIn(NeeProcedureInfo::getId, top3Ids);
        }
        restWrapper.orderByDesc(NeeProcedureInfo::getCreateTime);
        List<NeeProcedureInfoVo> otherList = baseMapper.selectVoList(restWrapper);

        //拼接结果
        List<NeeProcedureInfoVo> result = new ArrayList<>();
        result.addAll(top3List);
        result.addAll(otherList);
        return TableDataInfo.build(result);
    }

    /**
     * 需求整合下发列表
     */
    @Override
    public List<NeeProcedureInfoVo> demandIntegrationList(NeeProcedureInfoBo bo) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        lqw.orderByDesc(NeeProcedureInfo::getCreateTime);
        List<NeeProcedureInfoVo> npiList = baseMapper.selectVoList(lqw);
        List<NeeProcedureInfoVo> finalyList = new ArrayList<>();
        //赛事需求逻辑单独处理
        if(bo.getProcessingState() == 0L){//未处理
            for (NeeProcedureInfoVo neeProcedureInfoVo : npiList) {
                if("ss".equals(neeProcedureInfoVo.getDemandType()) && NeedStatusEnum.WAIT_ISSUE.getCode().equals(neeProcedureInfoVo.getDemandCheckState())){//赛事需求 待下发
                    continue;
                }
                finalyList.add(neeProcedureInfoVo);
            }
        }
        if(bo.getProcessingState() == 1L){//已处理
            List<NeeProcedureInfoVo> waitIssuList = baseMapper.selectVoList(new LambdaQueryWrapper<NeeProcedureInfo>()
                    .eq(NeeProcedureInfo::getDemandType, "ss")
                .eq(NeeProcedureInfo::getDemandCheckState, NeedStatusEnum.WAIT_ISSUE.getCode()));
            finalyList.addAll(npiList);
            finalyList.addAll(waitIssuList);
        }
        return finalyList;
    }

    /**
     * 需求任务管理列表
     */
    @Override
    public List<NeeProcedureInfoVo> demandTaskList(NeeProcedureInfoBo bo) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        lqw.orderByDesc(NeeProcedureInfo::getCreateTime);
        List<NeeProcedureInfoVo> npiList = baseMapper.selectVoList(lqw);
        List<NeeProcedureInfoVo> finalyList = new ArrayList<>();
        //过滤调非当前开发人员的需求数据
        for (NeeProcedureInfoVo neeProcedureInfoVo : npiList) {
            Long demandId = neeProcedureInfoVo.getId();
            List<NeeDemandDeveloperInfo> neeDemandDeveloperInfo = neeDemandDeveloperInfoMapper.selectList(new LambdaQueryWrapper<NeeDemandDeveloperInfo>()
                .eq(NeeDemandDeveloperInfo::getDemandId, demandId)
                .eq(NeeDemandDeveloperInfo::getDevelopId, LoginHelper.getUserId())
            );
            if (!neeDemandDeveloperInfo.isEmpty()){
                finalyList.add(neeProcedureInfoVo);
            }
        }
        return finalyList;
    }

    /**
     * 获取整合需求流程状态
     * */
    @Override
    public Long getIntegrateDemandState(List<Long> ids){
        //被整合需求跟整合需求的关系是一对一的。
        NeeProcedureInfoVo npivo = baseMapper.selectVoById(ids.get(0));
        if(npivo == null){
            throw new RuntimeException("未查询到对应的整合需求信息。");
        }
        return npivo.getDemandCheckState();
    }

    /**
     * 查询需求列表
     */
    @Override
    public List<NeeProcedureInfoVo> queryList(NeeProcedureInfoBo bo) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    /**
     * 需求整合查询需求列表
     */
    @Override
    public List<NeeProcedureInfoVo> integrateDemandList(NeeProcedureInfoBo bo) {

        String demandDescribeText = bo.getDemandDescribeText();
        if (StringUtils.isBlank(demandDescribeText)) {
            throw new ValidateParamException("需求描述文本不能为空");
        }
        try{
            LambdaQueryWrapper<NeeProcedureInfo> lqw = buildQueryWrapper(bo);
            List<NeeProcedureInfoVo> npivList = baseMapper.selectVoList(lqw);
            if(!npivList.isEmpty()){
                int topKey = npivList.size();
                List<Long> idList = npivList.stream()
                    .map(NeeProcedureInfoVo::getId)
                    .collect(Collectors.toList());
                //向量数据集合
                List<MilvusOptrateVo> moList = milvusClient.search(idList, bo.getDemandDescribeText(), topKey);
                Map<Long, MilvusOptrateVo> moMap = moList.stream()
                    .collect(Collectors.toMap(MilvusOptrateVo::getDemand_id, mo -> mo));
                npivList.forEach(npiv -> {
                    MilvusOptrateVo mo = moMap.get(npiv.getId()); // 使用 Map 快速查找
                    if (mo != null && mo.getSimilarity() != null) {
                        npiv.setSimilarity(String.format("%.2f%%", mo.getSimilarity() * 100));
                    }
                });
                //倒序排列
                npivList.sort((o1, o2) -> {
                    float similarity1 = parsePercentage(o1.getSimilarity());
                    float similarity2 = parsePercentage(o2.getSimilarity());
                    return Float.compare(similarity2, similarity1);
                });
                return npivList;
            }
            return npivList;
        }catch(Exception e){
            throw new RuntimeException("获取需求列表数据异常，" + e);
        }
    }

    //将百分比字符串转换为 float
    private static float parsePercentage(String similarity) {
        if (similarity == null || similarity.isEmpty()) {
            return 0f;
        }
        try {
            return Float.parseFloat(similarity.replace("%", "")) / 100.0f;
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private LambdaQueryWrapper<NeeProcedureInfo> buildQueryWrapper(NeeProcedureInfoBo bo) {
        LambdaQueryWrapper<NeeProcedureInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, NeeProcedureInfo::getUserId, bo.getUserId());
        lqw.eq(bo.getIterateModelId() != null, NeeProcedureInfo::getIterateModelId, bo.getIterateModelId());
        lqw.eq(bo.getDemandIterateId() != null, NeeProcedureInfo::getDemandIterateId, bo.getDemandIterateId());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandType()), NeeProcedureInfo::getDemandType, bo.getDemandType());
        lqw.eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeProcedureInfo::getBelongingField, bo.getBelongingField());
        lqw.eq(StringUtils.isNotBlank(bo.getTaskScene()), NeeProcedureInfo::getTaskScene, bo.getTaskScene());
        lqw.eq(StringUtils.isNotBlank(bo.getTaskDirection()), NeeProcedureInfo::getTaskDirection, bo.getTaskDirection());
        lqw.like(StringUtils.isNotBlank(bo.getDemandName()), NeeProcedureInfo::getDemandName, bo.getDemandName());
        lqw.eq(StringUtils.isNotBlank(bo.getTechniqueClass()), NeeProcedureInfo::getTechniqueClass, bo.getTechniqueClass());
        lqw.eq(StringUtils.isNotBlank(bo.getReleaseScope()), NeeProcedureInfo::getReleaseScope, bo.getReleaseScope());
        if(StringUtils.isNotBlank(bo.getKeyWords())){
            String[] keywordArray = bo.getKeyWords().split("[,\\s]+");
            lqw.and(wrapper -> {
                for (String keyword : keywordArray) {
                    if (StringUtils.isNotBlank(keyword)) {
                        wrapper.or().like(NeeProcedureInfo::getKeyWords, keyword.trim());
                    }
                }
            });
        }
//        lqw.eq(StringUtils.isNotBlank(bo.getKeyWords()), NeeProcedureInfo::getKeyWords, bo.getKeyWords());
        lqw.eq(bo.getDeadline() != null, NeeProcedureInfo::getDeadline, bo.getDeadline());
        lqw.eq(bo.getDemandFileId() != null, NeeProcedureInfo::getDemandFileId, bo.getDemandFileId());
        lqw.eq(bo.getDataSetId() != null, NeeProcedureInfo::getDataSetId, bo.getDataSetId());
        lqw.in(bo.getDemandCheckState() != null, NeeProcedureInfo::getDemandCheckState, bo.getDemandCheckState());
        if(bo.getStartTime() != null && bo.getEndTime() != null){
            lqw.between(NeeProcedureInfo::getCreateTime , bo.getStartTime() , bo.getEndTime());
        }
        return lqw;
    }

    /**
     * 新增需求流程审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long insertByBo(NeeProcedureInfoBo bo) {
        NeeProcedureInfo add = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        validEntityBeforeSave(add);
        //获取登录人员信息
        BizSysUserVo userData= this.getUserData(LoginHelper.getUserId());
        add.setDemandCheckState(NeedStatusEnum.WAIT_FEEDBACK.getCode())
            .setIntegrateState(NeedIntegarteState.NON_INTEGRATED.getCode())//初始状态：非整合需求
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setDemandUnit(userData.getWorkPlace())
            .setDemandDept(userData.getDeptName())
            .setCommentNum(0L)
            .setUserId(LoginHelper.getUserId())
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        if("ss".equals(add.getDemandType())) {//赛事需求
            add.setDatasetOssVersion(1L)//初始数据集版本
            .setStandardOssVersion(1L);//初始标准集版本
        }else{
            add.setDatasetOssVersion(1L);//初始数据集版本
        }
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            //异步入库描述向量数据
            this.addMilvusOptrate(add);
            //同步状态追踪数据
            this.syncStateTracing(add, "", NeedLogStatusEnum.ALREADY_CREATE.getCode());//已创建
            //数据集信息入库
            if("ss".equals(add.getDemandType())){//赛事需求
                this.insertDataSetData(add.getId(), add.getDataSetId(), CompetitionDataSetTypeEnum.DEMANDDATASET.getCode());
                this.insertDataSetData(add.getId(), add.getStandardSetId(), CompetitionDataSetTypeEnum.DEMANDSTANDARD.getCode());
            }else{
                this.insertDataSetData(add.getId(), add.getDataSetId(), CompetitionDataSetTypeEnum.DEMANDDATASET.getCode());
            }

        }
        return flag?add.getId():null;
    }

    private BizSysUserVo getUserData(Long userId){
        SysUser sysUser = userRepository.selectById(userId);
        BizSysUserVo sysUserVo = new BizSysUserVo();
        if (sysUser!=null) {
            sysUserVo = BeanUtil.copyProperties(sysUser, BizSysUserVo.class);
        }
        return sysUserVo;
    }

    /**
     * 数据集信息入库
     */
    private void insertDataSetData(Long demandId, Long ossId, Long datesetType) {
        SysOssVo sysOssVo = sysOssService.getById(ossId);
        if (sysOssVo == null) {
            throw new RuntimeException("文件信息不存在");
        }
        String fileType = StandardsetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix());
        if (fileType == null) {
            throw new RuntimeException("文件类型不符合要求");
        }
        NeeDataSet neeDataSet = new NeeDataSet()
            .setDemandId(demandId)
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setFileName(sysOssVo.getOriginalName())
            .setFileType(DatasetFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix()))
            .setUploadTime(new Date())
            .setVersion(1L)
            .setFileClass(datesetType)
            .setUseFlag(CommonYesOrNoEnum.YES.getCode())
            .setOssId(ossId)
            .setOssUrl(sysOssVo.getUrl())
            .setUserId(LoginHelper.getUserId());
        neeDataSet.setCreateBy(LoginHelper.getUsername());
        neeDataSet.setCreateTime(new Date());
        neeDataSetMapper.insert(neeDataSet);
    }

    /**
     * 异步存储描述向量数据
     */
    public void addMilvusOptrate(NeeProcedureInfo add) {
        // 异步处理描述向量数据
        ForkJoinPool.commonPool().submit(() -> {
            try {
                if(StringUtils.isNotBlank(add.getDemandDescribeText())){
                    milvusClient.insertMilvus(new MilvusOptrate()
                        .setDemand_id(add.getId())
                        .setTitle(add.getDemandName())
                        .setDescription(add.getDemandDescribeText()));
                }else{
                    log.info("该需求无需求描述信息，不生成描述向量。需求id: {}", add.getId());
                }
            } catch (Exception e) {
                log.error("异步保存描述向量数据失败。", e);
            }
        });
    }

    /**
     * 需求整合+模型遴选（模型反馈  需求提审）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean demandIntegration(NeeProcedureInfoBo bo) {
        boolean flag;
        //需求id
        Long demandId = null;
        if(bo.getId() == null){//需求整合
            demandId = this.insertByBo(bo);//新增整合需求
            if(demandId != null){//新增需求整合后的 新需求
                List<Long> originalDemandIds = bo.getOriginalDemandIds();
                if(!originalDemandIds.isEmpty()){
                    if(originalDemandIds.size() < 2){
                        throw new RuntimeException("整合的需求数量需>=2,请重新选择。");
                    }
                    String result = originalDemandIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    //新需求 关联 原始需求
                    NeeProcedureInfo update = baseMapper.selectById(demandId)
                        .setIntegreteDemandId(result)//原始需求id集合
                        .setIntegrateState(NeedIntegarteState.INTEGRATION.getCode());//整合需求
                    baseMapper.updateById(update);
                    Long integrateDemandId = demandId;
                    originalDemandIds.forEach(item ->{
                        //并将原始需求状态改成“已取消”
                        NeeProcedureInfo npi = baseMapper.selectById(item);
                        NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
                        BeanUtils.copyProperties(npi, neeProcedureInfoBo);
                        neeProcedureInfoBo.setIntegreteDemandId(String.valueOf(integrateDemandId));//关联整合需求id
                        neeProcedureInfoBo.setIntegrateState(NeedIntegarteState.INTEGRATED.getCode());//被整合需求
                        updateByBo(neeProcedureInfoBo , DemandUpdateType.CANCEL_NEED);//已取消
                    });
                }else{
                    log.info("未关联任何原始需求,整合需求id: {}", demandId);
                }
            }else{
                throw new RuntimeException("新增整合需求异常，请联系管理员。");
            }
        }else{//非需求整合
            //获取原始需求id
            demandId = bo.getId();
        }
        //模型遴选
        List<NeeSelectionModelInofBo> choseModelsbo = bo.getChoseModels();
        if(!choseModelsbo.isEmpty()) {//模型反馈
            //关联遴选模型
            List<NeeSelectionModelInof> choseModels = new ArrayList<>();
            Long finalDemandId = demandId;
            choseModelsbo.forEach(item -> {
                NeeSelectionModelInof neeSelectionModelInof = new NeeSelectionModelInof();
                BeanUtils.copyProperties(item, neeSelectionModelInof);
                neeSelectionModelInof.setDemandId(finalDemandId);//模型关联需求
                neeSelectionModelInof.setDelFlag(DelFlagEnum.NORMAL.getCode());
                neeSelectionModelInof.setCreateBy(LoginHelper.getUsername());
                neeSelectionModelInof.setCreateTime(new Date());
                choseModels.add(neeSelectionModelInof);
            });
            neeSelectionModelInofMapper.insertBatch(choseModels);

            NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
            NeeProcedureInfo npi = baseMapper.selectById(demandId);
            if(npi == null){
                throw new RuntimeException("需求信息不存在。");
            }
            BeanUtils.copyProperties(npi, neeProcedureInfoBo);
            neeProcedureInfoBo.setDemandOpinion(bo.getDemandOpinion());//意见
            neeProcedureInfoBo.setApprovalStatus(CompetitionInfoApprovalStatusEnum.PASS.getCode());//通过
            flag = updateByBo(neeProcedureInfoBo , DemandUpdateType.WAIT_CONFIRM);//模型反馈
            log.info("模型遴选完成，需求id: {}", demandId);
        }else{//需求提审
            NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
            NeeProcedureInfo npi = baseMapper.selectById(demandId);
            if(npi == null){
                throw new RuntimeException("需求信息不存在。");
            }
            BeanUtils.copyProperties(npi, neeProcedureInfoBo);
            neeProcedureInfoBo.setDemandOpinion(bo.getDemandOpinion());//意见
            neeProcedureInfoBo.setApprovalStatus(CompetitionInfoApprovalStatusEnum.PASS.getCode());//通过
            flag = updateByBo(neeProcedureInfoBo , DemandUpdateType.WAIT_APPROVE);//需求提审
            log.info("需求提审完成。需求id: {}", demandId);
        }
        return flag;
    }

    /**
     * 需求下发
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean demandDistribution(NeeProcedureInfoBo bo){
        Boolean flag;
        Long demandId = bo.getId();
        List<NeeDemandDeveloperInfoBo> neeDemandDeveloperInfoBoList = bo.getChoseDevelopers();
        if(neeDemandDeveloperInfoBoList.isEmpty()){
            throw new RuntimeException("需求开发者信息为空，请重新选择。");
        }
        //开发者信息入库
        List<NeeDemandDeveloperInfo> neeDemandDeveloperInfoList = new ArrayList<>();
        neeDemandDeveloperInfoBoList.forEach(item -> {
            NeeDemandDeveloperInfo ndi = new NeeDemandDeveloperInfo();
            BeanUtils.copyProperties(item, ndi);
            ndi.setDemandId(demandId);
            ndi.setDelFlag(DelFlagEnum.NORMAL.getCode());
            ndi.setCreateBy(LoginHelper.getUsername());
            ndi.setCreateTime(new Date());
            neeDemandDeveloperInfoList.add(ndi);
        });
        neeDemandDeveloperInfoMapper.insertBatch(neeDemandDeveloperInfoList);
        //修改需求流程状态，并记录状态追踪数据
        NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
        NeeProcedureInfo npi = baseMapper.selectById(demandId);
        if(npi == null){
            throw new RuntimeException("需求信息不存在。");
        }
        BeanUtils.copyProperties(npi, neeProcedureInfoBo);
        neeProcedureInfoBo.setDemandOpinion(bo.getDemandOpinion());//意见
        flag = updateByBo(neeProcedureInfoBo , DemandUpdateType.DEVELOPING);//需求下发
        log.info("需求下发完成，需求id: {}", demandId);
        return flag;
    }

    /**
     * 需求迭代
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean demandIterate(NeeProcedureInfoBo bo){
        Boolean flag;
        //新增迭代需求
        Long demandId = this.insertByBo(bo);
        log.info("迭代需求已创建，需求id: {}", demandId);
        //操作被迭代需求
        Long iteratedDemandId = bo.getIteratedDemandId();
        //修改需求流程状态，并记录状态追踪数据
        NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
        NeeProcedureInfo npi = baseMapper.selectById(iteratedDemandId);
        if(npi == null){
            throw new RuntimeException("需求信息不存在。");
        }
        BeanUtils.copyProperties(npi, neeProcedureInfoBo);
        flag = updateByBo(neeProcedureInfoBo , DemandUpdateType.CANCEL_NEED);//原需求已取消
        log.info("需求已被迭代（修改原需求状态为:已取消），需求id: {}", iteratedDemandId);
        return flag;
    }

    /**
     * 撤销需求
     */
    @Override
    public Boolean cancelDemand(Long id){
        Boolean flag;
        NeeProcedureInfo npi = baseMapper.selectById(id);
        if(!Objects.equals(npi.getUserId(), LoginHelper.getUserId())){
            throw new RuntimeException("非需求创建人操作，不可撤销。");
        }
        NeeProcedureInfoBo neeProcedureInfoBo = new NeeProcedureInfoBo();
        BeanUtils.copyProperties(npi, neeProcedureInfoBo);
        flag = updateByBo(neeProcedureInfoBo , DemandUpdateType.CANCEL_NEED);
        log.info("需求已撤销（修改需求状态为:已取消），需求id: {}", id);
        return flag;
    }

    /**
     * 修改需求流程审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(NeeProcedureInfoBo bo, String codeType) {
        NeeProcedureInfo update = BeanUtil.toBean(bo, NeeProcedureInfo.class);
        switch (codeType) {
            case DemandUpdateType.WAIT_CHECK://继续提交
                update.setDemandCheckState(NeedStatusEnum.WAIT_CONFIRM.getCode()); //待确认
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_CHECK.getCode());//已核对
                log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.WAIT_CONFIRM.getDesc());
                break;
            case DemandUpdateType.WAIT_CONFIRM://(至需求发布人)模型反馈  退回需求
                if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.REJECTED.getCode())) {
                    update.setDemandCheckState(NeedStatusEnum.MANAGER_REJECT.getCode()); // 反馈驳回
                    // 同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.FEEDBACK_REJECT.getCode()); //反馈驳回
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.MANAGER_REJECT.getDesc());

                } else if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.PASS.getCode())) {
                    update.setDemandCheckState(NeedStatusEnum.WAIT_CHECK.getCode()); // 待核对
                    // 同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_FEEDBACK.getCode()); // 已反馈
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.WAIT_CHECK.getDesc());
                }
                break;
            case DemandUpdateType.WAIT_APPROVE://(至需求审核人)需求提审 需求确认
                if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.REJECTED.getCode())) { // 驳回
                    update.setDemandCheckState(NeedStatusEnum.MANAGER_REJECT.getCode()); // 反馈驳回
                    // 同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.FEEDBACK_REJECT.getCode()); // 反馈驳回
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.MANAGER_REJECT.getDesc());
                } else if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.PASS.getCode())) { // 同意
                    update.setDemandCheckState(NeedStatusEnum.WAIT_APPROVE.getCode()); //待审核
                    update.setApplicationTime(new Date());//审核申请时间
                    //同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_CONFIRM.getCode());//已确认
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.WAIT_APPROVE.getDesc());
                }
                break;
            case DemandUpdateType.WAIT_ISSUE://需求审批
                NeeProcedureInfo npi = baseMapper.selectById(bo.getId());
                if (Objects.equals(npi.getDemandCheckState(), NeedStatusEnum.CANCEL_NEED.getCode())) {
                    throw new RuntimeException("需求状态已撤回，请知悉。");
                }
                if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.REJECTED.getCode())) { // 驳回
                    update.setDemandCheckState(NeedStatusEnum.AUDIT_REJECT.getCode()); // 审核驳回
                    // 同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.AUDIT_REJECT.getCode()); // 审核驳回
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.AUDIT_REJECT.getDesc());
                } else if (Objects.equals(bo.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.PASS.getCode())) { // 同意
                    update.setDemandCheckState(NeedStatusEnum.WAIT_ISSUE.getCode()); // 待下发
                    // 同步状态追踪数据
                    this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_REVIEW.getCode()); // 已审核
                    log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.WAIT_ISSUE.getDesc());

                }
                break;
            case DemandUpdateType.DEVELOPING://需求下发
                //需求下发提交处理时，应再校验一下需求状态是否撤回，如果已撤回则提示审核人员
                NeeProcedureInfo npi1 = baseMapper.selectById(bo.getId());
                if (Objects.equals(npi1.getDemandCheckState(), NeedStatusEnum.CANCEL_NEED.getCode())) {
                    throw new RuntimeException("需求状态已撤回，请知悉。");
                }
                update.setDemandCheckState(NeedStatusEnum.DEVELOPING.getCode()); //开发中
                log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.DEVELOPING.getDesc());
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.ALREADY_ISSUE.getCode());//已下发
//                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.UNDER_DEVELOPMENT.getCode());//开发中
                break;
            case DemandUpdateType.COMPLETED://提交模型，发布人满意的情况下需求完成。
                update.setDemandCheckState(NeedStatusEnum.COMPLETED.getCode()); //已完成
                update.setFinishTime(new Date());//需求完成时间
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.FINISHED.getCode());//已完成
                log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.COMPLETED.getDesc());
                break;
            case DemandUpdateType.CANCEL_NEED://已取消
                update.setDemandCheckState(NeedStatusEnum.CANCEL_NEED.getCode()); //撤销需求
                //同步状态追踪数据
                this.syncStateTracing(update, bo.getDemandOpinion(), NeedLogStatusEnum.CANCEL.getCode());//已取消
                log.info("当前需求ID: {}, 状态为: {}", update.getId(),NeedStatusEnum.CANCEL_NEED.getDesc());
                break;
            default:
                throw new RuntimeException("修改需求状态异常，请联系管理员。");
        }
//        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean batchApproval(List<NeeProcedureInfoBo> boList) {
        List<NeeProcedureInfo> updateList = new ArrayList<>();
        boList.forEach(item -> {
            NeeProcedureInfo npi = baseMapper.selectById(item.getId());
            if (Objects.equals(npi.getDemandCheckState(), NeedStatusEnum.CANCEL_NEED.getCode())) {
                log.info("需求状态已撤回,id: {}", item.getId());
                return;  // 对已撤回的需求不做处理，跳过当前 item
            }
            NeeProcedureInfo update = BeanUtil.toBean(item, NeeProcedureInfo.class);
            if (Objects.equals(item.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.REJECTED.getCode())) { // 驳回
                update.setDemandCheckState(NeedStatusEnum.AUDIT_REJECT.getCode()); // 审核驳回
                // 同步状态追踪数据
                this.syncStateTracing(update, item.getDemandOpinion(), NeedLogStatusEnum.AUDIT_REJECT.getCode()); // 审核驳回
            } else if (Objects.equals(item.getApprovalStatus(), CompetitionInfoApprovalStatusEnum.PASS.getCode())) { // 同意
                update.setDemandCheckState(NeedStatusEnum.WAIT_ISSUE.getCode()); // 待下发
                // 同步状态追踪数据
                this.syncStateTracing(update, item.getDemandOpinion(), NeedLogStatusEnum.ALREADY_REVIEW.getCode()); // 已审核
            }
            updateList.add(update);
        });
        return baseMapper.updateBatchById(updateList);
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeProcedureInfo entity){
        //校验需求文件类型
        if (entity.getDemandFileId()!=null) {
            SysOssVo sysOssVo = sysOssService.getById(entity.getDemandFileId());
            if (sysOssVo == null) {
                throw new RuntimeException("文件信息不存在");
            }
            String fileType = DemandFileTypeEnum.getValueByCode(sysOssVo.getFileSuffix());
            if (fileType == null) {
                throw new RuntimeException("文件类型不符合要求");
            }
        }
    }

    /**
     * 批量删除需求流程审批
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 需求统计
     */
    @Override
    public NeeDemandStatisticsVo DemandStatistics(NeeProcedureInfoBo bo) {
        //获取登录人员信息
        BizSysUserVo userData= this.getUserData(LoginHelper.getUserId());

        NeeDemandStatisticsVo neeDemandStatisticsVo = new NeeDemandStatisticsVo();
        //总需求数量
        Long totalDemandQuantity = baseMapper.selectCount(new LambdaQueryWrapper<NeeProcedureInfo>()
            .eq(NeeProcedureInfo::getReleaseScope, userData.getLocation())
            .eq(NeeProcedureInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(totalDemandQuantity != null){
            neeDemandStatisticsVo.setTotalDemandQuantity(totalDemandQuantity);
        }
        //新妍需求数量
        Long newDemandQuantity = baseMapper.selectCount(new LambdaQueryWrapper<NeeProcedureInfo>()
            .eq(NeeProcedureInfo::getDemandType, NeedClassEnum.NEW.getCode())
            .eq(NeeProcedureInfo::getReleaseScope, userData.getLocation())
            .eq(NeeProcedureInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(newDemandQuantity != null){
            neeDemandStatisticsVo.setNewDemandQuantity(newDemandQuantity);
        }
        //迭代需求数量
        Long iterativeDemandQuantity = baseMapper.selectCount(new LambdaQueryWrapper<NeeProcedureInfo>()
            .eq(NeeProcedureInfo::getDemandType, NeedClassEnum.ITERATIVE.getCode())
            .eq(NeeProcedureInfo::getReleaseScope, userData.getLocation())
            .eq(NeeProcedureInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(iterativeDemandQuantity != null){
            neeDemandStatisticsVo.setIterativeDemandQuantity(iterativeDemandQuantity);
        }
        //赛事需求数量
        Long matchDemandQuantity = baseMapper.selectCount(new LambdaQueryWrapper<NeeProcedureInfo>()
            .eq(NeeProcedureInfo::getDemandType, NeedClassEnum.MATCH.getCode())
            .eq(NeeProcedureInfo::getReleaseScope, userData.getLocation())
            .eq(NeeProcedureInfo::getDelFlag, DelFlagEnum.NORMAL.getCode())
        );
        if(matchDemandQuantity != null){
            neeDemandStatisticsVo.setMatchDemandQuantity(matchDemandQuantity);
        }
        bo.setReleaseScope(userData.getLocation());//当前用户所处点位
        //需求数量
        List<NeeDemandQuantityVo> neeDemandQuantityList =  baseMapper.selectDemandQuantityList(bo);
        if(!neeDemandQuantityList.isEmpty()){
            neeDemandStatisticsVo.setDemandQuantityList(neeDemandQuantityList);
        }
        //需求领域
        List<NeeDemandQuantityVo> neeDemandFieldList =  baseMapper.selectDemandFieldList(bo);
        if(!neeDemandFieldList.isEmpty()){
            neeDemandStatisticsVo.setDemandFieldList(neeDemandFieldList);
        }
        //需求技术
        List<NeeDemandQuantityVo> neeDemandTechnologyList =  baseMapper.selectDemandTechnologyList(bo);
        if(!neeDemandTechnologyList.isEmpty()){
            neeDemandStatisticsVo.setDemandTechnologyList(neeDemandTechnologyList);
        }
        //需求状态
        List<NeeDemandQuantityVo> neeDemandStateList =  baseMapper.selectDemandStateList(bo);
        if(!neeDemandStateList.isEmpty()){
            neeDemandStatisticsVo.setDemandStateList(neeDemandStateList);
        }
        return neeDemandStatisticsVo;
    }

    @Override
    public List<NeeProcedureInfo> queryRelationFinishNeeInfoList(Long userId) {
        List<Long> totalNeedIdList = new ArrayList<>();
        List<NeeDemandDeveloperInfoVo> neeDemandDeveloperInfoVos = neeDemandDeveloperInfoMapper.selectVoList(new LambdaQueryWrapper<NeeDemandDeveloperInfo>().eq(NeeDemandDeveloperInfo::getDevelopId, userId));
        if (CollectionUtil.isNotEmpty(neeDemandDeveloperInfoVos)) {
            List<Long> needIdList = neeDemandDeveloperInfoVos.stream().map(item -> item.getDemandId()).collect(Collectors.toList());
            baseMapper.selectVoList(new LambdaQueryWrapper<NeeProcedureInfo>().eq(NeeProcedureInfo::getDemandCheckState, NeedStatusEnum.COMPLETED.getCode())
                .in(NeeProcedureInfo::getId, needIdList));
        }



        return null;
    }

    /**
     * 同步状态追踪数据
     * */
    public void syncStateTracing(NeeProcedureInfo add , String opinion , Long demandState){
        NeeStateTracing neeStateTracing = new NeeStateTracing();
        neeStateTracing.setDemandId(add.getId())
            .setUserId(LoginHelper.getUserId())
            .setDemandState(demandState)
            .setOperationalBy(LoginHelper.getUsername())
            .setOperationalDatetime(new Date())
            .setOperationalOpinion(opinion)
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        stateTracingMapper.insert(neeStateTracing);
    }
}
