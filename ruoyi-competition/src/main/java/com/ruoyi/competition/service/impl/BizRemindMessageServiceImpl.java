package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.BizRemindMessageBo;
import com.ruoyi.competition.domain.vo.BizRemindMessageVo;
import com.ruoyi.competition.domain.BizRemindMessage;
import com.ruoyi.competition.mapper.BizRemindMessageMapper;
import com.ruoyi.competition.service.IBizRemindMessageService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 消息提醒Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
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
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizRemindMessage> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getMessageContent()), BizRemindMessage::getMessageContent, bo.getMessageContent());
        lqw.eq(bo.getReadFlag() != null, BizRemindMessage::getReadFlag, bo.getReadFlag());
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
}
