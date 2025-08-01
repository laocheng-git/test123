package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCommentCollect;
import com.ruoyi.competition.domain.vo.BizCommentCollectVo;
import com.ruoyi.competition.domain.bo.BizCommentCollectBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;

import java.util.Collection;
import java.util.List;

/**
 * 评论收藏Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCommentCollectService {

    /**
     * 查询评论收藏
     */
    BizCommentCollectVo queryById(Long id);

    /**
     * 查询评论收藏列表
     */
    TableDataInfo<BizCommentCollectVo> queryPageList(BizCommentCollectBo bo, PageQuery pageQuery);

    /**
     * 查询评论收藏列表
     */
    List<BizCommentCollectVo> queryList(BizCommentCollectBo bo);

    /**
     * 新增评论收藏
     */
    Boolean insertByBo(BizCommentCollectBo bo);

    /**
     * 修改评论收藏
     */
    Boolean updateByBo(BizCommentCollectBo bo);

    /**
     * 校验并批量删除评论收藏信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<BizEcoCommunityVo> myCollectCommentList();
}
