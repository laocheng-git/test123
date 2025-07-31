package com.ruoyi.system.listener;

/**
 * Created with IntelliJ IDEA.
 *
 * @Auther: rj
 * @Date: 2025/03/12/10:57
 * @Description:
 */

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.api.client.util.Lists;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.excel.ExcelListener;
import com.ruoyi.common.excel.ExcelResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.common.utils.StreamUtils;
import com.ruoyi.common.utils.ValidatorUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.system.domain.vo.MigrateUserImportVo;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 外部用户自定义导入
 *
 * @author Lion Li
 */
@Slf4j
public class MigrateUserImportListener extends AnalysisEventListener<MigrateUserImportVo> implements ExcelListener<MigrateUserImportVo> {

    private final SysUserMapper sysUserMapper;

    private final ISysUserService userService;

    private final String password;

    private final Boolean isUpdateSupport;

    private final String operName;

    private int successNum = 0;
    private int failureNum = 0;
    private final StringBuilder successMsg = new StringBuilder();
    private final StringBuilder failureMsg = new StringBuilder();



    /**
     * excel 表头数据
     */
    private Map<Integer, String> headMap;
    /**
     * 导入成功的数据列表
     */
    private final List<MigrateUserImportVo> successList;
    /**
     * 导入异常的数据列表
     */
    private final List<String> errorList;
    /**
     * 当前行数
     */
    private int rowNum;

    public MigrateUserImportListener(Boolean isUpdateSupport) {
        String initPassword = SpringUtils.getBean(ISysConfigService.class).selectConfigByKey("sys.user.initPassword");
        this.sysUserMapper = SpringUtils.getBean(SysUserMapper.class);
        this.userService = SpringUtils.getBean(ISysUserService.class);
        this.password = BCrypt.hashpw(initPassword);
        this.isUpdateSupport = isUpdateSupport;
        this.operName = LoginHelper.getUsername();
        this.successList = Lists.newArrayList();
        this.errorList = Lists.newArrayList();
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        this.headMap = headMap;
        log.info("解析到一条表头数据: {}", JsonUtils.toJsonString(headMap));
    }

    @Override
    public void invoke(MigrateUserImportVo userVo, AnalysisContext context) {
        // 获取当前行数
        this.rowNum = context.readRowHolder().getRowIndex() + 1;

        // 验证是否存在这个用户
        SysUser user = sysUserMapper.selectOne(
            new QueryWrapper<SysUser>().lambda()
                .eq(SysUser::getDelFlag, UserConstants.USER_NORMAL)
                .and(wrapper -> wrapper
                    .eq(StrUtil.isNotBlank(userVo.getExternalSystemUserId()), SysUser::getExternalSystemUserId, userVo.getExternalSystemUserId())      // 条件1：uuid 匹配
                    .or()
                    .eq(StrUtil.isNotBlank(userVo.getUserName()), SysUser::getUserName, userVo.getUserName()) // 条件2：userName 匹配
                ));
//        try {
            if (ObjectUtil.isNull(user)) {
                user = BeanUtil.toBean(userVo, SysUser.class);
                ValidatorUtils.validate(user);
                user.setPassword(password);
                user.setCreateBy(operName);
                userService.insertUser(user);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、账号 ").append(user.getUserName()).append(" 导入成功");
                successList.add(userVo);
            } else if (isUpdateSupport) {
                Long userId = user.getUserId();
                user = BeanUtil.toBean(userVo, SysUser.class);
                user.setUserId(userId);
                ValidatorUtils.validate(user);
                userService.checkUserAllowed(user);
                userService.checkUserDataScope(user.getUserId());
                user.setUpdateBy(operName);
                userService.updateUser(user);
                successNum++;
                successMsg.append("<br/>").append(successNum).append("、账号 ").append(user.getUserName()).append(" 更新成功");
                successList.add(userVo);
            } else {
                String errorMessage = StrUtil.format("第{}行数据校验异常: 账号或uuid【{}】【{}】已存在<br/>", this.rowNum, userVo.getUserName(), userVo.getExternalSystemUserId());
                // 判断一下错误信息，防止重复的拼接异常信息
                if (!errorList.contains(errorMessage)) {
                    failureNum++;
                    failureMsg.append(errorMessage);
                    errorList.add(errorMessage);
                }

            }
//        } catch (Exception e) {
//            failureNum++;
//            String msg = "<br/>" + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
//            failureMsg.append(msg).append(e.getMessage());
//            log.error(msg, e);
//        }
    }

    /**
     * 处理异常
     *
     * @param exception ExcelDataConvertException
     * @param context   Excel 上下文
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        String errorMsg = null;
        if (exception instanceof ExcelDataConvertException) {
            // 如果是某一个单元格的转换异常 能获取到具体行号
            ExcelDataConvertException excelDataConvertException = (ExcelDataConvertException) exception;
            Integer columnIndex = excelDataConvertException.getColumnIndex();
            errorMsg = StrUtil.format("第{}行-第{}列-表头{}: 解析异常<br/>",
                this.rowNum, columnIndex + 1, headMap.get(columnIndex));
            if (log.isDebugEnabled()) {
                log.error(errorMsg);
            }
        }
        if (exception instanceof ConstraintViolationException) {
            ConstraintViolationException constraintViolationException = (ConstraintViolationException) exception;
            Set<ConstraintViolation<?>> constraintViolations = constraintViolationException.getConstraintViolations();
            String constraintViolationsMsg = StreamUtils.join(constraintViolations, ConstraintViolation::getMessage, ", ");
            errorMsg = StrUtil.format("第{}行数据校验异常: {}", this.rowNum, constraintViolationsMsg);
            if (log.isDebugEnabled()) {
                log.error(errorMsg);
            }
        }
        // 判断一下错误信息，防止重复的拼接异常信息
        if (errorMsg != null &&!errorList.contains(errorMsg)) {
            errorList.add(errorMsg);
        }
    }



    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("所有数据解析完成！");
    }

    @Override
    public ExcelResult<MigrateUserImportVo> getExcelResult() {
        return new ExcelResult<MigrateUserImportVo>() {

            @Override
            public String getAnalysis() {
                int successCount = successList.size();
                int errorCount = errorList.size();
                if (successCount == 0 && errorCount == 0) {
                    return "读取失败，未解析到数据";
                }
                else {
                    StringBuilder builder = new StringBuilder();
                    if (errorCount == 0) {
                        return StrUtil.format("恭喜您，全部读取成功！共{}条", successCount);
                    } else {
                        // 返回所有错误信息
                        if(successCount > 0){
                            builder.append(StrUtil.format("导入成功共计{}条。<br/>", successCount));
                        }
                        builder.append(StrUtil.format("导入失败共计{}条：<br/>", errorCount))
                            .append(StrUtil.join("<br/>", errorList));
                        throw new ServiceException(builder.toString());
                    }
                }
            }

            @Override
            public List<MigrateUserImportVo> getList() {
                return successList;
            }

            @Override
            public List<String> getErrorList() {
                return errorList;
            }
        };
    }
}
