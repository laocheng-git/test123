package com.ruoyi.competition.domain.vo;

import lombok.Data;
import java.util.List;

@Data
public class AutoScoreTasksResp {

    private List<AutoScoreTasksDetail> detail;

    @Data
    public static class AutoScoreTasksDetail {
        private List<Object> loc;
        private String msg;
        private String type;
    }

}
