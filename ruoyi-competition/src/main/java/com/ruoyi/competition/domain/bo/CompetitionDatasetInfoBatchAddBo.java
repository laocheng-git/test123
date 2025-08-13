package com.ruoyi.competition.domain.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * 赛事数据集维护业务对象 biz_competition_dataset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Accessors(chain = true)
@Data
public class CompetitionDatasetInfoBatchAddBo {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long competitionId;

    /**
     * 数据集文件ID
     */
    @NotNull(message = "数据集文件ID不能为空")
    private Long datasetOssId;


    /**
     * 数据集文件Url
     */
    @NotEmpty(message = "数据集文件Url不能为空")
    private String datasetOssUrl;

    /**
     * 数据集备注
     */
    private String datasetRemark;


    /**
     * 标准集文件ID
     */
    @NotNull(message = "标准集文件ID不能为空")
    private Long standardOssId;

    /**
     * 标准集文件Url
     */
    @NotEmpty(message = "标准集文件Url不能为空")
    private String standardOssUrl;
    /**
     * 标准集备注
     */
    private String standardRemark;
}
