package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.BizCompetitionDatasetInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.domain.bo.CompetitionDatasetInfoBatchAddBo;
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.enums.CompetitionDataSetTypeEnum;

import java.util.Collection;
import java.util.List;

/**
 * 赛事数据集维护Service接口
 *
 * @author ruoyi
 * @date 2025-08-04
 */
public interface IBizCompetitionDatasetInfoService {

    /**
     * 查询赛事数据集维护
     */
    BizCompetitionDatasetInfoVo queryById(Long id);

    /**
     * 查询赛事数据集维护列表
     */
    TableDataInfo<BizCompetitionDatasetInfoVo> queryPageList(BizCompetitionDatasetInfoBo bo, PageQuery pageQuery);

    /**
     * 查询赛事数据集维护列表
     */
    List<BizCompetitionDatasetInfoVo> queryList(BizCompetitionDatasetInfoBo bo);

    /**
     * 新增赛事数据集维护
     */
    Boolean insertByBo(BizCompetitionDatasetInfoBo bo);

    /**
     * 修改赛事数据集维护
     */
    Boolean updateByBo(BizCompetitionDatasetInfoBo bo);

    /**
     * 校验并批量删除赛事数据集维护信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean apply(Long id);

    Boolean deleteById(Long id);

    Boolean batchInsert(CompetitionDatasetInfoBatchAddBo batchAddBo);

    BizCompetitionDatasetInfo getUseOneDataset(Long competitionId, CompetitionDataSetTypeEnum dataSetType);

    Boolean insert(BizCompetitionDatasetInfo bizCompetitionDatasetInfo);

    List<BizCompetitionDatasetInfo> queryRelateList(Long competitionId, CompetitionDataSetTypeEnum competitionDataSetTypeEnum);
}
