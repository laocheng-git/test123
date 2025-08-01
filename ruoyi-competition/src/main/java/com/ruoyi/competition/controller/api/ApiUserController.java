package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.service.UserService;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户Controller", description = "用户")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
public class ApiUserController extends BaseController {

    private final ISysUserService userService;


    /**
     * 用户中心详情
     * @param userId
     * @return
     */
    @GetMapping("/{userId}")
    public R<SysUser> getUserInfo(@PathVariable Long userId) {
        return R.ok(userService.selectUserById(userId));
    }

    /**
     * 用户信息编辑
     * @param apiUserEditBo
     * @return
     */
    @PostMapping("/editUser")
    public R<Void> editUser(@RequestBody ApiUserReqBo.ApiUserEditBo apiUserEditBo) {
        SysUser sysUser = userService.selectUserById(apiUserEditBo.getUserId());
        if (sysUser == null) {
            return R.fail("用户不存在");
        }

        sysUser.setTechnicalAdvantage(apiUserEditBo.getTechnicalAdvantage());
        sysUser.setFieldAdvantage(apiUserEditBo.getFieldAdvantage());
        return toAjax(userService.updateUser(sysUser));
    }


    // 相关赛事


    // 提交模型


    // 查询模型成绩


    // todo:在线开发


    // todo:下载赛事资料


    // 赛事收藏列表


    // 评论收藏列表

}
