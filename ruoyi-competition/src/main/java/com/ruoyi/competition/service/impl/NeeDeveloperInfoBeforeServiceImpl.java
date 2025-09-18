package com.ruoyi.competition.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ValidateParamException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.competition.config.QueryCondition;
import com.ruoyi.competition.config.ollama.ProblemToCondition;
import com.ruoyi.competition.constant.DevelopFieldNameType;
import com.ruoyi.competition.constant.FieldOpType;
import com.ruoyi.competition.domain.NeeDeveloperInfoBefore;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.domain.bo.NeeDeveloperInfoBeforeBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.competition.mapper.NeeDeveloperInfoBeforeMapper;
import com.ruoyi.competition.service.INeeDeveloperInfoBeforeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 需求开发者信息(前)Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NeeDeveloperInfoBeforeServiceImpl implements INeeDeveloperInfoBeforeService {

    private final NeeDeveloperInfoBeforeMapper baseMapper;
    private final ProblemToCondition problemToCondition;
    private static final Map<String, SFunction<NeeDeveloperInfoBefore, ?>> FIELD_GETTER_MAP = new HashMap<>();
    static {
        FIELD_GETTER_MAP.put(DevelopFieldNameType.NICK_NAME, NeeDeveloperInfoBefore::getNickName);
        FIELD_GETTER_MAP.put(DevelopFieldNameType.DOMAIN_EXPERTISE, NeeDeveloperInfoBefore::getDomainExpertise);
        FIELD_GETTER_MAP.put(DevelopFieldNameType.SKILL_EXPERTISE, NeeDeveloperInfoBefore::getSkillExpertise);
        FIELD_GETTER_MAP.put(DevelopFieldNameType.SEX, NeeDeveloperInfoBefore::getSex);
        FIELD_GETTER_MAP.put(DevelopFieldNameType.DEVELOP_UNIT, NeeDeveloperInfoBefore::getDevelopUnit);
        FIELD_GETTER_MAP.put(DevelopFieldNameType.DEVELOP_DEPARTMENT, NeeDeveloperInfoBefore::getDevelopName);
    }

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
     * 开发者遴选综合检索
     */
    @Override
    public List<NeeDeveloperInfoBeforeVo> iterativeDeveloperByKeyword(String keyword) {
        String question = keyword;
        //提示词
        //TODO 修改对应改的提示词
        String cons = "{\n" +
            "    \"开发者名称\": {\n" +
            "        \"field_name\": \"nick_name\",\n" +
            "        \"desc\": \"匹配到的开发者名称\"\n" +
            "    },\n" +
            "    \"发布范围\": {\n" +
            "        \"field_name\": \"domain_expertise\",\n" +
            "        \"desc\": \"匹配到的发布范围信息\",\n" +
            "        \"mapping\": {\n" +
            "            \"海\": \"H\",\n" +
            "            \"陆\": \"L\",\n" +
            "            \"空\": \"K\",\n" +
            "            \"火箭军\": \"HJJ\"\n" +
            "        }\n" +
            "    },\n" +
            "    \"模型技术\": {\n" +
            "        \"field_name\": \"skill_expertise\",\n" +
            "        \"desc\": \"匹配到的技术优势\",\n" +
            "        \"mapping\": {\n" +
            "            \"Java\": \"Java\",\n" +
            "            \"Python\": \"Python\",\n" +
            "            \"C\": \"C\",\n" +
            "            \"C++\": \"C++\"\n" +
            "        }\n" +
            "    },\n" +
            "    \"性别\": {\n" +
            "        \"field_name\": \"sex\",\n" +
            "       \"desc\": \"匹配到的性别信息\",\n" +
            "        \"mapping\": {\n" +
            "            \"男\": 1,\n" +
            "            \"女\": 0\n" +
            "        }\n" +
            "    },\n" +
            "    \"单位\": {\n" +
            "        \"field_name\": \"develop_unit\",\n" +
            "        \"desc\": \"匹配到的单位信息\"\n" +
            "    },\n" +
            "    \"部门\": {\n" +
            "         \"field_name\": \"develop_department\",\n" +
            "        \"desc\": \"匹配到的部门信息\"\n" +
            "    }\n" +
            "}";
        List<QueryCondition> queryConditionList = problemToCondition.generateRequirement(question, cons);
        LambdaQueryWrapper<NeeDeveloperInfoBefore> lqw = new LambdaQueryWrapper<>();
        for (QueryCondition qc :queryConditionList) {
            lqw  = matchQueryConditions(lqw, qc.getField(), qc.getOp(), qc.getValue());
        }
        List<NeeDeveloperInfoBeforeVo> voList = baseMapper.selectVoList(lqw);
        if(voList.isEmpty()){
            throw new ValidateParamException("未查询到开发者人员相关的数据。");
        }
        return voList;
    }

    //匹配查询条件
    private LambdaQueryWrapper<NeeDeveloperInfoBefore> matchQueryConditions(LambdaQueryWrapper<NeeDeveloperInfoBefore> lqw, String field, String op, Object value) {
        switch (op) {
            case FieldOpType.EQ:
                lqw.eq(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.NEQ:
                lqw.ne(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.GT:
                lqw.gt(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.GTE:
                lqw.ge(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.LT:
                lqw.lt(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.LTE:
                lqw.le(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.CONTAINS:
                lqw.like(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), value);
                break;
            case FieldOpType.IN:
                lqw.in(Objects.nonNull(value), FIELD_GETTER_MAP.get(field), JSONUtil.parseArray(JSONUtil.toJsonStr(value)));
                break;
//            case FieldOpType.BETWEEN:
//                lqw.between(FIELD_GETTER_MAP.get(field), value, value);
//                break;
            default:
                log.info("不存在的op:" + op);
        }
        return lqw;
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
        lqw.eq(bo.getAbilityEvaluation()!=null, NeeDeveloperInfoBefore::getAbilityEvaluation, bo.getAbilityEvaluation());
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
        return baseMapper.selectListByParam(reqBo);
    }
}
