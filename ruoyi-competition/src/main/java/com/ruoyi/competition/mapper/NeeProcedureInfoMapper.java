package com.ruoyi.competition.mapper;

import com.ruoyi.competition.domain.NeeProcedureInfo;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.NeeDemandQuantityVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.common.core.mapper.BaseMapperPlus;

import java.util.List;

/**
 * 需求流程审批Mapper接口
 *
 * @author ruoyi
 * @date 2025-08-11
 */
public interface NeeProcedureInfoMapper extends BaseMapperPlus<NeeProcedureInfoMapper, NeeProcedureInfo, NeeProcedureInfoVo> {

    List<NeeDemandQuantityVo> selectDemandQuantityList(NeeProcedureInfoBo bo);

    List<NeeDemandQuantityVo> selectDemandFieldList(NeeProcedureInfoBo bo);

    List<NeeDemandQuantityVo> selectDemandTechnologyList(NeeProcedureInfoBo bo);

    List<NeeDemandQuantityVo> selectDemandStateList(NeeProcedureInfoBo bo);

}
