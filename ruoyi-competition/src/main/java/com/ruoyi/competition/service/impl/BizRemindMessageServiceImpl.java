package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizRemindMessage;
import com.ruoyi.competition.domain.bo.BizRemindMessageBo;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.enums.CommonYesOrNoEnum;
import com.ruoyi.competition.enums.CompetitionRemindModuleEnum;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.mapper.BizRemindMessageMapper;
import com.ruoyi.competition.service.IBizRemindMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 消息提醒Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BizRemindMessageServiceImpl implements IBizRemindMessageService {

    private final BizRemindMessageMapper baseMapper;

    /**
     * 查询消息提醒
     */
    @Override
    public BizRemindMessageVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询消息提醒列表
     */
    @Override
    public TableDataInfo<BizRemindMessageVo> queryPageList(BizRemindMessageBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizRemindMessage> lqw = buildQueryWrapper(bo);
        Page<BizRemindMessageVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询消息提醒列表
     */
    @Override
    public List<BizRemindMessageVo> queryList(BizRemindMessageBo bo) {
        LambdaQueryWrapper<BizRemindMessage> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizRemindMessage> buildQueryWrapper(BizRemindMessageBo bo) {
        LambdaQueryWrapper<BizRemindMessage> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getMessageContent()), BizRemindMessage::getMessageContent, bo.getMessageContent());
        lqw.eq(bo.getReadFlag() != null, BizRemindMessage::getReadFlag, bo.getReadFlag());
        lqw.eq(bo.getBizType() != null, BizRemindMessage::getBizType, bo.getBizType());
        lqw.eq(bo.getBizId() != null, BizRemindMessage::getBizId, bo.getBizId());
        lqw.eq(bo.getUserId() != null, BizRemindMessage::getUserId, bo.getUserId());
        return lqw;
    }

    /**
     * 新增消息提醒
     */
    @Override
    public Boolean insertByBo(BizRemindMessageBo bo) {
        BizRemindMessage add = BeanUtil.toBean(bo, BizRemindMessage.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean addRemind(Long moduleId, String title, String messageContent, Long userId) {
        try {
            BizRemindMessage remind = new BizRemindMessage()
                .setModuleId(moduleId)
                .setModuleName(CompetitionRemindModuleEnum.getMessageByCode(moduleId))
                .setTitle(title)
                .setDelFlag(DelFlagEnum.NORMAL.getCode())
                .setReadFlag(CommonYesOrNoEnum.NO.getCode())
                .setMessageContent(messageContent)
                .setUserId(userId);

            LoginUser loginUser = LoginHelper.getLoginUser();
            remind.setCreateBy(loginUser.getUsername());
            remind.setCreateTime(new Date());
            return baseMapper.insert(remind) > 0;
        } catch (Exception e) {
            log.error("发送消息失败");
        }
        return true;
    }

    /**
     * 修改消息提醒
     */
    @Override
    public Boolean updateByBo(BizRemindMessageBo bo) {
        BizRemindMessage update = BeanUtil.toBean(bo, BizRemindMessage.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizRemindMessage entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除消息提醒
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    public TableDataInfo<BizRemindMessageVo> myMessageList(Long readFlag, PageQuery pageQuery) {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return TableDataInfo.build();
        }
        BizRemindMessageBo bo = new BizRemindMessageBo();
        bo.setUserId(userId);
        bo.setReadFlag(readFlag);
        LambdaQueryWrapper<BizRemindMessage> lqw = buildQueryWrapper(bo);
        lqw.orderByDesc(BizRemindMessage::getCreateTime);
        Page<BizRemindMessageVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public Boolean readMsg(Long id) {

        BizRemindMessageVo bizRemindMessageVo = baseMapper.selectVoById(id);
        if (bizRemindMessageVo == null) {
            throw new RuntimeException("消息不存在");
        }
        Long userId = bizRemindMessageVo.getUserId();
        if (!userId.equals(LoginHelper.getUserId())) {
            throw new RuntimeException("无权限");
        }
        return baseMapper.update(null, new LambdaUpdateWrapper<BizRemindMessage>()
            .set(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.YES.getCode())
            .eq(BizRemindMessage::getId, id))>0;
    }

    @Override
    public Boolean readAllMsg() {
        return baseMapper.update(null, new LambdaUpdateWrapper<BizRemindMessage>()
            .set(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.YES.getCode())
            .eq(BizRemindMessage::getUserId, LoginHelper.getUserId())
            .eq(BizRemindMessage::getReadFlag, CommonYesOrNoEnum.NO.getCode()))>0;
    }
}
