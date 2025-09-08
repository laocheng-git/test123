package com.ruoyi.competition.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
public class FeedbackEvaluationCompareVO {

    private List<FeedbackEvaluationCompareBaseItem> baseItems;
    private List<FeedbackEvaluationCompareScoreItem> scoreItems;
    private List<FeedbackEvaluationCompareDataItem> qualityItemList;
    private List<FeedbackEvaluationCompareDataItem> contributionItemList;
    private List<FeedbackEvaluationCompareDataItem> realismItemList;

    @Data
    public static class FeedbackEvaluationCompareBaseItem {
        /**
         * 模型领域
         */
        private String modelField;
        private String modelFieldDesc;

        private String name;
        /**
         * 技术分类
         */
        private Long techClass;
        private String techClassDesc;

        /**
         * 注册时间
         */
        private Date registTime;

        /**
         * 提交人USER_ID
         */
        private Long submitUserId;

        /**
         * 提交人名称
         */
        private String submitUserName;

        /**
         * 工作单位
         */
        private String workPlace;

        /**
         * 联系电话
         */
        private String phone;

        /**
         * 部门
         */
        private String deptName;
    }
    @Data
    public static class FeedbackEvaluationCompareScoreItem {
        /**
         * 指标名称
         */
        private String name;

        private Double socre;
    }

    @Data
    public static class FeedbackEvaluationCompareDataItem {
        /**
         * 指标名称
         */
        private String nodeName;

        private List<FeedbackEvaluationCompareDataItemDetail> detailList;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class FeedbackEvaluationCompareDataItemDetail {
        /**
         * 模型
         */
        private String modelName;

        /**
         * 分数
         */
        private Double score;
    }
}


