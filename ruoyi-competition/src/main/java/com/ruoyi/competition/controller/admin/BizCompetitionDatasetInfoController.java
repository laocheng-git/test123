package com.ruoyi.competition.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.BizCompetitionInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoBo;
import com.ruoyi.competition.domain.bo.CompetitionDatasetInfoAddBo;
import com.ruoyi.competition.domain.bo.CompetitionDatasetInfoBatchAddBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.DatasetDetailVO;
import com.ruoyi.competition.enums.CompetitionDataSetBizTypeEnum;
import com.ruoyi.competition.enums.CompetitionDataSetTypeEnum;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.facade.CompetitionFacadeService;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 后台管理—————赛事数据集维护
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionDatasetInfo")
public class BizCompetitionDatasetInfoController extends BaseController {

    private final IBizCompetitionDatasetInfoService bizCompetitionDatasetInfoService;
    private final CompetitionFacadeService competitionFacadeService;
    private final ApplicationEventPublisher eventPublisher;
    /**
     * 查询赛事信息列表
     */
    // @SaCheckPermission("competition:competitionInfo:list")
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionDatasetVo> list(@RequestBody BizCompetitionInfoBo bo, PageQuery pageQuery) {

        // 创建人只能查询自己管理的数据
        bo.setApplyUserId(getLoginUser().getUserId());
        bo.setId(bo.getCompetitionId());
        String versionFormat = "V%d.0";
        TableDataInfo<BizCompetitionDatasetVo> resultTableDataInfo = new TableDataInfo<>();
        TableDataInfo<BizCompetitionInfoVo> bizCompetitionInfoVoTableDataInfo = competitionFacadeService.page(bo, pageQuery);
        resultTableDataInfo.setTotal(bizCompetitionInfoVoTableDataInfo.getTotal());
        List<BizCompetitionDatasetVo> bizCompetitionDatasetVoList = bizCompetitionInfoVoTableDataInfo.getRows().stream().map(item -> {
            BizCompetitionDatasetVo bizCompetitionDatasetInfoVo = new BizCompetitionDatasetVo();
            BeanUtil.copyProperties(item, bizCompetitionDatasetInfoVo);
            bizCompetitionDatasetInfoVo.setDatasetVersion(String.format(versionFormat, item.getDatasetOssVersion()));
            bizCompetitionDatasetInfoVo.setStandardVersion(String.format(versionFormat, item.getStandardOssVersion()));
            return bizCompetitionDatasetInfoVo;
        }).collect(Collectors.toList());
        resultTableDataInfo.setRows(bizCompetitionDatasetVoList);
        resultTableDataInfo.setCode(bizCompetitionInfoVoTableDataInfo.getCode());
        return resultTableDataInfo;
    }

