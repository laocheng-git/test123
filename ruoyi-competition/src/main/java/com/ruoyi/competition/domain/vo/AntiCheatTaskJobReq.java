package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class AntiCheatTaskJobReq {

    private String submission_dir;
    private String language = "java";
    private List<String> corpus_dirs;
    private Options options;
    private String callback_url;

    @Data
    public static class Options {
        private int top_k = 5;
        private Thresholds thresholds;
        private Weights weights;
        private Map<String, Object> jplag = new HashMap<>(); // 如果 jplag 内部将来有参数，可以换成一个具体类
    }

    @Data
    public static class Thresholds {
        private double simhash = 0.8;
        private double minhash = 0.7;
        private double jplag= 0.5;
        private double agg=0.6;
    }

    @Data
    public static class Weights {
        private double jplag=0.5;
        private double minhash=0.3;
        private double simhash=0.2;
    }
}
