package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ApiCompetiontionReqBo {

    @Data
    public static class CompetiontionInfoBo {

        /**
         * 赛事类型ID
         */
        private Long typeId;

        /**
         * 赛事名称
         */
        private String competitionName;

        /**
         * 赛事模式ID
         */
        private Long modelTypeId;

        /**
         * 阶段
         */
        private Long status;

        /**
         * 发布范围ID
         */
        private Long publishScopeId;

        /**
         * 排序 0 发布时间  1 热门
         */
        private Long orderType=0L;

        /**
         * 开发语言
         */
        private String devLanguage;

    }

    @Data
    public static class TeamApplyBo {
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

//        @NotNull(message = "参赛资料ID")
        private Long applyFileId;

        @NotNull(message = "团队ID不能为空")
        private Long teamId;
    }

    @Data
    public static class PersonalApplyBo {
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

//        @NotNull(message = "参赛资料")
        private Long applyFileId;
    }

    @Data
    public static class CollectBo {

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

    }

    @Data
    public static class CancelCollectBo {

        /**
         * 取消收藏ID
         */
        @NotNull(message = "收藏ID不能为空")
        private Long id;
        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;
    }
}
