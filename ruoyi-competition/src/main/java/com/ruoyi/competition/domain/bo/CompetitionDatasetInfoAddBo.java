package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * 赛事数据集维护业务对象 biz_competition_dataset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Accessors(chain = true)
@Data
public class CompetitionDatasetInfoAddBo {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 备注
     */
    private String remark;

    /**
     * OOS文件ID
     */
    @NotNull(message = "文件ID不能为空")
    private Long ossId;
    /**
     * OOS文件URL
     */
    private String ossUrl;

    /**
     * 类型 0 数据集 1标准集
     */
    @NotNull(message = "类型不能为空  0 数据集 1标准集")
    private Long dataType;
}
