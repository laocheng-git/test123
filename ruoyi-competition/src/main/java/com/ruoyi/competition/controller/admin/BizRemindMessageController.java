package com.ruoyi.competition.controller.admin;

import java.util.List;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.core.validate.QueryGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.domain.bo.BizRemindMessageBo;
import com.ruoyi.competition.service.IBizRemindMessageService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 消息提醒
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/remindMessage")
public class BizRemindMessageController extends BaseController {

    private final IBizRemindMessageService iBizRemindMessageService;

    /**
     * 查询消息提醒列表
     */
    // @SaCheckPermission("competition:remindMessage:list")
    @GetMapping("/list")
    public TableDataInfo<BizRemindMessageVo> list(BizRemindMessageBo bo, PageQuery pageQuery) {
        return iBizRemindMessageService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出消息提醒列表
     */
    // @SaCheckPermission("competition:remindMessage:export")
    @Log(title = "消息提醒", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizRemindMessageBo bo, HttpServletResponse response) {
        List<BizRemindMessageVo> list = iBizRemindMessageService.queryList(bo);
        ExcelUtil.exportExcel(list, "消息提醒", BizRemindMessageVo.class, response);
    }

    /**
     * 获取消息提醒详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:remindMessage:query")
    @GetMapping("/{id}")
    public R<BizRemindMessageVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizRemindMessageService.queryById(id));
    }

    /**
     * 新增消息提醒
     */
    // @SaCheckPermission("competition:remindMessage:add")
    @Log(title = "消息提醒", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizRemindMessageBo bo) {
        return toAjax(iBizRemindMessageService.insertByBo(bo));
    }

    /**
     * 修改消息提醒
     */
    // @SaCheckPermission("competition:remindMessage:edit")
    @Log(title = "消息提醒", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizRemindMessageBo bo) {
        return toAjax(iBizRemindMessageService.updateByBo(bo));
    }

    /**
     * 删除消息提醒
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:remindMessage:remove")
    @Log(title = "消息提醒", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizRemindMessageService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
