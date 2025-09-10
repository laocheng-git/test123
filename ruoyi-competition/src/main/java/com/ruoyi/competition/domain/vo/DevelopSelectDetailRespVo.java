package com.ruoyi.competition.domain.vo;

import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import lombok.Data;
import java.util.List;

@Data
public class DevelopSelectDetailRespVo {

    private BizSysUserVo bizSysUserVo;
    private List<Level2_3NodeVO> level2_3Nodes;
    private List<Level2NodeVO> level2Nodes;

    @Data
    public static class Level2NodeVO {
        private Long level2Node;
        private String level2NodeName;
        private Long indicatorClassId;
        private String indicatorClassName;
        /**
         * 权重
         */
        private Double indicatorWeight;
    }

    @Data
    public static class Level2_3NodeVO {
        private Long level2Node;
        private String level2NodeName;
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
    }
}
