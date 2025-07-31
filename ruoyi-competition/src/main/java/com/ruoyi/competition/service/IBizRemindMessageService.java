package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizRemindMessage;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.domain.bo.BizRemindMessageBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 消息提醒Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizRemindMessageService {

    /**
     * 查询消息提醒
     */
    BizRemindMessageVo queryById(Long id);

    /**
     * 查询消息提醒列表
     */
    TableDataInfo<BizRemindMessageVo> queryPageList(BizRemindMessageBo bo, PageQuery pageQuery);

    /**
     * 查询消息提醒列表
     */
    List<BizRemindMessageVo> queryList(BizRemindMessageBo bo);

    /**
     * 新增消息提醒
     */
    Boolean insertByBo(BizRemindMessageBo bo);

    /**
     * 修改消息提醒
     */
    Boolean updateByBo(BizRemindMessageBo bo);

    /**
     * 校验并批量删除消息提醒信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
