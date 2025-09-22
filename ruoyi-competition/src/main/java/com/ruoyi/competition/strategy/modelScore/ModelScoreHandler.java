package com.ruoyi.competition.strategy.modelScore;

public interface ModelScoreHandler {

    /**
     * 获取算法
     * @return
     */
    String getAlgorithmMethod();

    void autoScore(Long modelId, Long competitionId, String ipfsCid, String folderName);
}
