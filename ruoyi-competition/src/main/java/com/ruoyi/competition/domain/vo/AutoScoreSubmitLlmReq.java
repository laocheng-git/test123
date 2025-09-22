package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.Map;

@Data
public class AutoScoreSubmitLlmReq {

    private String action ="pipeline";
    private String workspace;
    private String callback_url;
    private Map<String,Object> params;
}
