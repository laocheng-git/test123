package com.ruoyi.test;

import com.ruoyi.competition.jobs.ModelCalcScoreJob;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import javax.annotation.Resource;

@SpringBootTest // 此注解只能在 springboot 主包下使用 需包含 main 方法与 yml 配置文件
@DisplayName("获取模型分数")
public class ModelScoreTest {

    @Resource
    private ModelCalcScoreJob modelCalcScoreJob;

    @Test
    public void test() {
        modelCalcScoreJob.calcScore();
    }
}
