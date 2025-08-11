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
import com.ruoyi.competition.domain.bo.NeeTemplateInfoBo;
import com.ruoyi.competition.domain.vo.NeeTemplateInfoVo;
import com.ruoyi.competition.domain.NeeTemplateInfo;
import com.ruoyi.competition.mapper.NeeTemplateInfoMapper;
import com.ruoyi.competition.service.INeeTemplateInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求模板Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class NeeTemplateInfoServiceImpl implements INeeTemplateInfoService {

    private final NeeTemplateInfoMapper baseMapper;

    /**
     * 查询需求模板
     */
    @Override
    public NeeTemplateInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求模板列表
     */
    @Override
    public TableDataInfo<NeeTemplateInfoVo> queryPageList(NeeTemplateInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeTemplateInfo> lqw = buildQueryWrapper(bo);
        Page<NeeTemplateInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求模板列表
     */
    @Override
    public List<NeeTemplateInfoVo> queryList(NeeTemplateInfoBo bo) {
        LambdaQueryWrapper<NeeTemplateInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeTemplateInfo> buildQueryWrapper(NeeTemplateInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeTemplateInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getTemplateName()), NeeTemplateInfo::getTemplateName, bo.getTemplateName());
        lqw.eq(StringUtils.isNotBlank(bo.getDemandType()), NeeTemplateInfo::getDemandType, bo.getDemandType());
        lqw.eq(StringUtils.isNotBlank(bo.getBelongingField()), NeeTemplateInfo::getBelongingField, bo.getBelongingField());
        return lqw;
    }

    /**
     * 新增需求模板
     */
    @Override
    public Boolean insertByBo(NeeTemplateInfoBo bo) {
        NeeTemplateInfo add = BeanUtil.toBean(bo, NeeTemplateInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求模板
     */
    @Override
    public Boolean updateByBo(NeeTemplateInfoBo bo) {
        NeeTemplateInfo update = BeanUtil.toBean(bo, NeeTemplateInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeTemplateInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求模板
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
