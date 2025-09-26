package com.ruoyi.competition.domain.vo;

import lombok.Data;
import java.util.List;

@Data
public class AntiCheatTaskJobResp {

    private Boolean ok;
    private String message;
    private CheatTaskJobRespData data;
    private String request_id;
    private Long timestamp;
    private ErrorVo error;

    @Data
    public static class CheatTaskJobRespData {
        private String job_id;
        private String status;
        private String submission_hash;
        private String corpus_signature;
    }

    @Data
    public static class ErrorVo {
        private String error_code;
        private List<ErrorDetailVO> details;
    }

    @Data
    public static class ErrorDetailVO {
        private String field;
        private String message;
        private String type;
    }
}
