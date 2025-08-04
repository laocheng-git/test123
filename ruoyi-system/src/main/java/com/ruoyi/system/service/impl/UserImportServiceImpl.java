package com.ruoyi.system.service.impl;

import cn.dev33.satoken.secure.BCrypt;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.vo.MigrateUserImportVo;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.service.UserImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Auther: rj
 * @Date: 2025/03/11/18:25
 * @Description:
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserImportServiceImpl implements UserImportService {

    private final ISysUserService sysUserService;

    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importUserData(List<MigrateUserImportVo> userList) {
        for (MigrateUserImportVo userData : userList) {
            if(StrUtil.isEmpty(userData.getPassword())){
                userData.setPassword("123456");
            }
            // 检查 uuid user_name 是否已存在
            List<SysUser> existingUsers = sysUserMapper.selectList(
                new QueryWrapper<SysUser>().lambda()
                    .eq(SysUser::getDelFlag, UserConstants.USER_NORMAL)
                    .and(wrapper -> wrapper
                        .eq(SysUser::getExternalSystemUserId, userData.getExternalSystemUserId())      // 条件1：uuid 匹配
                        .or()
                        .eq(SysUser::getUserName, userData.getUserName()) // 条件2：userName 匹配
                    ));
            // 处理查询结果
            if (!existingUsers.isEmpty()) {
                if (existingUsers.size() > 1) {
                    // 如果查询到多条数据，记录日志或抛出异常
                    log.warn("查询到多条用户数据: uuid={}, userName={}", userData.getExternalSystemUserId(), userData.getUserName());
//                    throw new RuntimeException("查询到多条用户数据");
                    return;
                }
                // 处理冲突：覆盖或跳过
                handleConflict(userData, existingUsers.get(0));
            }else {
                SysUser user = new SysUser();
                user.setUserName(userData.getUserName());
                user.setNickName(userData.getNickName());
                user.setPassword(BCrypt.hashpw(userData.getPassword())); // 加密密码
                user.setPhoneNumber(userData.getPhoneNumber());
                user.setSex(userData.getSex());
                user.setCreateTime(new Date()); // 设置创建时间
                //新增字段
                user.setExternalSystemUserId(userData.getExternalSystemUserId()); // 设置外部系统用户ID
                // 插入用户数据
                sysUserService.insertUser(user);
            }

        }
    }

    private void handleConflict(MigrateUserImportVo userData,SysUser existingUserByUuid) {
        // 根据业务需求选择覆盖或跳过
        if (shouldOverwrite()) {
            // 覆盖现有用户
            updateUser(existingUserByUuid, userData);
        } else {
            // 跳过冲突用户
            log.warn("跳过冲突用户: user_name={}, uuid={}", userData.getUserName(), userData.getExternalSystemUserId());
        }
    }

    private void updateUser(SysUser existingUser, MigrateUserImportVo userData) {
        if(ObjectUtil.isNull(existingUser)){
            log.error("UserImportServiceImpl 导入暂无需要覆盖的数据");
            return;
        }
        existingUser.setNickName(userData.getNickName());
        existingUser.setPassword(BCrypt.hashpw(userData.getPassword())); // 加密密码
//        existingUser.setEmail(userData.getEmail());
        existingUser.setPhoneNumber(userData.getPhoneNumber());
        existingUser.setSex(userData.getSex());
//        existingUser.setStatus(userData.getStatus());
        existingUser.setUpdateTime(new Date());
        sysUserService.updateUser(existingUser);
    }

    // 根据业务需求决定是否覆盖 默认true是覆盖
    private boolean shouldOverwrite() {
        return false; // 或 false
    }

}
