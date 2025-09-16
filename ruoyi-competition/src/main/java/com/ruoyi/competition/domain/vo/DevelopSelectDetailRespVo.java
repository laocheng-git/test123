package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DevelopSelectDetailRespVo {

    private NeeDeveloperInfoBeforeVo neeDeveloperInfoBeforeVo;
    private List<Level2_3NodeVO> level2_3Nodes;
    private List<Level2NodeVO> level2Nodes;

    @Data
    public static class Level2NodeVO {
        private Long level2Node;
        private String level2NodeName;
        private Long indicatorClassId;
        private String indicatorClassName;
        private Double score;
        /**
         * 权重
         */
        private Double indicatorWeight;
        /**
         * 百分占比
         */
        private BigDecimal percentage;
    }

    @Data
    public static class Level2_3NodeVO {
        private Long level2Node;
        private String level2NodeName;
        private Double level2Weight;
        private Double level2Score;
        private Long indicatorClassId;
        private String indicatorClassName;
        private List<Level3Node> level3Nodes;
    }
    @Data
    public static class Level3Node {
        private Long level3Node;
        private String level3NodeName;
        private Long parentNodeId;
        private Long indicatorClassId;
        private String indicatorClassName;
        /**
         * 权重
         */
        private Double indicatorWeight;
        private Double score;
    }
}
