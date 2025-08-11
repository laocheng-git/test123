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
import com.ruoyi.competition.domain.bo.NeeFileInfoBo;
import com.ruoyi.competition.domain.vo.NeeFileInfoVo;
import com.ruoyi.competition.domain.NeeFileInfo;
import com.ruoyi.competition.mapper.NeeFileInfoMapper;
import com.ruoyi.competition.service.INeeFileInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求文件Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@RequiredArgsConstructor
@Service
public class NeeFileInfoServiceImpl implements INeeFileInfoService {

    private final NeeFileInfoMapper baseMapper;

    /**
     * 查询需求文件
     */
    @Override
    public NeeFileInfoVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求文件列表
     */
    @Override
    public TableDataInfo<NeeFileInfoVo> queryPageList(NeeFileInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeFileInfo> lqw = buildQueryWrapper(bo);
        Page<NeeFileInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求文件列表
     */
    @Override
    public List<NeeFileInfoVo> queryList(NeeFileInfoBo bo) {
        LambdaQueryWrapper<NeeFileInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeFileInfo> buildQueryWrapper(NeeFileInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeFileInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getDemandId() != null, NeeFileInfo::getDemandId, bo.getDemandId());
        lqw.eq(StringUtils.isNotBlank(bo.getFileType()), NeeFileInfo::getFileType, bo.getFileType());
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), NeeFileInfo::getFileName, bo.getFileName());
        lqw.eq(StringUtils.isNotBlank(bo.getFilePath()), NeeFileInfo::getFilePath, bo.getFilePath());
        lqw.eq(StringUtils.isNotBlank(bo.getFileSuffix()), NeeFileInfo::getFileSuffix, bo.getFileSuffix());
        lqw.eq(StringUtils.isNotBlank(bo.getUpdateBu()), NeeFileInfo::getUpdateBu, bo.getUpdateBu());
        return lqw;
    }

    /**
     * 新增需求文件
     */
    @Override
    public Boolean insertByBo(NeeFileInfoBo bo) {
        NeeFileInfo add = BeanUtil.toBean(bo, NeeFileInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求文件
     */
    @Override
    public Boolean updateByBo(NeeFileInfoBo bo) {
        NeeFileInfo update = BeanUtil.toBean(bo, NeeFileInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeFileInfo entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求文件
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
