package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 赛事收藏业务对象 biz_competition_collect
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionCollectBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 评论ID
     */
    @NotNull(message = "评论ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long commentId;

    private Long userId;
}
