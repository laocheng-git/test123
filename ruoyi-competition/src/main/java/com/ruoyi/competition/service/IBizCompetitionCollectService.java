package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizCompetitionCollectBo;
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;

import java.util.Collection;
import java.util.List;

/**
 * 赛事收藏Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCompetitionCollectService {

    /**
     * 查询赛事收藏
     */
    BizCompetitionCollectVo queryById(Long id);

    /**
     * 查询赛事收藏列表
     */
    TableDataInfo<BizCompetitionCollectVo> queryPageList(BizCompetitionCollectBo bo, PageQuery pageQuery);

    /**
     * 查询赛事收藏列表
     */
    List<BizCompetitionCollectVo> queryList(BizCompetitionCollectBo bo);

    /**
     * 新增赛事收藏
     */
    Boolean insertByBo(BizCompetitionCollectBo bo);

    /**
     * 修改赛事收藏
     */
    Boolean updateByBo(BizCompetitionCollectBo bo);

    /**
     * 校验并批量删除赛事收藏信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizCompetitionInfoVo> myCollectCompetitionList(Long bizType);

    List<BizEcoCommunityVo> myCollectCommentList(Long bizType);
}
