package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.NeeDeveloperScore;
import com.ruoyi.competition.domain.vo.NeeDeveloperScoreVo;
import com.ruoyi.competition.domain.bo.NeeDeveloperScoreBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 开发者遴选计算分数Service接口
 *
 * @author ruoyi
 * @date 2025-09-16
 */
public interface INeeDeveloperScoreService {

    /**
     * 查询开发者遴选计算分数
     */
    NeeDeveloperScoreVo queryById(Long id);

    /**
     * 查询开发者遴选计算分数列表
     */
    TableDataInfo<NeeDeveloperScoreVo> queryPageList(NeeDeveloperScoreBo bo, PageQuery pageQuery);

    /**
     * 查询开发者遴选计算分数列表
     */
    List<NeeDeveloperScoreVo> queryList(NeeDeveloperScoreBo bo);

    /**
     * 新增开发者遴选计算分数
     */
    Boolean insertByBo(NeeDeveloperScoreBo bo);

    /**
     * 修改开发者遴选计算分数
     */
    Boolean updateByBo(NeeDeveloperScoreBo bo);

    /**
     * 校验并批量删除开发者遴选计算分数信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
