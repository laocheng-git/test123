package com.ruoyi.competition.domain.vo;

import lombok.Data;

@Data
public class AutoScoreRespVO {

    private Boolean ok;
    private AutoScoreData data;
    private AutoScoreMeta meta;


    @Data
    public static class AutoScoreData {
        private Integer total;
        private Scorers scorers;

    }

    @Data
    public static class Scorers {
         private String classification_f1;
         private String classification_accuracy;
         private String regression_rmse;
         private String detection_map;
         private String text_event_analysis;
    }

    @Data
    public static class AutoScoreMeta {
        private String timestamp;
        private String version;
    }
}
