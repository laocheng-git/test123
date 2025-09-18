package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
public class FeedbackEvaluationCompareVO {

    private List<FeedbackEvaluationCompareBaseItem> baseItems;
    private List<FeedbackEvaluationCompareScoreItem> scoreItems;
    private List<FeedbackEvaluationCompareDataItem> itemDetailList;
/*    private List<FeedbackEvaluationCompareDataItem> contributionItemList;
    private List<FeedbackEvaluationCompareDataItem> realismItemList;*/

    @Data
    public static class FeedbackEvaluationCompareBaseItem {
        /**
         * 模型名称
         */
        @ExcelProperty(value = "模型名称")
        private String modelName;

        /**
         * 提交单位
         */
        @ExcelProperty(value = "提交单位")
        private String subUnit;

        /**
         * 提交部门
         */
        @ExcelProperty(value = "提交部门")
        private String subDept;

        /**
         * 关键词
         */
        @ExcelProperty(value = "关键词")
        private String keyWords;

        /**
         * 相似度
         */
        @ExcelProperty(value = "相似度")
        private String similarity;

        /**
         * 反馈分数
         */
        @ExcelProperty(value = "反馈分数")
        private Double feedbackScore;

        /**
         * 提交时间
         */
        @ExcelProperty(value = "提交时间")
        private Date subTime;

        /**
         * 模型id
         */
        @ExcelProperty(value = "模型id")
        private Long modelId;

        /**
         * 技术分类  java\python\c\c++
         */
        @ExcelProperty(value = "技术分类")
        private String techniqueClass;
        /**
         * 所属领域  H、L、K、HJJ
         */
        @ExcelProperty(value = "所属领域")
        private String belongingField;

        /**
         * 任务场景
         */
        private Long taskScene;
        /**
         * 任务方向
         */
        private Long taskDirection;
    }
    @Data
    public static class FeedbackEvaluationCompareScoreItem {
        /**
         * 指标名称
         */
        private Long modelId;
        private String modelName;

        private Double score;
    }

    @Data
    public static class FeedbackEvaluationCompareDataItem {
        /**
         * 标题
         */
        private String titleName;

        private List<FeedbackEvaluationCompareDataItemDetail> detailList;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class FeedbackEvaluationCompareDataItemDetail {

        private String nodeName;

        private List<ModelNodeScoreVO> modelNodeScoreList;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class ModelNodeScoreVO {

        private Long modelId;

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


