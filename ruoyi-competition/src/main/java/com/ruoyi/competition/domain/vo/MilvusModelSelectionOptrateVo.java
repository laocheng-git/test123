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
public class MilvusModelSelectionOptrateVo {

    /**
     * id
     */
    private Long id;

    /**
     * 模型id
     */
    private Long model_id;

    /**
     * 指标类型
     */
    private String indicator_type;

    /**
     * 内容
     */
    private String content;

    /**
     * 向量值
     */
    private Float emb_doc;

    /**
     * 相似度
     */
    private Float similarity;

}
