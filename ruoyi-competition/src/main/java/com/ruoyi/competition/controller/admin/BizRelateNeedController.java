package com.ruoyi.competition.controller.admin;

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
import com.ruoyi.competition.domain.bo.BizRelateNeedBo;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.service.IBizRelateNeedService;
import com.ruoyi.competition.service.INeeProcedureInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————赛事关联需求
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/relateNeed")
public class BizRelateNeedController extends BaseController {

    private final IBizRelateNeedService iBizRelateNeedService;
    private final INeeProcedureInfoService neeProcedureInfoService;

    /**
     * 查询赛事关联需求列表
     */
    // @SaCheckPermission("competition:relateNeed:list")
    @GetMapping("/list")
    public TableDataInfo<BizRelateNeedVo> list(BizRelateNeedBo bo, PageQuery pageQuery) {
        return iBizRelateNeedService.queryPageList(bo, pageQuery);
    }

    /**
     * 关联需求列表
     * @return
     */
    @GetMapping("/getList")
    public R<List<BizRelateNeedVo>> getNameList() {

        List<BizRelateNeedVo> nameList = neeProcedureInfoService.getNameList();
        return R.ok(nameList);
    }

    /**
     * 导出赛事关联需求列表
     */
    // @SaCheckPermission("competition:relateNeed:export")
    @Log(title = "赛事关联需求", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizRelateNeedBo bo, HttpServletResponse response) {
        List<BizRelateNeedVo> list = iBizRelateNeedService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事关联需求", BizRelateNeedVo.class, response);
    }

    /**
     * 获取赛事关联需求详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:relateNeed:query")
    @GetMapping("/{id}")
    public R<BizRelateNeedVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizRelateNeedService.queryById(id));
    }

    /**
     * 新增赛事关联需求
     */
    // @SaCheckPermission("competition:relateNeed:add")
    @Log(title = "赛事关联需求", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizRelateNeedBo bo) {
        return toAjax(iBizRelateNeedService.insertByBo(bo));
    }

    /**
     * 修改赛事关联需求
     */
    // @SaCheckPermission("competition:relateNeed:edit")
    @Log(title = "赛事关联需求", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizRelateNeedBo bo) {
        return toAjax(iBizRelateNeedService.updateByBo(bo));
    }

    /**
     * 删除赛事关联需求
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:relateNeed:remove")
    @Log(title = "赛事关联需求", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizRelateNeedService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
