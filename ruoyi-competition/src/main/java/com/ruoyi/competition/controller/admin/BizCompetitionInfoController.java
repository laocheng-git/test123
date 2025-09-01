package com.ruoyi.competition.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.constant.CacheNames;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.excel.ExcelResult;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.redis.CacheUtils;
import com.ruoyi.competition.domain.bo.*;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoApprovalDetailVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.CompetitionInfoNameVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.CompetitionStatusEnum;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————赛事信息
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Tag(name = "赛事信息Controller", description = "赛事信息管理")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionInfo")
public class BizCompetitionInfoController extends BaseController {

    private final IBizCompetitionInfoService iBizCompetitionInfoService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 查询赛事信息列表
     */
    // @SaCheckPermission("competition:competitionInfo:list")
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionInfoVo> list(@RequestBody BizCompetitionInfoBo bo, PageQuery pageQuery) {
        // 创建人只能查询自己管理的数据
        eventPublisher.publishEvent(new SynStatusEvent(this,null));
        bo.setApplyUserId(LoginHelper.getUserId());
        return iBizCompetitionInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 获取赛事名称列表
     * @param competitionName
     * @return
     */
    @GetMapping("/getNameList")
    public R<List<CompetitionInfoNameVo>> getNameList(@RequestParam(required = false) String competitionName) {
        eventPublisher.publishEvent(new SynStatusEvent(this,null));
        List<CompetitionInfoNameVo> list = iBizCompetitionInfoService.getNameList(competitionName);
        return R.ok(list);
    }

    /**
     * 获取赛事名称列表--- 给数据集使用
     * @param competitionName
     * @return
     */
    @GetMapping("/getNameListForDataSet")
    public R<List<CompetitionInfoNameVo>> getNameListForDataSet(@RequestParam(required = false) String competitionName) {
        eventPublisher.publishEvent(new SynStatusEvent(this,null));
        List<CompetitionInfoNameVo> list = iBizCompetitionInfoService.getNameListForDataSet(competitionName);
        return R.ok(list);
    }

    /**
     * 获取赛事信息审核列表
     */
    @PostMapping("/approvalList")
    public TableDataInfo<BizCompetitionInfoVo> approvalList(@RequestBody BizCompetitionInfoBo bo, PageQuery pageQuery) {
        eventPublisher.publishEvent(new SynStatusEvent(this,null));

        bo.setApprovalFlag(1L);
        return iBizCompetitionInfoService.queryPageList(bo, pageQuery);
    }


    /**
     * 导出赛事信息列表
     */
    // @SaCheckPermission("competition:competitionInfo:export")
    @Log(title = "赛事信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionInfoBo bo, HttpServletResponse response) {
        bo.setApplyUserId(getLoginUser().getUserId());
        List<BizCompetitionInfoVo> list = iBizCompetitionInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事信息", BizCompetitionInfoVo.class, response);
    }

    /**
     * 获取赛事信息详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionInfo:query")
    @GetMapping("/{id}")
    public R<BizCompetitionInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        eventPublisher.publishEvent(new SynStatusEvent(this,id));
        return R.ok(iBizCompetitionInfoService.queryById(id));
    }

    /**
     * 获取赛事信息_审批详情
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionInfo:query")
    @GetMapping("/getApprovalDetail/{id}")
    public R<BizCompetitionInfoApprovalDetailVo> getApprovalDetail(@NotNull(message = "主键不能为空")
                                           @PathVariable Long id) {
        return R.ok(iBizCompetitionInfoService.getApprovalDetailById(id));
    }

    /**
     * 新增赛事信息
     */
    // @SaCheckPermission("competition:competitionInfo:add")
    @Log(title = "赛事信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Long> add(@Validated(AddGroup.class) @RequestBody BizCompetitionInfoBo bo) {
        return R.ok(iBizCompetitionInfoService.insertByBo(bo));
    }

    /**
     * 重新提交赛事
     * @param bo
     * @return
     */
    @Log(title = "赛事信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/reSubmit")
    public R<Long> reSubmit(@RequestBody BizCompetitionInfoReSubmitBo bo) {
        return R.ok(iBizCompetitionInfoService.reSubmit(bo));
    }

    /**
     * 修改赛事信息
     */
    // @SaCheckPermission("competition:competitionInfo:edit")
    @Log(title = "赛事信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionInfoBo bo) {
        return toAjax(iBizCompetitionInfoService.updateByBo(bo));
    }

    /**
     * 删除赛事信息
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionInfo:remove")
    @Log(title = "赛事信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }


    /**
     * 审核通过
     */
    // @SaCheckPermission("competition:competitionInfo:approval")
    @Log(title = "赛事信息审核通过", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/approvalPass")
    public R<Void> approvalPass(@Validated @RequestBody BizCompetitionInfoApprovalBo bo) {
        return toAjax(iBizCompetitionInfoService.approvalPass(bo));
    }


    /**
     * 赛事发布
     */
    // @SaCheckPermission("competition:competitionInfo:publish")
    @Log(title = "赛事信息赛事发布", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/publish")
    public R<Void> publish(@Validated @RequestBody BizCompetitionInfoPublishBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this, bo.getId()));
        return toAjax(iBizCompetitionInfoService.publish(bo));
    }

    /**
     * 审核驳回
     */
    // @SaCheckPermission("competition:competitionInfo:approval")
    @Log(title = "赛事信息审核驳回", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/approvalReject")
    public R<Void> approvalReject(@Validated @RequestBody BizCompetitionInfoApprovalBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this, bo.getId()));
        return toAjax(iBizCompetitionInfoService.approvalReject(bo));
    }

