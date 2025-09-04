package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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

    @Data
    public static class SubmitTeamModelBo {
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

       /* @NotNull(message = "模型运行文件Id不能为空")
        public Long runFileUrlId;

        @NotNull(message = "模型源代码文件Id不能为空")
        private Long sourceFileUrlId;*/

        /**
         * 用户名
         */
        @NotBlank(message = "用户名不能为空")
        private String userName;

        /**
         * 密码
         */
        @NotBlank(message = "密码不能为空")
        private String password;

        /**
         * 模型文件地址
         */
        @NotBlank(message = "模型文件地址不能为空")
        private String modelFileUrl;

        @NotNull(message = "团队ID不能为空")
        private Long teamId;

        /**
         * 文件hash
         */
        private String fileHash;
    }

    @Data
    public static class SubmitPersonalModelBo {
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

      /*  @NotNull(message = "模型运行文件Id不能为空")
        public Long runFileUrlId;

        @NotNull(message = "模型源代码文件Id不能为空")
        private Long sourceFileUrlId;*/

        /**
         * 用户名
         */
        @NotBlank(message = "用户名不能为空")
        private String userName;

        /**
         * 密码
         */
        @NotBlank(message = "密码不能为空")
        private String password;

        /**
         * 模型文件地址
         */
        @NotBlank(message = "模型文件地址不能为空")
        private String modelFileUrl;

        /**
         * 文件hash
         */
        private String fileHash;
    }

    @Data
    public static class ScoreBo {
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;
    }
}

