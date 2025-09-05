package com.ruoyi.competition.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.competition.domain.BizRemindMessage;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.mapper.BizRemindMessageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * @author zhangyd
 */
@RequiredArgsConstructor
@Slf4j
@Repository
public class RemindMessageRepository {

    private final BizRemindMessageMapper baseMapper;

    public TableDataInfo<BizRemindMessageVo> myMessageList(Long readFlag, PageQuery pageQuery) {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return TableDataInfo.build();
        }
        LambdaQueryWrapper<BizRemindMessage> lqw = new LambdaQueryWrapper<>();
        lqw.eq(BizRemindMessage::getUserId, userId);
        lqw.eq(readFlag!=null,BizRemindMessage::getReadFlag, readFlag);
        lqw.orderByDesc(BizRemindMessage::getCreateTime);
        Page<BizRemindMessageVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    public Boolean readMsg(Long id) {
        BizRemindMessageVo bizRemindMessageVo = baseMapper.selectVoById(id);
        if (bizRemindMessageVo == null) {
            throw new ValidateParamException("消息不存在");
        }
        Long userId = bizRemindMessageVo.getUserId();
        if (!userId.equals(LoginHelper.getUserId())) {
            throw new ValidateParamException("无权限");
        }
        return baseMapper.update(null, new LambdaUpdateWrapper<BizRemindMessage>()
            .set(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.YES.getCode())
            .eq(BizRemindMessage::getId, id))>0;
    }

    public Boolean readAllMsg() {
        return baseMapper.update(null, new LambdaUpdateWrapper<BizRemindMessage>()
            .set(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.YES.getCode())
            .eq(BizRemindMessage::getUserId, LoginHelper.getUserId())
            .eq(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.NO.getCode()))>0;
    }
}
