package com.ruoyi.competition.domain.vo;

import lombok.Data;
import java.util.List;

@Data
public class AutoScoreMetaJson {

    private String job_id;
    private String task_type = "text";
    private String scorer;
    private String input_uri = "file://./input";
    private String output_uri = "file://./output";
    private Integer time_limit = 60;

    private Resources resources;
    private Container container;

    @Data
    public static class Resources {
        private Integer cpu = 1;
        private String memory;
        private Integer gpus = 0;
    }

    @Data
    public static class Container {
        private String image;
        private List<String> cmd;
    }

}
