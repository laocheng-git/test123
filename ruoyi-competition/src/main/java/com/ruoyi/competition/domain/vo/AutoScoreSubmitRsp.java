package com.ruoyi.competition.domain.vo;

import lombok.Data;

@Data
public class AutoScoreSubmitRsp {

    private Boolean ok;
    private SubmitData data;
    private SubmitMeta meta;

    @Data
    public static class SubmitData {
        private Boolean submitted;
        private String task_id;
        private String action;
        private String workspace;
    }

    @Data
    public static class SubmitMeta {
        private String timestamp;
        private String version;
        private String action;
    }
}
