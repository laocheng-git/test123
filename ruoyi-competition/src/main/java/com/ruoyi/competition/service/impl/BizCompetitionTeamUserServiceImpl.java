package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizCompetitionTeamUser;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamUserBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamUserVo;
import com.ruoyi.competition.mapper.BizCompetitionTeamUserMapper;
import com.ruoyi.competition.service.IBizCompetitionTeamUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 参赛队伍成员Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@RequiredArgsConstructor
@Service
public class BizCompetitionTeamUserServiceImpl implements IBizCompetitionTeamUserService {

    private final BizCompetitionTeamUserMapper baseMapper;

    /**
     * 查询参赛队伍成员
     */
    @Override
    public BizCompetitionTeamUserVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询参赛队伍成员列表
     */
    @Override
    public TableDataInfo<BizCompetitionTeamUserVo> queryPageList(BizCompetitionTeamUserBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizCompetitionTeamUser> lqw = buildQueryWrapper(bo);
        Page<BizCompetitionTeamUserVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询参赛队伍成员列表
     */
    @Override
    public List<BizCompetitionTeamUserVo> queryList(BizCompetitionTeamUserBo bo) {
        LambdaQueryWrapper<BizCompetitionTeamUser> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizCompetitionTeamUser> buildQueryWrapper(BizCompetitionTeamUserBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizCompetitionTeamUser> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getTeamId() != null, BizCompetitionTeamUser::getTeamId, bo.getTeamId());
        lqw.like(StringUtils.isNotBlank(bo.getTeamName()), BizCompetitionTeamUser::getTeamName, bo.getTeamName());
        lqw.eq(bo.getUserId() != null, BizCompetitionTeamUser::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getUserName()), BizCompetitionTeamUser::getUserName, bo.getUserName());
        lqw.eq(bo.getLeader() != null, BizCompetitionTeamUser::getLeader, bo.getLeader());
        return lqw;
    }

    /**
     * 新增参赛队伍成员
     */
    @Override
    public Boolean insertByBo(BizCompetitionTeamUserBo bo) {
        BizCompetitionTeamUser add = BeanUtil.toBean(bo, BizCompetitionTeamUser.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean insert(BizCompetitionTeamUser add) {
        return  baseMapper.insert(add) > 0;
    }

    /**
     * 修改参赛队伍成员
     */
    @Override
    public Boolean updateByBo(BizCompetitionTeamUserBo bo) {
        BizCompetitionTeamUser update = BeanUtil.toBean(bo, BizCompetitionTeamUser.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizCompetitionTeamUser entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除参赛队伍成员
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 根据团队id查询参赛队伍成员列表
     *
     * @param teamId
     * @return
     */
    @Override
    public List<BizCompetitionTeamUserVo> selectVoListByTeamId(Long teamId) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<BizCompetitionTeamUser>().eq(BizCompetitionTeamUser::getTeamId, teamId));
    }
}