    /**
     * 导出赛事数据集维护列表
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:export")
    @Log(title = "赛事数据集维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionDatasetInfoBo bo, HttpServletResponse response) {
        List<BizCompetitionDatasetInfoVo> list = bizCompetitionDatasetInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事数据集维护", BizCompetitionDatasetInfoVo.class, response);
    }

    /**
     * 获取赛事数据集维护详细信息
     *
     * @param competitionId 赛事ID
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:query")
    @GetMapping("/{competitionId}")
    public R<DatasetDetailVO> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long competitionId) {

        eventPublisher.publishEvent(new SynStatusEvent(this,competitionId));
        BizCompetitionInfoVo bizCompetitionInfoVo = competitionFacadeService.queryById(competitionId);
        if (bizCompetitionInfoVo == null) {
            throw new RuntimeException("赛事信息不存在");
        }
        DatasetDetailVO datasetDetailVO = new DatasetDetailVO();
        List<BizCompetitionDatasetInfoVo> bizCompetitionDatasetInfoVos = bizCompetitionDatasetInfoService.queryList(new BizCompetitionDatasetInfoBo()
                                .setBizId(competitionId)
                                .setBizType(CompetitionDataSetBizTypeEnum.COMPETITION.getCode())
                                .setDataType(CompetitionDataSetTypeEnum.DATASET.getCode()));
        List<BizCompetitionDatasetInfoVo> bizCompetitionStandardsetInfoVos = bizCompetitionDatasetInfoService.queryList(new BizCompetitionDatasetInfoBo()
                                .setBizId(competitionId)
                                .setBizType(CompetitionDataSetBizTypeEnum.COMPETITION.getCode())
                                .setDataType(CompetitionDataSetTypeEnum.STANDARD.getCode()));
        datasetDetailVO.setCompetitionId(competitionId);
        datasetDetailVO.setDatasetInfoVoList(bizCompetitionDatasetInfoVos);
        datasetDetailVO.setStandardsetInfoVoList(bizCompetitionStandardsetInfoVos);
        datasetDetailVO.setCompetitionName(bizCompetitionInfoVo.getCompetitionName());
        datasetDetailVO.setCompetitionStatus(bizCompetitionInfoVo.getStatus());
        return R.ok(datasetDetailVO);
    }

    /**
     * 新增上传
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:add")
    @Log(title = "赛事数据集维护", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody CompetitionDatasetInfoAddBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getCompetitionId()));
        BizCompetitionDatasetInfoBo datasetInfoBo = new BizCompetitionDatasetInfoBo();
        BeanUtil.copyProperties(bo, datasetInfoBo);
        datasetInfoBo.setBizId(bo.getCompetitionId());
        datasetInfoBo.setBizType(CompetitionDataSetBizTypeEnum.COMPETITION.getCode());
        return toAjax(bizCompetitionDatasetInfoService.insertByBo(datasetInfoBo));
    }

    /**
     * 修改赛事数据集维护
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:edit")
    @Log(title = "赛事数据集维护", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionDatasetInfoBo bo) {
        return toAjax(bizCompetitionDatasetInfoService.updateByBo(bo));
    }

    /**
     * 删除赛事数据集维护
     *
     * @param id 主键串
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:remove")
    @Log(title = "赛事数据集维护", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotNull(message = "主键不能为空")
                          @PathVariable Long id) {
        BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo = bizCompetitionDatasetInfoService.queryById(id);
        if (bizCompetitionDatasetInfoVo == null) {
            return R.fail("赛事数据集不存在");
        }
        Long competitionId = bizCompetitionDatasetInfoVo.getBizId();
        eventPublisher.publishEvent(new SynStatusEvent(this,competitionId));
        return toAjax(bizCompetitionDatasetInfoService.deleteById(id));
    }

    /**
     * 应用
     */
    @Log(title = "赛事数据集维护", businessType = BusinessType.UPDATE)
    @PostMapping("/apply")
    public R<Void> apply(@RequestParam Long id) {
        BizCompetitionDatasetInfoVo bizCompetitionDatasetInfoVo = bizCompetitionDatasetInfoService.queryById(id);
        if (bizCompetitionDatasetInfoVo == null) {
            return R.fail("赛事数据集不存在");
        }
        Long competitionId = bizCompetitionDatasetInfoVo.getBizId();
        eventPublisher.publishEvent(new SynStatusEvent(this,competitionId));
        return toAjax(bizCompetitionDatasetInfoService.apply(id));
    }

    /**
     * 同时上传数据集和标准集
     */
    @Log(title = "赛事数据集维护", businessType = BusinessType.UPDATE)
    @PostMapping("/batchInsert")
    public R<Void> batchInsert(@Validated @RequestBody CompetitionDatasetInfoBatchAddBo batchAddBo) {
        return toAjax(bizCompetitionDatasetInfoService.batchInsert(batchAddBo));
    }

    /**
     * 获取同时上传数据集和标准集对应赛事信息
     */
    @GetMapping("/getBatchCompetitionIdList")
    public R<List<BizCompetitionInfo>> getCompetitionIdList() {

        return R.ok(competitionFacadeService.getBatchCompetitionIdList());
    }
}
