package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 赛事关联需求对象 biz_relate_need
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_relate_need")
public class BizRelateNeed extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 需求名称
     */
    private String name;
    /**
     * 所属领域
     */
    private String belongField;
    /**
     * 技术分类
     */
    private String technicalClass;
    /**
     * 关键词
     */
    private String keyWords;
    /**
     * 思维导图
     */
    private String mindFileUrl;
    /**
     * 需求文件
     */
    private String files;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 需求描述
     */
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
