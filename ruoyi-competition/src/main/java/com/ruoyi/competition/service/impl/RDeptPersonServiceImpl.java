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
import com.ruoyi.competition.domain.bo.RDeptPersonBo;
import com.ruoyi.competition.domain.vo.RDeptPersonVo;
import com.ruoyi.competition.domain.RDeptPerson;
import com.ruoyi.competition.mapper.RDeptPersonMapper;
import com.ruoyi.competition.service.IRDeptPersonService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 人员部门关联Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@RequiredArgsConstructor
@Service
public class RDeptPersonServiceImpl implements IRDeptPersonService {

    private final RDeptPersonMapper baseMapper;

    /**
     * 查询人员部门关联
     */
    @Override
    public RDeptPersonVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询人员部门关联列表
     */
    @Override
    public TableDataInfo<RDeptPersonVo> queryPageList(RDeptPersonBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<RDeptPerson> lqw = buildQueryWrapper(bo);
        Page<RDeptPersonVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询人员部门关联列表
     */
    @Override
    public List<RDeptPersonVo> queryList(RDeptPersonBo bo) {
        LambdaQueryWrapper<RDeptPerson> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<RDeptPerson> buildQueryWrapper(RDeptPersonBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<RDeptPerson> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getPersonId() != null, RDeptPerson::getPersonId, bo.getPersonId());
        lqw.eq(bo.getDeptId() != null, RDeptPerson::getDeptId, bo.getDeptId());
        return lqw;
    }

    /**
     * 新增人员部门关联
     */
    @Override
    public Boolean insertByBo(RDeptPersonBo bo) {
        RDeptPerson add = BeanUtil.toBean(bo, RDeptPerson.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改人员部门关联
     */
    @Override
    public Boolean updateByBo(RDeptPersonBo bo) {
        RDeptPerson update = BeanUtil.toBean(bo, RDeptPerson.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(RDeptPerson entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除人员部门关联
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
