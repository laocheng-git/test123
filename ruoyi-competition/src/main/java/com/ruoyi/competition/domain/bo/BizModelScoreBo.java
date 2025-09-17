package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 模型评分业务对象 biz_model_score
 *
 * @author ruoyi
 * @date 2025-09-17
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizModelScoreBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 模型ID
     */
    @NotNull(message = "模型ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long modelId;

    /**
     * 模型分数
     */
    @NotNull(message = "模型分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double systemScore;;

    /**
     * 校验分数
     */
    @NotNull(message = "校验分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double checkScore;

    /**
     * 2级节点数据
     */
    @NotBlank(message = "2级节点数据不能为空", groups = { AddGroup.class, EditGroup.class })
    private String node2Json;

    /**
     * 3级节点数据
     */
    @NotBlank(message = "3级节点数据不能为空", groups = { AddGroup.class, EditGroup.class })
    private String node3Json;

    /**
     * 系统ID
     */
    @NotNull(message = "系统ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long systemId;

    /**
     * 业务类型
     */
    @NotNull(message = "业务类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;


}
