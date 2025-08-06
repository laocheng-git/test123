package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 赛事关联需求业务对象 biz_relate_need
 *
 * @author ruoyi
 * @date 2025-08-05
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizRelateNeedBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 需求名称
     */
    @NotBlank(message = "需求名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 所属领域
     */
    @NotBlank(message = "所属领域不能为空", groups = { AddGroup.class, EditGroup.class })
    private String belongField;

    /**
     * 技术分类
     */
    @NotBlank(message = "技术分类不能为空", groups = { AddGroup.class, EditGroup.class })
    private String technicalClass;

    /**
     * 关键词
     */
    @NotBlank(message = "关键词不能为空", groups = { AddGroup.class, EditGroup.class })
    private String keyWords;

    /**
     * 思维导图
     */
    @NotBlank(message = "思维导图不能为空", groups = { AddGroup.class, EditGroup.class })
    private String mindFileUrl;

    /**
     * 需求文件
     */
    @NotBlank(message = "需求文件不能为空", groups = { AddGroup.class, EditGroup.class })
    private String files;

    /**
     * 需求描述
     */
    @NotBlank(message = "需求描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String needDesc;

    /**
     * 思维导图名称
     */
    private String mindFileName;
    /**
     * 思维导图ID
     */
    private Long mindFileId;
    /**
     * 文件名称
     */
    private String filesOssName;
    /**
     * 文件ID
     */
    private Long filesOssId;
}
