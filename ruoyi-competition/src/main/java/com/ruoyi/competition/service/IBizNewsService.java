package com.ruoyi.competition.service;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizNewsBo;
import com.ruoyi.competition.domain.bo.BizNewsInvalidBo;
import com.ruoyi.competition.domain.vo.BizNewsVo;

import java.util.Collection;
import java.util.List;

/**
 * 赛事新闻Service接口
 *
 * @author ruoyi
 * @date 2025-07-30
 */
public interface IBizNewsService {

    /**
     * 查询赛事新闻
     */
    BizNewsVo queryById(Long id);

    /**
     * 查询赛事新闻列表
     */
    TableDataInfo<BizNewsVo> queryPageList(BizNewsBo bo, PageQuery pageQuery);

    /**
     * 查询赛事新闻列表
     */
    List<BizNewsVo> queryList(BizNewsBo bo);

    /**
     * 新增赛事新闻
     */
    Boolean insertByBo(BizNewsBo bo);

    /**
     * 修改赛事新闻
     */
    Boolean updateByBo(BizNewsBo bo);

    /**
     * 校验并批量删除赛事新闻信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 作废赛事新闻
     * @param bo
     * @return
     */
    Boolean invalid(BizNewsInvalidBo bo);

    List<BizNewsVo> queryApiList(BizNewsBo bizNewsBo);
}
