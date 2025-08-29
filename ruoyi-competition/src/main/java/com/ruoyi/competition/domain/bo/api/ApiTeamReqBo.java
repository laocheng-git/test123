package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author zhangyd
 */
@Data
public class ApiTeamReqBo {

    @Data
    public static class CreateBo {

        /**
         * 队伍名称
         */
        @NotEmpty(message = "队伍名称不能为空")
        private String name;

        /**
         * 队伍描述
         */
        @NotEmpty(message = "队伍描述不能为空")
        private String desc;

        /**
         * 邀请队员ID逗号拼接
         */
        private Long[] userIds;
    }

    @Data
    public static class JoinBo {
        /**
         * 队伍名称
         */
        @NotEmpty(message = "队伍名称不能为空")
        private String name;
    }

    @Data
    public static class DismissBo {

        @NotNull
        private Long teamId;
        /**
         * 解散原因
         */
        private String reason;
    }

    @Data
    public static class QuitBo {

        @NotNull
        private Long teamId;
        /**
         * 退出原因
         */
        private String reason;
    }

    @Data
    public static class ApplyPassBo {

        /**
         * 申请ID
         */
        @NotNull
        private Long applyId;
    }

    @Data
    public static class ApplyRefuseBo {

        /**
         * 申请ID
         */
        @NotNull(message = "申请ID不能为空")
        private Long applyId;

        /**
         * 原因
         */
        private String reason;
    }

    @Data
    public static class RemoveUserBo {

        @NotNull(message = "用户业务ID不能为空")
        private Long teamUserId;

        /**
         * 队伍ID
         */
        @NotNull(message = "队伍ID不能为空")
        private Long teamId;

       /* @NotNull(message = "用户ID不能为空")
        private Long userId;*/

        /**
         * 原因
         */
        private String reason;
    }

    @Data
    public static class TransferLeaderBo {

        /**
         * 队伍ID
         */
        @NotNull(message = "队伍ID不能为空")
        private Long teamId;
        @NotNull(message = "用户ID不能为空")
        private Long userId;

        /**
         * 原因
         */
        private String reason;
    }

    @Data
    public static class InviteUserBo {

        /**
         * 队伍ID
         */
        @NotNull(message = "队伍ID不能为空")
        private Long teamId;
        @NotNull(message = "用户ID拼接不能为空")
        private String userIds;
    }
}
