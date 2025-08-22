package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 向量数据库操作
 *
 * @author czz
 */
@Data
@Accessors(chain = true)
public class MilvusOptrateVo {

    /**
     * 主键
     */
    private Long demand_id;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String description;

    /**
     * 向量值
     */
    private Float emb_doc;

    /**
     * 相似度
     */
    private Float similarity;

}
