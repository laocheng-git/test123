package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

/**
 * @author zhangyd
 */
@Data
public class ApiUserReqBo {

    @Data
    public static class ApiUserEditBo {

        /**
         * 用户ID
         */
        private Long userId;
        /**
         * 技术专长
         */
        private String technicalAdvantage;

        /**
         * 领域专长
         */
        private String fieldAdvantage;
    }
}

