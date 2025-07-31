package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.domain.vo.DdioPushMessageVo;

/**
 * @description:
 * @author: zhanglj
 * @create: 2025-06-04 9:58
 */
public interface  ISyncDataMessage {

    /**
     * 通知第三方
     */
    void noticeOther();

    /**
     * 获取平台ddio token
     */
   String platformDdioGetToken();

    /**
     * 给平台ddio 推送消息
     */
    void platformDdioPushMessage(String param);


    /**
     * 获取部门信息进行推送
     * @param dept
     */
   void getSysDeptPullMessage(SysDept dept, Integer type) ;


    /**
     * 获取部门信息进行推送
     * @param user
     */
    void getSysUserPullMessage(SysUser user, Integer type) ;
}
