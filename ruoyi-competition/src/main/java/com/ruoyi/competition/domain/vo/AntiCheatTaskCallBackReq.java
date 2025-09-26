package com.ruoyi.competition.domain.vo;

import lombok.Data;
import java.util.List;

@Data
public class AntiCheatTaskCallBackReq {

   private String job_id;
   private String status;
   private Long timestamp;
   private AntiCheatTaskCallBackResult results;
   private String error;

   @Data
   public static class AntiCheatTaskCallBackResult {
       private Double summary_score = 0.75;
       private String decision;
       private ThresholdsVO thresholds;
       private List<TopK> top_k;
   }

    @Data
    public static class ThresholdsVO {
       private Double simhash;
       private Double minhash;
       private Double jplag;
       private Double agg;
    }

    @Data
    public static class TopK {
       private String artifact_rel_path;
       private Double agg_score;
       private String overall_html_report;

    }

    @Data
    public static class TopKScores {
       private Double simhash;
       private Double minhash;
       private Double jplag;
    }
}
