package com.ruoyi.test;

import com.ruoyi.competition.jobs.ModelCalcScoreJob;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@Slf4j
@SpringBootTest
public class CalcScoreTest {

    @Resource
    private ModelCalcScoreJob modelCalcScoreJob;

    @Test
    public void calcScore() {
        modelCalcScoreJob.calcScore();
    }
}
