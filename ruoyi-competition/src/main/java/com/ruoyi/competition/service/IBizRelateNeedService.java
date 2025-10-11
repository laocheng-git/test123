package com.ruoyi.competition.service;

import com.ruoyi.competition.domain.vo.BizRelateNeedVo;
import java.util.List;

/**
 * 赛事关联需求Service接口
 *
 * @author ruoyi
 * @date 2025-08-05
 */
public interface IBizRelateNeedService {


    List<BizRelateNeedVo> getNameList(Long id);
}
