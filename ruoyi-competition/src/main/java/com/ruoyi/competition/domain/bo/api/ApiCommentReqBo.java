package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
public class ApiCommentReqBo {

    @Data
    public static class AddCompetitionCommentBo {

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 评论内容
         */
        @NotEmpty(message = "评论内容不能为空")
        private String content;

        /**
         * 父级评论ID
         */
        private Long parentId;
    }

    @Data
    public static class AddCommentBo {

        /**
         * 赛事ID
         */
//        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 需求ID
         */
//        @NotNull(message = "需求ID不能为空")
        private Long demandId;

        /**
         * 评论内容
         */
        @NotEmpty(message = "评论内容不能为空")
        private String content;

        /**
         * 父级评论ID
         */
        private Long parentId;
    }

    @Data
    public static class CollectCommentBo {

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 评论内容
         */
        @NotNull(message = "评论ID不能为空")
        private Long id;
    }

    @Data
    public static class CancelCollectCommentBo {

        /**
         * 收藏ID
         */
        @NotNull(message = "收藏ID不能为空")
        private Long collectId;

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 评论内容
         */
        @NotNull(message = "评论ID不能为空")
        private Long id;
    }

    @Data
    public static class LikeCommentBo {

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 评论ID
         */
        @NotNull(message = "评论ID不能为空")
        private Long id;
    }

    @Data
    public static class CancelLikeCommentBo {

        @NotNull(message = "点赞ID不能为空")
        private Long likeId;

        /**
         * 赛事ID
         */
        @NotNull(message = "赛事ID不能为空")
        private Long competitionId;

        /**
         * 评论ID
         */
        @NotNull(message = "评论ID不能为空")
        private Long id;
    }
}
