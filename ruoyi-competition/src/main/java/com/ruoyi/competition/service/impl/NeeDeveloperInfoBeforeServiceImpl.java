package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.mapper.RDeptPersonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ruoyi.competition.domain.bo.NeeDeveloperInfoBeforeBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.competition.domain.NeeDeveloperInfoBefore;
import com.ruoyi.competition.mapper.NeeDeveloperInfoBeforeMapper;
import com.ruoyi.competition.service.INeeDeveloperInfoBeforeService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 需求开发者信息(前)Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@RequiredArgsConstructor
@Service
public class NeeDeveloperInfoBeforeServiceImpl implements INeeDeveloperInfoBeforeService {

    private final NeeDeveloperInfoBeforeMapper baseMapper;
    private final RDeptPersonMapper rDeptPersonMapper;

    /**
     * 查询需求开发者信息(前)
     */
    @Override
    public NeeDeveloperInfoBeforeVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询需求开发者信息(前)列表
     */
    @Override
    public TableDataInfo<NeeDeveloperInfoBeforeVo> queryPageList(NeeDeveloperInfoBeforeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NeeDeveloperInfoBefore> lqw = buildQueryWrapper(bo);
        lqw.orderByDesc(NeeDeveloperInfoBefore::getAbilityEvaluation);
        Page<NeeDeveloperInfoBeforeVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询需求开发者信息(前)列表
     */
    @Override
    public List<NeeDeveloperInfoBeforeVo> queryList(NeeDeveloperInfoBeforeBo bo) {
        LambdaQueryWrapper<NeeDeveloperInfoBefore> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<NeeDeveloperInfoBefore> buildQueryWrapper(NeeDeveloperInfoBeforeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<NeeDeveloperInfoBefore> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getDevelopName()), NeeDeveloperInfoBefore::getDevelopName, bo.getDevelopName());
        lqw.eq(StringUtils.isNotBlank(bo.getDevelopUnit()), NeeDeveloperInfoBefore::getDevelopUnit, bo.getDevelopUnit());
        lqw.eq(StringUtils.isNotBlank(bo.getDevelopDepartment()), NeeDeveloperInfoBefore::getDevelopDepartment, bo.getDevelopDepartment());
        lqw.eq(StringUtils.isNotBlank(bo.getAbilityEvaluation()), NeeDeveloperInfoBefore::getAbilityEvaluation, bo.getAbilityEvaluation());
        lqw.eq(StringUtils.isNotBlank(bo.getContactInformation()), NeeDeveloperInfoBefore::getContactInformation, bo.getContactInformation());
        lqw.eq(StringUtils.isNotBlank(bo.getDevelopSex()), NeeDeveloperInfoBefore::getDevelopSex, bo.getDevelopSex());
        lqw.eq(StringUtils.isNotBlank(bo.getSkillExpertise()), NeeDeveloperInfoBefore::getSkillExpertise, bo.getSkillExpertise());
        lqw.eq(StringUtils.isNotBlank(bo.getDomainExpertise()), NeeDeveloperInfoBefore::getDomainExpertise, bo.getDomainExpertise());
        lqw.eq(bo.getDevelopId() != null, NeeDeveloperInfoBefore::getDevelopId, bo.getDevelopId());
        lqw.eq(bo.getDemandId() != null, NeeDeveloperInfoBefore::getDemandId, bo.getDemandId());
        return lqw;
    }

    /**
     * 新增需求开发者信息(前)
     */
    @Override
    public Boolean insertByBo(NeeDeveloperInfoBeforeBo bo) {
        NeeDeveloperInfoBefore add = BeanUtil.toBean(bo, NeeDeveloperInfoBefore.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改需求开发者信息(前)
     */
    @Override
    public Boolean updateByBo(NeeDeveloperInfoBeforeBo bo) {
        NeeDeveloperInfoBefore update = BeanUtil.toBean(bo, NeeDeveloperInfoBefore.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(NeeDeveloperInfoBefore entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除需求开发者信息(前)
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

 /*   @Override
    public List<NeeDeveloperInfoBeforeVo> selectList(String userName, Long sex, String workPlace, String deptName, Long location, String technicalAdvantage, String fieldAdvantage) {
        return baseMapper.selectVoList(new LambdaQueryWrapper<NeeDeveloperInfoBefore>()
                .eq(StringUtils.isNotBlank(technicalAdvantage), NeeDeveloperInfoBefore::getSkillExpertise, technicalAdvantage)
                .eq(StringUtils.isNotBlank(fieldAdvantage), NeeDeveloperInfoBefore::getDomainExpertise, fieldAdvantage)
                .like(StringUtils.isNotBlank(userName), NeeDeveloperInfoBefore::getDevelopName, userName)
                .eq(sex!=null, NeeDeveloperInfoBefore::getSex, sex)

        );
    }*/

    @Override
    public List<NeeDeveloperInfoBeforeVo> selectList(DevelopSelectMatchReqBo reqBo) {
        /*return baseMapper.selectVoList(new LambdaQueryWrapper<NeeDeveloperInfoBefore>()
            .eq(StringUtils.isNotBlank(technicalAdvantage), NeeDeveloperInfoBefore::getSkillExpertise, technicalAdvantage)
            .eq(StringUtils.isNotBlank(fieldAdvantage), NeeDeveloperInfoBefore::getDomainExpertise, fieldAdvantage)
            .like(StringUtils.isNotBlank(userName), NeeDeveloperInfoBefore::getDevelopName, userName)
            .eq(sex!=null, NeeDeveloperInfoBefore::getSex, sex)

        );*/
        return baseMapper.selectListByParam(reqBo);
    }
}
