package com.ruoyi.competition.mapper;

import com.ruoyi.common.core.mapper.BaseMapperPlus;
import com.ruoyi.competition.domain.BizNews;
import com.ruoyi.competition.domain.vo.BizNewsVo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 赛事新闻Mapper接口
 *
 * @author ruoyi
 * @date 2025-07-30
 */
@Mapper
public interface BizNewsMapper extends BaseMapperPlus<BizNewsMapper, BizNews, BizNewsVo> {

}
