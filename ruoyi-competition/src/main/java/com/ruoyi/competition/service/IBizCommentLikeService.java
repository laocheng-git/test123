package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizCommentLike;
import com.ruoyi.competition.domain.vo.BizCommentLikeVo;
import com.ruoyi.competition.domain.bo.BizCommentLikeBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 评论点赞Service接口
 *
 * @author ruoyi
 * @date 2025-07-31
 */
public interface IBizCommentLikeService {

    /**
     * 查询评论点赞
     */
    BizCommentLikeVo queryById(Long id);

    /**
     * 查询评论点赞列表
     */
    TableDataInfo<BizCommentLikeVo> queryPageList(BizCommentLikeBo bo, PageQuery pageQuery);

    /**
     * 查询评论点赞列表
     */
    List<BizCommentLikeVo> queryList(BizCommentLikeBo bo);

    /**
     * 新增评论点赞
     */
    Boolean insertByBo(BizCommentLikeBo bo);

    /**
     * 修改评论点赞
     */
    Boolean updateByBo(BizCommentLikeBo bo);

    /**
     * 校验并批量删除评论点赞信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
