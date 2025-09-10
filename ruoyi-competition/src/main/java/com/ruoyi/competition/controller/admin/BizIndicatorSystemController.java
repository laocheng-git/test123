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
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.facade.IndicatorSystemFacadeService;
import com.ruoyi.competition.service.IBizIndicatorSystemService;
import com.ruoyi.competition.strategy.indicatorSystem.SystemHandler;
import com.ruoyi.competition.strategy.indicatorSystem.SystemHandlerHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

/**
 * 后台接口————指标体系
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/indicatorSystem")
public class BizIndicatorSystemController extends BaseController {

    private final IBizIndicatorSystemService iBizIndicatorSystemService;
    private final IndicatorSystemFacadeService systemFacadeService;
    /**
     * 查询指标体系列表
     */
    // @SaCheckPermission("competition:indicatorSystem:list")
    @PostMapping("/list")
    public TableDataInfo<BizIndicatorSystemVo> list(@RequestBody BizIndicatorSystemBo bo, PageQuery pageQuery) {
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return fetch.pageQuery(bo, pageQuery);
    }


    /**
     * 获取指标体系详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:indicatorSystem:query")
    @GetMapping("/{id}")
    public R<BizIndicatorSystemVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        BizIndicatorSystemVo bizIndicatorSystemVo = iBizIndicatorSystemService.queryById(id);
        if (bizIndicatorSystemVo == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bizIndicatorSystemVo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return R.ok(fetch.queryById(id));
    }

    /**
     * 新增指标体系
     */
    // @SaCheckPermission("competition:indicatorSystem:add")
    @Log(title = "指标体系", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizIndicatorSystemBo bo) {
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return toAjax(fetch.addData(bo));
//        return toAjax(iBizIndicatorSystemService.insertByBo(bo));
    }

    /**
     * 修改指标体系
     */
    // @SaCheckPermission("competition:indicatorSystem:edit")
    @Log(title = "指标体系", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizIndicatorSystemBo bo) {
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return toAjax(fetch.updateData(bo));
//        return toAjax(iBizIndicatorSystemService.updateByBo(bo));
    }

    /**
     * 删除指标体系
     *
     * @param id 主键串
     */
    // @SaCheckPermission("competition:indicatorSystem:remove")
    @Log(title = "指标体系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotNull(message = "主键不能为空")
                          @PathVariable Long id) {
//        return toAjax(iBizIndicatorSystemService.deleteWithValidByIds(Arrays.asList(ids), true));
//        return toAjax(iBizIndicatorSystemService.deleteWithValidById(id, true));

        BizIndicatorSystemVo bizIndicatorSystemVo = iBizIndicatorSystemService.queryById(id);
        if (bizIndicatorSystemVo == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bizIndicatorSystemVo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return toAjax(fetch.remove(id));
    }


    /**
     * 应用指标体系
     */
    @PostMapping("/apply/{id}")
    public R<Void> apply(@PathVariable Long id) {
      /*  Boolean apply = iBizIndicatorSystemService.apply(id);
        if (apply) {
            LoginUser loginUser = LoginHelper.getLoginUser();
            // todo: 生效后对应用市场同步模型进行打分
            ForkJoinPool.commonPool().execute(()-> {
                systemFacadeService.scoreModel(id, loginUser);
            });
        }
        return toAjax(apply);*/

        BizIndicatorSystemVo bizIndicatorSystemVo = iBizIndicatorSystemService.queryById(id);
        if (bizIndicatorSystemVo == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        String nameByCode = IndicatorSystemBizTypeEnum.getNameByCode(bizIndicatorSystemVo.getBizType());
        if (nameByCode == null) {
            throw new ValidateParamException("指标体系不存在");
        }
        SystemHandler fetch = SystemHandlerHolder.fetch(nameByCode);
        return toAjax(fetch.apply(id));
    }
}
