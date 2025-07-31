package com.ruoyi.web.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.excel.ExcelResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.vo.MigrateUserExportVo;
import com.ruoyi.system.domain.vo.MigrateUserImportVo;
import com.ruoyi.system.domain.vo.SysUserExportVo;
import com.ruoyi.system.domain.vo.SysUserImportVo;
import com.ruoyi.system.listener.MigrateUserImportListener;
import com.ruoyi.system.listener.SysUserImportListener;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.UserImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.annotations.OpenAPI30;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "外部系统用户批量导入",description = "外部系统用户批量导入1")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/user/migrateUser")
public class UserImportController extends BaseController {

    private final ISysUserService userService;



    /**
     * 导出用户列表
     */
    @Operation(summary = "导出用户列表", description = "导出用户列表")
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
//    @SaCheckPermission("system:user:export")
    @PostMapping("/export")
    public void export(@RequestBody(description = "导出用户列表", required = true, content = @Content(schema = @Schema(implementation = SysUser.class)))
                               SysUser user,
                       HttpServletResponse response) {
        List<SysUser> list = userService.selectUserList(user);
        List<MigrateUserExportVo> listVo = BeanUtil.copyToList(list, MigrateUserExportVo.class);
        for (int i = 0; i < list.size(); i++) {
            SysDept dept = list.get(i).getDept();
            MigrateUserExportVo vo = listVo.get(i);
            if (ObjectUtil.isNotEmpty(dept)) {
                vo.setDeptName(dept.getDeptName());
                vo.setLeader(dept.getLeader());
            }
        }
        ExcelUtil.exportExcel(listVo, "外部系统用户数据", MigrateUserExportVo.class, response);
    }

    /**
     * 导入数据
     *
     * @param file          导入文件t
     * @param updateSupport 是否更新已存在数据
     */
    @Operation(summary = "导入用户列表", description = "导入用户列表")
    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
//    @SaCheckPermission("system:user:import")
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@Parameter(name = "file",description = "导入文件",required = true)
                                  @RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<MigrateUserImportVo> result = ExcelUtil.importExcel(file.getInputStream(), MigrateUserImportVo.class, new MigrateUserImportListener(updateSupport));
        return R.ok(result.getAnalysis());
    }

    /**
     * 获取导入模板
     */
    @Operation(summary = "下载用户导入模板", description = "下载用户导入模板")
    @PostMapping("/downloadTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "外部系统用户数据导入模板", MigrateUserImportVo.class, response);
    }


}
