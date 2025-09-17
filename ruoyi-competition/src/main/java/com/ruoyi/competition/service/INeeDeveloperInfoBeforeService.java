package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.DevelopSelectMatchReqBo;
import com.ruoyi.competition.domain.bo.NeeDeveloperInfoBeforeBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;

import java.util.Collection;
import java.util.List;

/**
 * 需求开发者信息(前)Service接口
 *
 * @author ruoyi
 * @date 2025-09-03
 */
public interface INeeDeveloperInfoBeforeService {

    /**
     * 查询需求开发者信息(前)
     */
    NeeDeveloperInfoBeforeVo queryById(Long id);

    /**
     * 查询需求开发者信息(前)列表
     */
    TableDataInfo<NeeDeveloperInfoBeforeVo> queryPageList(NeeDeveloperInfoBeforeBo bo, PageQuery pageQuery);

    /**
     * 开发者遴选综合检索
     */
    List<NeeDeveloperInfoBeforeVo> iterativeModellist(NeeDeveloperInfoBeforeBo bo);

    /**
     * 查询需求开发者信息(前)列表
     */
    List<NeeDeveloperInfoBeforeVo> queryList(NeeDeveloperInfoBeforeBo bo);

    /**
     * 新增需求开发者信息(前)
     */
    Boolean insertByBo(NeeDeveloperInfoBeforeBo bo);

    /**
     * 修改需求开发者信息(前)
     */
    Boolean updateByBo(NeeDeveloperInfoBeforeBo bo);

    /**
     * 校验并批量删除需求开发者信息(前)信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<NeeDeveloperInfoBeforeVo> selectList(DevelopSelectMatchReqBo reqBo);
//    List<NeeDeveloperInfoBeforeVo> selectList(String userName, Long sex, String workPlace, String deptName, Long location, String technicalAdvantage, String fieldAdvantage);
}
