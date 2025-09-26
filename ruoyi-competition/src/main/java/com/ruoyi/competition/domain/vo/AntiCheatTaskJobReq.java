package com.ruoyi.competition.domain.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

public class AntiCheatTaskJobReq {

    private String submission_dir;
    private String language;
    private List<String> corpus_dirs;
    private Options options;
    private String callback_url;

    @Data
    public static class Options {
        private int topK;
        private Thresholds thresholds;
        private Weights weights;
        private Map<String, Object> jplag; // 如果 jplag 内部将来有参数，可以换成一个具体类
    }

    @Data
    public static class Thresholds {
        private double simhash;
        private double minhash;
        private double jplag;
        private double agg;
    }

    @Data
    public static class Weights {
        private double jplag;
        private double minhash;
        private double simhash;
    }
}