    /**
     * 赛事审核通过详情
     * @param id
     * @return
     */
    @Log(title = "赛事审核通过详情", businessType = BusinessType.UPDATE)
    @GetMapping("/getApprovalPassDetail/{id}")
    public R<BizCompetitionInfoVo> getApprovalPassDetail(@PathVariable Long id) {
        return R.ok(iBizCompetitionInfoService.getApprovalPassDetail(id));
    }

    /**
     * 赛事驳回详情
     * @param id
     * @return
     */
    @Log(title = "赛事驳回详情", businessType = BusinessType.UPDATE)
    @GetMapping("/getApprovalRejectDetail/{id}")
    public R<BizCompetitionInfoVo> getApprovalRejectDetail(@PathVariable Long id) {
        return R.ok(iBizCompetitionInfoService.getApprovalRejectDetail(id));
    }

    /**
     * 废弃赛事
     */
    // @SaCheckPermission("competition:competitionInfo:invalid")
    @Log(title = "废弃赛事", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/invalid")
    public R<Void> invalid(@Validated @RequestBody BizCompetitionInfoInvalidBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this, bo.getId()));
        return toAjax(iBizCompetitionInfoService.invalid(bo));
    }

    /**
     * 撤销赛事
     * @param bo
     * @return
     */
    // @SaCheckPermission("competition:competitionInfo:revoke")
    @Log(title = "撤销赛事", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/revoke")
    public R<Void> revoke(@Validated @RequestBody BizCompetitionInfoRevokeBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this, bo.getId()));
        return toAjax(iBizCompetitionInfoService.revoke(bo));
    }

    /**
     * 取消赛事
     * @param bo
     * @return
     */
    // @SaCheckPermission("competition:competitionInfo:cancel")
    @Log(title = "取消赛事", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/cancel")
    public R<Void> cancel(@Validated @RequestBody BizCompetitionInfoCancelBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getId()));
        return toAjax(iBizCompetitionInfoService.cancel(bo));
    }

    /**
     * 数据导入
     * @param file
     * @return
     * @throws IOException
     */
    // @SaCheckPermission("competition:competitionInfo:import")
    @Log(title = "赛事信息", businessType = BusinessType.IMPORT)
    @RepeatSubmit()
    @PostMapping("/import")
    public R<BizCompetitionInfoBo> importInfo(@Parameter(name = "file",description = "导入文件",required = true)
                                    @RequestPart("file") MultipartFile file) throws IOException {
        ExcelResult<BizCompetitionInfoImportExcelBo> result = ExcelUtil.importExcel(file.getInputStream(), BizCompetitionInfoImportExcelBo.class, true);
        List<BizCompetitionInfoImportExcelBo> list = result.getList();
        if (CollectionUtil.isEmpty(list)) {
            return R.fail("导入数据不能为空！");
        }
        if (list.size()>1) {
            return R.fail("一次只能导入一条数据！");
        }
        BizCompetitionInfoImportExcelBo bizCompetitionInfoImportExcelBo = list.get(0);
        BizCompetitionInfoBo competitionInfoBo = new BizCompetitionInfoBo();
      /*  String competitionName = bizCompetitionInfoImportExcelBo.getCompetitionName();
        if (StringUtils.isBlank(competitionName)) {
            return R.fail("赛事名称不能为空！");
        }
        BizCompetitionInfoBo bo = new BizCompetitionInfoBo();
        bo.setCompetitionName(competitionName);
        List<BizCompetitionInfoVo> bizCompetitionInfoVos = iBizCompetitionInfoService.queryList(bo);
        if (CollectionUtil.isNotEmpty(bizCompetitionInfoVos)) {
            return R.fail("赛事名称已存在！");
        }*/

        BeanUtil.copyProperties(bizCompetitionInfoImportExcelBo,competitionInfoBo);
        String typeName = bizCompetitionInfoImportExcelBo.getTypeName();
        if (typeName != null) {
            List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, "dict_competition_type");
            SysDictData dictData = dictDataList.stream().filter(d -> d.getDictLabel().equals(typeName)).findFirst().orElse(null);
            if (dictData == null) {
                return R.fail("赛事类型不存在！");
            }
            competitionInfoBo.setTypeId(Long.valueOf(dictData.getDictValue()));
        }

        String publishScopeName = bizCompetitionInfoImportExcelBo.getPublishScopeName();
        if (publishScopeName != null) {
            List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, "publish_scope");
            SysDictData dictData = dictDataList.stream().filter(d -> d.getDictLabel().equals(publishScopeName)).findFirst().orElse(null);
            if (dictData == null) {
                return R.fail("发布范围不存在！");
            }
            competitionInfoBo.setPublishScopeId(Long.valueOf(dictData.getDictValue()));
        }

        String modelTypeName = bizCompetitionInfoImportExcelBo.getModelTypeName();
        if (modelTypeName != null) {
            List<SysDictData> dictDataList = CacheUtils.get(CacheNames.SYS_DICT, "competition_mode");
            SysDictData dictData = dictDataList.stream().filter(d -> d.getDictLabel().equals(modelTypeName)).findFirst().orElse(null);
            if (dictData == null) {
                return R.fail("赛事模式不存在！");
            }
            competitionInfoBo.setModelTypeId(Long.valueOf(dictData.getDictValue()));
        }

        String submitSourceCode = bizCompetitionInfoImportExcelBo.getIsSubmitSourceCode();
        String submitCompetitionInformation = bizCompetitionInfoImportExcelBo.getIsSubmitCompetitionInformation();
        competitionInfoBo.setSubmitSourceCode(CommonYesOrNoEnum.getCodeByMsg(submitSourceCode));
        competitionInfoBo.setSubmitCompetitionInformation(CommonYesOrNoEnum.getCodeByMsg(submitCompetitionInformation));

        return R.ok(competitionInfoBo);
    }

    /**
     * 获取重新提交信息
     * @param id
     * @return
     */
    // @SaCheckPermission("competition:competitionInfo:reSubmit")
    @GetMapping("/getReSubmitInfo/{id}")
    public R<BizCompetitionInfoVo> reSubmit(@PathVariable Long id) {
        BizCompetitionInfoVo bizCompetitionInfoVo = iBizCompetitionInfoService.queryById(id);
        if (bizCompetitionInfoVo == null) {
            return R.fail("数据不存在！");
        }
        if (!CompetitionStatusEnum.CANCELED.getCode().equals(bizCompetitionInfoVo.getStatus())) {
            return R.fail("赛事未撤销或者审批驳回");
        }
        bizCompetitionInfoVo.setId(null);
        return R.ok(bizCompetitionInfoVo);
    }


    /**
     * 公布队伍成绩结果
     * @param list
     * @return
     */
    @PostMapping("/publishTeamScore")
    public R<Void> publishTeamScore(@RequestBody List<CompetitionTeamResultBo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return R.fail("数据不能为空！");
        }
        CompetitionTeamResultBo bo = list.get(0);
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = iBizCompetitionInfoService.queryById(competitionId);
        if (bizCompetitionInfoVo == null) {
            return R.fail("赛事信息不存在！");
        }
        eventPublisher.publishEvent(new SynStatusEvent(this, competitionId));
        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())
            && !CompetitionStatusEnum.RESULT_PUBLISHED.getCode().equals(bizCompetitionInfoVo.getStatus())
        ) {
            return R.fail("此状态不能不能进行公布！");
        }
        return toAjax(iBizCompetitionInfoService.publishTeamResult(competitionId, list));
    }


    /**
     * 公布个人成绩结果
     * @param list
     * @return
     */
    @PostMapping("/publishPersonalScore")
    public R<Void> publishPersonalScore(@RequestBody List<CompetitionPersonalResultBo> list) {
        if (CollectionUtil.isEmpty(list)) {
            return R.fail("数据不能为空！");
        }
        CompetitionPersonalResultBo bo = list.get(0);
        Long competitionId = bo.getCompetitionId();
        BizCompetitionInfoVo bizCompetitionInfoVo = iBizCompetitionInfoService.queryById(competitionId);
        if (bizCompetitionInfoVo == null) {
            return R.fail("赛事信息不存在！");
        }
        eventPublisher.publishEvent(new SynStatusEvent(this, competitionId));
        if (!CompetitionStatusEnum.REGISTRATION_ENDED.getCode().equals(bizCompetitionInfoVo.getStatus())
            && !CompetitionStatusEnum.RESULT_PUBLISHED.getCode().equals(bizCompetitionInfoVo.getStatus())
        ) {
            return R.fail("此状态不能不能进行公布！");
        }
        return toAjax(iBizCompetitionInfoService.publishPersonalScore(competitionId,list));
    }
}
