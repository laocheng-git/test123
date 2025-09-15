package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 单位信息对象 biz_work_unit
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_work_unit")
public class BizWorkUnit extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 单位名称
     */
    private String unitName;
    /**
     * 点位
     */
    private Long location;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;

}
