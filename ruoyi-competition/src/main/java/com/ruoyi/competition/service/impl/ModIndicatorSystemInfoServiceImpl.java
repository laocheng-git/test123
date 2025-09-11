package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.ModIndicatorInfo;
import com.ruoyi.competition.domain.bo.ModIndicatorInfoBo;
import com.ruoyi.competition.domain.vo.ModIndicatorInfoVo;
import com.ruoyi.competition.enums.DelFlagEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.mapper.ModIndicatorInfoMapper;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.math.raw.Mod;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.ModIndicatorSystemInfoBo;
import com.ruoyi.competition.domain.vo.ModIndicatorSystemInfoVo;
import com.ruoyi.competition.domain.ModIndicatorSystemInfo;
import com.ruoyi.competition.mapper.ModIndicatorSystemInfoMapper;
import com.ruoyi.competition.service.IModIndicatorSystemInfoService;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 模型遴选指标体系Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@RequiredArgsConstructor
@Service
public class ModIndicatorSystemInfoServiceImpl implements IModIndicatorSystemInfoService {

    private final ModIndicatorSystemInfoMapper baseMapper;
    private final ModIndicatorInfoMapper modIndicatorInfoMapper;

    /**
     * 查询模型遴选指标体系
     */
    @Override
    public ModIndicatorSystemInfoVo queryById(Long id){
        ModIndicatorSystemInfoVo modIndicatorSystemInfoVo = baseMapper.selectVoById(id);
        List<ModIndicatorInfoVo> modIndicatorInfoVoList = modIndicatorInfoMapper.selectVoList(new LambdaQueryWrapper<ModIndicatorInfo>()
            .in(ModIndicatorInfo::getIndicatorSystemId, id)
        );
        modIndicatorSystemInfoVo.setModIndicatorInfoVoList(modIndicatorInfoVoList);

        return modIndicatorSystemInfoVo;
    }

    /**
     * 查询模型遴选指标体系列表
     */
    @Override
    public TableDataInfo<ModIndicatorSystemInfoVo> queryPageList(ModIndicatorSystemInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ModIndicatorSystemInfo> lqw = buildQueryWrapper(bo);
        Page<ModIndicatorSystemInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询模型遴选指标体系列表
     */
    @Override
    public List<ModIndicatorSystemInfoVo> queryList(ModIndicatorSystemInfoBo bo) {
        LambdaQueryWrapper<ModIndicatorSystemInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<ModIndicatorSystemInfo> buildQueryWrapper(ModIndicatorSystemInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<ModIndicatorSystemInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getIndicatorSystemName()), ModIndicatorSystemInfo::getIndicatorSystemName, bo.getIndicatorSystemName());
        lqw.eq(bo.getState() != null, ModIndicatorSystemInfo::getState, bo.getState());
        return lqw;
    }

    /**
     * 新增模型遴选指标体系
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(ModIndicatorSystemInfoBo bo) {
        ModIndicatorSystemInfo add = BeanUtil.toBean(bo, ModIndicatorSystemInfo.class);
        add.setState(IndicatorSystemStatusEnum.NOT_APPLY.getCode())     //默认状态：未应用
            .setDelFlag(DelFlagEnum.NORMAL.getCode())
            .setCreateBy(LoginHelper.getUsername())
            .setCreateTime(new Date());
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
            List<ModIndicatorInfoBo> modIndicatorInfoBoList = bo.getModIndicatorInfoBoList();
            List<ModIndicatorInfo> modIndicatorInfoList = new ArrayList<>();
            if(!modIndicatorInfoBoList.isEmpty()){
                modIndicatorInfoBoList.forEach(item -> {
                    item.setIndicatorSystemId(add.getId());     //关联指标体系id
                    ModIndicatorInfo modIndicatorInfo = BeanUtil.toBean(item, ModIndicatorInfo.class);
                    modIndicatorInfo.setDelFlag(DelFlagEnum.NORMAL.getCode())
                        .setCreateBy(LoginHelper.getUsername())
                        .setCreateTime(new Date());
                    modIndicatorInfoList.add(modIndicatorInfo);
                });
                modIndicatorInfoMapper.insertBatch(modIndicatorInfoList);
            }
        }
        return flag;
    }

    /**
     * 修改模型遴选指标体系
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(ModIndicatorSystemInfoBo bo) {
        ModIndicatorSystemInfoVo modIndicatorSystemInfoVo = baseMapper.selectVoById(bo.getId());
        if(Objects.equals(modIndicatorSystemInfoVo.getState(), IndicatorSystemStatusEnum.APPLYING.getCode())){
            throw new RuntimeException("当前指标体系应用中不可修改。");
        }
        ModIndicatorSystemInfo update = BeanUtil.toBean(bo, ModIndicatorSystemInfo.class);
        update.setUpdateBy(LoginHelper.getUsername())
                .setUpdateTime(new Date());
        validEntityBeforeSave(update);
        boolean flag = baseMapper.updateById(update) > 0;
        if (flag) {
            modIndicatorInfoMapper.delete(new LambdaQueryWrapper<ModIndicatorInfo>().eq(ModIndicatorInfo::getIndicatorSystemId, update.getId()));
            List<ModIndicatorInfoBo> modIndicatorInfoBoList = bo.getModIndicatorInfoBoList();
            List<ModIndicatorInfo> addList = new ArrayList<>();
            if(!modIndicatorInfoBoList.isEmpty()){
                modIndicatorInfoBoList.forEach(item -> {
                    item.setIndicatorSystemId(update.getId());     //关联指标体系id
                    ModIndicatorInfo modIndicatorInfo = BeanUtil.toBean(item, ModIndicatorInfo.class);
                    modIndicatorInfo.setDelFlag(DelFlagEnum.NORMAL.getCode())
                        .setCreateBy(LoginHelper.getUsername())
                        .setCreateTime(new Date());
                    addList.add(modIndicatorInfo);
                });
                if(!addList.isEmpty()){
                    modIndicatorInfoMapper.insertBatch(addList);
                }
            }
        }
        return flag;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(ModIndicatorSystemInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除模型遴选指标体系
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(ids.isEmpty()){
            throw new RuntimeException("请选择要删除的数据。");
        }
        modIndicatorInfoMapper.delete(new LambdaQueryWrapper<ModIndicatorInfo>()
            .in(ModIndicatorInfo::getIndicatorSystemId, ids));
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 应用模型遴选指标体系
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean applayIndicatorSystem(Long id) {
        ModIndicatorSystemInfo modIndicatorSystemInfo = baseMapper.selectOne(
            new LambdaQueryWrapper<ModIndicatorSystemInfo>()
                .eq(ModIndicatorSystemInfo::getState, 1L)//应用状态
                .last("LIMIT 1")
        );
        if(modIndicatorSystemInfo != null){
            ModIndicatorSystemInfo modIndicatorSystemInfoOld = new ModIndicatorSystemInfo();
            modIndicatorSystemInfoOld.setId(modIndicatorSystemInfo.getId())
                .setState(0L)//未应用
                .setUpdateBy(LoginHelper.getUsername())
                .setUpdateTime(new Date());
            baseMapper.updateById(modIndicatorSystemInfoOld);
        }
        ModIndicatorSystemInfo modIndicatorSystemInfoNew = new ModIndicatorSystemInfo();
        modIndicatorSystemInfoNew.setId(id)
            .setState(1L)
            .setUpdateBy(LoginHelper.getUsername())
            .setUpdateTime(new Date());
        return baseMapper.updateById(modIndicatorSystemInfoNew) > 0;
    }
}
