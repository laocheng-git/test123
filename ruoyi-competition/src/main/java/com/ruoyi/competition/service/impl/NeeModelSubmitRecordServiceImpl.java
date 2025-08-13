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
import com.ruoyi.competition.domain.bo.NeeModelSubmitRecordBo;
import com.ruoyi.competition.domain.vo.NeeModelSubmitRecordVo;
import com.ruoyi.competition.domain.NeeModelSubmitRecord;
import com.ruoyi.competition.mapper.NeeModelSubmitRecordMapper;
import com.ruoyi.competition.service.INeeModelSubmitRecordService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求模型提交记录Service业务层处理
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@RequiredArgsConstructor
@Service
public class NeeModelSubmitRecordServiceImpl implements INeeModelSubmitRecordService {

    private final NeeModelSubmitRecordMapper baseMapper;

    /**
     * 查询需求模型提交记录
     */
    @Override
    public NeeModelSubmitRecordVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求模型提交记录列表
     */
    @Override
    public TableDataInfo<NeeModelSubmitRecordVo> queryPageList(NeeModelSubmitRecordBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeModelSubmitRecord> lqw = buildQueryWrapper(bo);
        Page<NeeModelSubmitRecordVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求模型提交记录列表
     */
    @Override
    public List<NeeModelSubmitRecordVo> queryList(NeeModelSubmitRecordBo bo) {
        LambdaQueryWrapper<NeeModelSubmitRecord> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeModelSubmitRecord> buildQueryWrapper(NeeModelSubmitRecordBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeModelSubmitRecord> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getModelName()), NeeModelSubmitRecord::getModelName, bo.getModelName());
        lqw.eq(StringUtils.isNotBlank(bo.getSubmitter()), NeeModelSubmitRecord::getSubmitter, bo.getSubmitter());
        lqw.eq(bo.getSubmitTime() != null, NeeModelSubmitRecord::getSubmitTime, bo.getSubmitTime());
        return lqw;
    }

    /**
     * 新增需求模型提交记录
     */
    @Override
    public Boolean insertByBo(NeeModelSubmitRecordBo bo) {
        NeeModelSubmitRecord add = BeanUtil.toBean(bo, NeeModelSubmitRecord.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求模型提交记录
     */
    @Override
    public Boolean updateByBo(NeeModelSubmitRecordBo bo) {
        NeeModelSubmitRecord update = BeanUtil.toBean(bo, NeeModelSubmitRecord.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeModelSubmitRecord entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求模型提交记录
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
