package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ModelScoreDetailRespVo {

    private NeeSelectionModelInofBeforeVo neeSelectionModelInofBeforeVo;
    private List<Level2_3NodeVO> level2_3Nodes;
    private List<Level2NodeVO> level2Nodes;
    private List<Level3NodeVO> level3Nodes;

    @Data
    public static class Level2NodeVO {
        private Long level2Node;
        private String level2NodeName;
        private Double systemScore;
        private Double checkScore;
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
        private Double level2systemScore;
        private Double level2checkScore;
        private BigDecimal percentage;
        private List<Level3NodeVO> level3Nodes;

        private Double score;
        public Double getScore() {
            return level2checkScore!=null?level2checkScore:level2systemScore;
        }
    }
    @Data
    public static class Level3NodeVO {
        private Long level3Node;
        private String level3NodeName;
        private Long parentNodeId;
        /**
         * 权重
         */
        private Double indicatorWeight;
        /**
         * 系统分数
         */
        private Double systemScore;
        /**
         * 人工校正分数
         */
        private Double checkScore;
        private BigDecimal percentage;
        private Long modelId;
        private String modelName;

        private Double score;
        public Double getScore() {
            return checkScore!=null?checkScore:systemScore;
        }
    }
}
