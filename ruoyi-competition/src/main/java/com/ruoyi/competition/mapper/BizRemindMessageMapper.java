package com.ruoyi.competition.mapper;

import com.ruoyi.common.core.mapper.BaseMapperPlus;
import com.ruoyi.competition.domain.BizRemindMessage;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息提醒Mapper接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Mapper
public interface BizRemindMessageMapper extends BaseMapperPlus<BizRemindMessageMapper, BizRemindMessage, BizRemindMessageVo> {

}
