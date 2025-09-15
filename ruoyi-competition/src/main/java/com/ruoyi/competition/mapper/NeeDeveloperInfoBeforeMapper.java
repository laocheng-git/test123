package com.ruoyi.competition.mapper;

import com.ruoyi.competition.domain.NeeDeveloperInfoBefore;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.common.core.mapper.BaseMapperPlus;

import java.util.List;

/**
 * 需求开发者信息(前)Mapper接口
 *
 * @author ruoyi
 * @date 2025-09-03
 */
public interface NeeDeveloperInfoBeforeMapper extends BaseMapperPlus<NeeDeveloperInfoBeforeMapper, NeeDeveloperInfoBefore, NeeDeveloperInfoBeforeVo> {

    List<NeeDeveloperInfoBeforeVo> selectListByParam(DevelopSelectMatchReqBo reqBo);
}
