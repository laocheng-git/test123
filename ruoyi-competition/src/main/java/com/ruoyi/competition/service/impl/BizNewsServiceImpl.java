package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.domain.BizNews;
import com.ruoyi.competition.domain.bo.BizNewsBo;
import com.ruoyi.competition.domain.bo.BizNewsInvalidBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizNewsVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.NewsStatusEnum;
import com.ruoyi.competition.enums.PublishScopeEnum;
import com.ruoyi.competition.mapper.BizNewsMapper;
import com.ruoyi.competition.service.IBizNewsService;
import com.ruoyi.competition.service.IProxyCompetitionApi;
import com.ruoyi.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 赛事新闻Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-30
 */
@RequiredArgsConstructor
@Service
public class BizNewsServiceImpl implements IBizNewsService {

    private final BizNewsMapper baseMapper;
    private final SysUserRepository userRepository;
    private final IProxyCompetitionApi proxyCompetitionApi;


    /**
     * 查询赛事新闻
     */
    @Override
    public BizNewsVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询赛事新闻列表
     */
    @Override
    public TableDataInfo<BizNewsVo> queryPageList(BizNewsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BizNews> lqw = buildQueryWrapper(bo);
        Page<BizNewsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询赛事新闻列表
     */
    @Override
    public List<BizNewsVo> queryList(BizNewsBo bo) {
        LambdaQueryWrapper<BizNews> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<BizNews> buildQueryWrapper(BizNewsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<BizNews> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getNewsName()), BizNews::getNewsName, bo.getNewsName());
        lqw.eq(bo.getBelongCompetitionId() != null, BizNews::getBelongCompetitionId, bo.getBelongCompetitionId());
        lqw.like(StringUtils.isNotBlank(bo.getBelongCompetitionName()), BizNews::getBelongCompetitionName, bo.getBelongCompetitionName());
        lqw.eq(bo.getViewNum() != null, BizNews::getViewNum, bo.getViewNum());
        lqw.eq(bo.getPublishTime() != null, BizNews::getPublishTime, bo.getPublishTime());
        lqw.eq(bo.getStatus() != null, BizNews::getStatus, bo.getStatus());
        lqw.orderByDesc(BizNews::getPublishTime);
        return lqw;
    }

    /**
     * 新增赛事新闻
     */
    @Override
    public Boolean insertByBo(BizNewsBo bo) {
        LoginUser loginUser = LoginHelper.getLoginUser();
        BizNews add = BeanUtil.toBean(bo, BizNews.class);
        validEntityBeforeSave(add);
        // 状态
        add.setStatus(NewsStatusEnum.RELEASE.getCode());
        add.setDelFlag(DelFlagEnum.NORMAL.getCode());
        add.setViewNum(0L);
        add.setPublishTime(new Date());
        add.setCreateBy(loginUser.getUsername());
        add.setCreateTime(new Date());

        BizCompetitionInfoVo bizCompetitionInfoVo = proxyCompetitionApi.queryById(bo.getBelongCompetitionId());
        if (bizCompetitionInfoVo==null) {
            throw new ValidateParamException("赛事信息不存在");
        }
        add.setBelongCompetitionName(bizCompetitionInfoVo.getCompetitionName());
        add.setCompetitionScopeId(bizCompetitionInfoVo.getPublishScopeId());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改赛事新闻
     */
    @Override
    public Boolean updateByBo(BizNewsBo bo) {
        BizNews update = BeanUtil.toBean(bo, BizNews.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(BizNews entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除赛事新闻
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }

        for (Long id : ids) {
            BizNewsVo bizNewsVo = baseMapper.selectVoById(id);
            if (!bizNewsVo.getStatus().equals(NewsStatusEnum.INVALID.getCode())) {
                throw new ValidateParamException("请先作废该新闻【"+id+"】");
            }
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 作废赛事新闻
     *
     * @param bo
     * @return
     */
    @Override
    public Boolean invalid(BizNewsInvalidBo bo) {
        BizNews update = BeanUtil.toBean(bo, BizNews.class);
        update.setStatus(NewsStatusEnum.INVALID.getCode());
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public List<BizNewsVo> queryApiList(BizNewsBo bizNewsBo) {
        LambdaQueryWrapper<BizNews> lqw = buildQueryWrapper(bizNewsBo);
        Long userId = LoginHelper.getUserId();
        // 未登录状态
        if (userId==null) {
            lqw.eq(BizNews::getCompetitionScopeId, PublishScopeEnum.GK.getCode());
        } else {
            SysUser sysUser = userRepository.selectById(userId);
            lqw.le(BizNews::getCompetitionScopeId, sysUser.getSecretLevel());
        }
        return baseMapper.selectVoList(lqw);
    }
}
