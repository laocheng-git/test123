package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.BizRelateNeed;
import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import com.ruoyi.competition.domain.bo.BizRelateNeedBo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.domain.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 赛事关联需求Service接口
 *
 * @author ruoyi
 * @date 2025-08-05
 */
public interface IBizRelateNeedService {

    /**
     * 查询赛事关联需求
     */
    BizRelateNeedVo queryById(Long id);

    /**
     * 查询赛事关联需求列表
     */
    TableDataInfo<BizRelateNeedVo> queryPageList(BizRelateNeedBo bo, PageQuery pageQuery);

    /**
     * 查询赛事关联需求列表
     */
    List<BizRelateNeedVo> queryList(BizRelateNeedBo bo);

    /**
     * 新增赛事关联需求
     */
    Boolean insertByBo(BizRelateNeedBo bo);

    /**
     * 修改赛事关联需求
     */
    Boolean updateByBo(BizRelateNeedBo bo);

    /**
     * 校验并批量删除赛事关联需求信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
