package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.bo.api.ApiUserReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.competition.domain.vo.BizCompetitionPersonalModelVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamModelVo;

import java.util.Collection;
import java.util.List;

/**
 * 模型Service接口
 *
 * @author ruoyi
 * @date 2025-08-01
 */
public interface IBizCompetitionModelService {

    /**
     * 查询模型
     */
    BizCompetitionModelVo queryById(Long id);

    /**
     * 查询模型列表
     */
    TableDataInfo<BizCompetitionModelVo> queryPageList(BizCompetitionModelBo bo, PageQuery pageQuery);

    /**
     * 查询模型列表
     */
    List<BizCompetitionModelVo> queryList(BizCompetitionModelBo bo);

    /**
     * 新增模型
     */
    Boolean insertByBo(BizCompetitionModelBo bo);

    /**
     * 修改模型
     */
    Boolean updateByBo(BizCompetitionModelBo bo);

    /**
     * 校验并批量删除模型信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean submitTeamModel(ApiUserReqBo.SubmitTeamModelBo bo);

    Boolean submitPersonalModel(ApiUserReqBo.SubmitPersonalModelBo bo);

    List<BizCompetitionModelVo> queryScoreList(ApiUserReqBo.ScoreBo bo);

    BizCompetitionTeamModelVo teamDetail(Long id);

    BizCompetitionPersonalModelVo personalDetail(Long id);
}
