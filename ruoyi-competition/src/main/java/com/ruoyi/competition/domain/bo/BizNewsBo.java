package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 赛事新闻业务对象 biz_news
 *
 * @author ruoyi
 * @date 2025-07-30
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizNewsBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 新闻名称
     */
    @NotBlank(message = "新闻名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String newsName;

    /**
     * 所属赛事ID
     */
    @NotNull(message = "所属赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long belongCompetitionId;

    /**
     * 所属赛事名称
     */
//    @NotBlank(message = "所属赛事名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String belongCompetitionName;

    /**
     * 浏览量
     */
//    @NotNull(message = "浏览量不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long viewNum;

    /**
     * 发布时间
     */
//    @NotNull(message = "发布时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date publishTime;

    /**
     * 状态 1发布中 0已废弃
     */
//    @NotNull(message = "状态 0发布中 1已废弃不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long status;

    /**
     * 新闻内容
     */
    @NotBlank(message = "新闻内容不能为空", groups = { AddGroup.class, EditGroup.class })
    private String content;
    /**
     * 赛事范围ID
     */
    private Long competitionScopeId;

}
