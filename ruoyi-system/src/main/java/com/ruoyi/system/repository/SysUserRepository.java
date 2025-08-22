package com.ruoyi.system.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;


@RequiredArgsConstructor
@Repository
public class SysUserRepository {

    private final SysUserMapper baseMapper;

    public List<SysUser> selectUserListByIds(List<Long> userIdList) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<SysUser>().in(SysUser::getUserId, userIdList));
    }

    public SysUser selectById(Long userId) {
        return baseMapper.selectById(userId);
    }

    public BizSysUserVo getBizSysUserVoByAccount(String account, boolean containSelfFlag) {
        SysUser sysUser = baseMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getAccount, account).last("limit 1"));
        if (ObjectUtil.isNull(sysUser)) {
            return null;
        }
        Long userId = LoginHelper.getUserId();
        if (sysUser.getUserId().equals(userId) && !containSelfFlag) {
            return null;
        }
        return BeanUtil.toBean(sysUser, BizSysUserVo.class);
    }

    public int updateById(SysUser sysUser) {
        return baseMapper.updateById(sysUser);
    }
}
