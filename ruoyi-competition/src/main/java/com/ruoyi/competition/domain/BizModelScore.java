package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 模型评分对象 biz_model_score
 *
 * @author ruoyi
 * @date 2025-09-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_model_score")
public class BizModelScore extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 模型ID
     */
    private Long modelId;
    /**
     * 模型分数
     */
    private Double systemScore;
    /**
     * 校验分数
     */
    private Double checkScore;
    /**
     * 2级节点数据
     */
    private String node2Json;
    /**
     * 3级节点数据
     */
    private String node3Json;
    /**
     * 系统ID
     */
    private Long systemId;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;
    /**
     * 业务类型
     */
    private Long bizType;

}
