package com.ruoyi.competition.strategy.demandDataSet;

import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;

/**
 * @author czz
 */
public interface DatasetHandler {

    String getBizType();

    Boolean insertData(NeeDataSetBo bo);

    Boolean apply(NeeDataSetVo neeDataSetVo);
}
