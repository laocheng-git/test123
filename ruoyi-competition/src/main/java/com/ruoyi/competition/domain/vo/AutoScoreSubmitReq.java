package com.ruoyi.competition.domain.vo;

import lombok.Data;

@Data
public class AutoScoreSubmitReq {

    private String action ="pipeline";
    private String workspace;
    private String callback_url;
}
