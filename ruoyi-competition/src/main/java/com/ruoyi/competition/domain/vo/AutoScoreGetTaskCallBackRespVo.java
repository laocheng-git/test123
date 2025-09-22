package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AutoScoreGetTaskCallBackRespVo {
    private Boolean ok;
    private DataInfo data;
    private Meta meta;
    private ErrorData error;

    @Data
    public static class ErrorData {
        private String code;
        private String message;
        private String stage;
        private ErrorDetail detail;
    }

    @Data
    public static class ErrorDetail {
        private String workspace;
        private List<String> all_errors;
    }

    @Data
    public static class DataInfo {
        private Result result;
        private String workspace;
    }

    @Data
    public static class Result {
        private Boolean ok;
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
        private String error; // 可能为 null
    }

    @Data
    public static class Summary {
        private Double score;
        private Double f1_macro;
        private String rank;
        private Boolean pass;
    }

    @Data
    public static class Metrics {
        private Double f1_macro;
        private Double num_labels;
        private Double total_samples;
        private Double f1_cat;
        private Double f1_dog;
    }

    @Data
    public static class Artifact {
        private String path;
        private Long size;
        private String sha256;
    }

    @Data
    public static class Timing {
        private Double validate_time;
        private Double compute_time;
        private Double run_schedule_time;
        private Double run_execution_time;
        private Double run_total_time;
        private Double pipeline_total_time;
        private Double save_time;
        private Double total_time;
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
        private String task_id;
    }
}
