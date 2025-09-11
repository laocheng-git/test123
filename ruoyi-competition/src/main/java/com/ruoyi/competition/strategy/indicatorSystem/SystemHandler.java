package com.ruoyi.competition.strategy.indicatorSystem;

import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.BizIndicatorSystemBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemVo;

/**
 * @author zhangyd
 */
public interface SystemHandler {

    String getBizType();

    /**
     * 分页查询
     * @param bo
     * @param pageQuery
     * @return
     */
    TableDataInfo<BizIndicatorSystemVo> pageQuery(BizIndicatorSystemBo bo, PageQuery pageQuery);

    /**
     * 详情
     * @param id
     * @return
     */
    BizIndicatorSystemVo queryById(Long id);

    /**
     * 新增
     * @param bo
     * @return
     */
    Boolean addData(BizIndicatorSystemBo bo);

    /**
     * 编辑
     * @param bo
     * @return
     */
    Boolean updateData(BizIndicatorSystemBo bo);

    /**
     * 删除
     * @param id
     * @return
     */
    Boolean remove(Long id);

    /**
     * 应用
     */
    Boolean apply(Long id);
}
