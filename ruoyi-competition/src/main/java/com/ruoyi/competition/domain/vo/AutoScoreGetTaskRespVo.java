package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.Map;

@Data
public class AutoScoreGetTaskRespVo {
    private boolean ok;
    private DataInfo data;
    private Meta meta;

    @Data
    public static class DataInfo {
        private String id;
        private String state;
        private Result result;
    }

    @Data
    public static class Result {
        private boolean ok;
        private InnerResult result;
        private String result_path;
    }

    @Data
    public static class InnerResult {
        private Summary summary;
        private Metrics metrics;
        private Map<String, Artifact> artifacts;
        private Timing timing;
        private Map<String, Object> resources;
        private Versioning versioning;
        private String error;
    }

    @Data
    public static class Summary {
        private double score;
        private double f1_macro;
        private String rank;
        private boolean pass;
    }

    @Data
    public static class Metrics {
        private double f1_macro;
        private int num_labels;
        private int total_samples;
        private double f1_cat;
        private double f1_dog;
    }

    @Data
    public static class Artifact {
        private String path;
        private long size;
        private String sha256;
    }

    @Data
    public static class Timing {
        private double validate_time;
        private double compute_time;
        private double run_schedule_time;
        private double run_execution_time;
        private double run_total_time;
        private double pipeline_total_time;
        private double save_time;
        private double total_time;
    }

    @Data
    public static class Versioning {
        private String scorer;
        private String version;
        private String algorithm;
        private String timestamp;
    }

    @Data
    public static class Meta {
        private String timestamp;
        private String version;
        private String action;
    }
}
