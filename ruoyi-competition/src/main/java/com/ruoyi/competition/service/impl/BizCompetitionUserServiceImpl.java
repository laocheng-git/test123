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
import com.ruoyi.competition.domain.bo.BizCompetitionUserBo;
import com.ruoyi.competition.domain.vo.BizCompetitionUserVo;
import com.ruoyi.competition.domain.BizCompetitionUser;
import com.ruoyi.competition.mapper.BizCompetitionUserMapper;
import com.ruoyi.competition.service.IBizCompetitionUserService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 赛事和人员关系Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionUserServiceImpl implements IBizCompetitionUserService {

    private final BizCompetitionUserMapper baseMapper;

    /**
     * 查询赛事和人员关系
     */
    @Override
    public BizCompetitionUserVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事和人员关系列表
     */
    @Override
    public TableDataInfo<BizCompetitionUserVo> queryPageList(BizCompetitionUserBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionUser> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionUserVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事和人员关系列表
     */
    @Override
    public List<BizCompetitionUserVo> queryList(BizCompetitionUserBo bo) {
        LambdaQueryWrapper<BizCompetitionUser> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionUser> buildQueryWrapper(BizCompetitionUserBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionUser> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getTeamId() != null, BizCompetitionUser::getTeamId, bo.getTeamId());
        lqw.eq(bo.getUserId() != null, BizCompetitionUser::getUserId, bo.getUserId());
        lqw.eq(bo.getUserType() != null, BizCompetitionUser::getUserType, bo.getUserType());
        return lqw;
    }

    /**
     * 新增赛事和人员关系
     */
    @Override
    public Boolean insertByBo(BizCompetitionUserBo bo) {
        BizCompetitionUser add = BeanUtil.toBean(bo, BizCompetitionUser.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事和人员关系
     */
    @Override
    public Boolean updateByBo(BizCompetitionUserBo bo) {
        BizCompetitionUser update = BeanUtil.toBean(bo, BizCompetitionUser.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionUser entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事和人员关系
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
