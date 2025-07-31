package com.ruoyi.web.controller.system;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.EmailLoginBody;
import com.ruoyi.common.core.domain.model.LoginBody;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.SmsLoginBody;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtils;
import com.ruoyi.system.domain.vo.RouterVo;
import com.ruoyi.system.service.ISysMenuService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.SysLoginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 登录验证
 *
 * @author Lion Li
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
public class SysLoginController {

    private final SysLoginService loginService;
    private final ISysMenuService menuService;
    private final ISysUserService userService;

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @SaIgnore
    @PostMapping("/login")
    public R<Map<String, Object>> login(@Validated @RequestBody LoginBody loginBody) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
            loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return R.ok(ajax);
    }

    /**
     * 短信登录
     *
     * @param smsLoginBody 登录信息
     * @return 结果
     */
    @SaIgnore
    @PostMapping("/smsLogin")
    public R<Map<String, Object>> smsLogin(@Validated @RequestBody SmsLoginBody smsLoginBody) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.smsLogin(smsLoginBody.getPhonenumber(), smsLoginBody.getSmsCode());
        ajax.put(Constants.TOKEN, token);
        return R.ok(ajax);
    }

    /**
     * 邮件登录
     *
     * @param body 登录信息
     * @return 结果
     */
    @PostMapping("/emailLogin")
    public R<Map<String, Object>> emailLogin(@Validated @RequestBody EmailLoginBody body) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.emailLogin(body.getEmail(), body.getEmailCode());
        ajax.put(Constants.TOKEN, token);
        return R.ok(ajax);
    }

    /**
     * 小程序登录(示例)
     *
     * @param xcxCode 小程序code
     * @return 结果
     */
    @SaIgnore
    @PostMapping("/xcxLogin")
    public R<Map<String, Object>> xcxLogin(@NotBlank(message = "{xcx.code.not.blank}") String xcxCode) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.xcxLogin(xcxCode);
        ajax.put(Constants.TOKEN, token);
        return R.ok(ajax);
    }

    /**
     * 退出登录
     */
    @SaIgnore
    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        loginService.logout();
        String authorization = request.getHeader("Authorization");
        if (StringUtils.isEmpty(authorization)){
            authorization = request.getHeader("authorization");
        }
        if (StringUtils.isNotEmpty(authorization)){
            RedisUtils.deleteObject("getInfo:"+authorization);
            RedisUtils.deleteObject("isLogin:"+authorization);
            RedisUtils.deleteObject("addInterceptors:"+authorization);
        }

        return R.ok("退出成功");
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public R<Map<String, Object>> getInfo(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (StringUtils.isEmpty(authorization)){
            authorization = request.getHeader("authorization");
        }
        if (StringUtils.isNotEmpty(authorization)){
            log.info("getInfo--authorization:"+authorization);
            Map<String, Object> ajax =RedisUtils.getCacheObject("getInfo:"+authorization);
            log.info("getInfo--ajax:"+ajax+"--authorization:"+authorization);
            if (Objects.nonNull(ajax) && !ajax.isEmpty()){
                return R.ok(ajax);
            }
        }

        // 获取锁实例
        RLock lock = RedisUtils.getClient().getLock("myLockGetInfo:"+ authorization);

        try {
            // 尝试获取锁，等待时间10秒，锁定时间30秒
            boolean isLocked = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (isLocked) {
                // 执行业务逻辑
                // ...
                Map<String, Object> ajax =RedisUtils.getCacheObject("getInfo:"+authorization);
                if (Objects.nonNull(ajax) && !ajax.isEmpty()){
                    log.info("用户信息缓存已存在，直接返回缓存信息:"+ajax);
                    return R.ok(ajax);
                }

                LoginUser loginUser = LoginHelper.getLoginUser();
                SysUser user = userService.selectUserById(loginUser.getUserId());
                ajax = new HashMap<>();
                ajax.put("user", user);
                ajax.put("roles", loginUser.getRolePermission());
                ajax.put("permissions", loginUser.getMenuPermission());
                RedisUtils.setCacheObject("getInfo:"+authorization,ajax, Duration.ofHours(1));
                return R.ok(ajax);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            return R.fail("获取用户信息失败");
            // 处理中断异常
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return R.fail("获取用户信息失败");
    }


    /**
     * 获取用户部门验证
     *
     * @return 用户信息
     */
    @GetMapping("getUserDeptAuth")
    public R<Map<String, Object>> getUserDeptAuth() {
        LoginUser loginUser = LoginHelper.getLoginUser();
        SysUser user = userService.selectUserById(loginUser.getUserId());
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("user", user);
        ajax.put("roles", loginUser.getRolePermission());
        ajax.put("permissions", loginUser.getMenuPermission());
        Map<String, Object> userMap = userService.getUserData(loginUser.getUserId());
        ajax.putAll(userMap);
        return R.ok(ajax);
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public R<List<RouterVo>> getRouters() {
        Long userId = LoginHelper.getUserId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return R.ok(menuService.buildMenus(menus));
    }

    /**
     * 判断用户是否登录
     * @author zhum
     * @date 2024/9/20 14:35
     * @param
     * @return com.ruoyi.common.core.domain.R<java.util.Map<java.lang.String,java.lang.Object>>
     */
    @SaIgnore
    @GetMapping("/isLogin")
    public R<Map<String, Object>> isLogin(HttpServletRequest request) {

        String authorization = request.getHeader("Authorization");
        if (StringUtils.isEmpty(authorization)){
            authorization = request.getHeader("authorization");
        }
        if (StringUtils.isNotEmpty(authorization)){
            log.info("isLogin--authorization:"+authorization);
            Map<String, Object> ajax = RedisUtils.getCacheObject("isLogin:"+authorization);
            log.info("isLogin--ajax:"+ajax+"--authorization:"+authorization);
            if (Objects.nonNull(ajax) && !ajax.isEmpty()){
                return R.ok(ajax);
            }
        }

        RLock lock = RedisUtils.getClient().getLock("myLockIsLogin:"+authorization);

        try {
            // 尝试获取锁，等待时间10秒，锁定时间30秒
            boolean isLocked = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (isLocked) {
                Map<String, Object> ajax = RedisUtils.getCacheObject("isLogin:"+authorization);
                if (Objects.nonNull(ajax) && !ajax.isEmpty()){
                    return R.ok(ajax);
                }

                ajax = new HashMap<>();
                ajax.put("tokenName", "satoken");
                ajax.put("tokenValue", "");
                ajax.put("isLogin", false);

                if (StpUtil.isLogin()) {
                    ajax.put("tokenValue", StpUtil.getTokenValue());
                    ajax.put("isLogin", true);
                    RedisUtils.setCacheObject("isLogin:"+authorization, ajax, Duration.ofHours(1));
                }
                return R.ok(ajax);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
            return R.fail("查询失败");
            // 处理中断异常
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return R.fail("查询失败");
    }
}
