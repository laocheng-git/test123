package com.ruoyi.test;

import com.ruoyi.competition.domain.bo.TeamHighScoreModelReqBo;
import com.ruoyi.competition.domain.vo.CompetitionTeamHighScoreModelVo;
import com.ruoyi.competition.service.IBizCompetitionModelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import javax.annotation.Resource;
import java.util.List;

@SpringBootTest // 此注解只能在 springboot 主包下使用 需包含 main 方法与 yml 配置文件
@DisplayName("计算获取最高分")
public class TestHighScore {

    @Resource
    private IBizCompetitionModelService iBizCompetitionModelService;
    @Test
    public void testGetHighScore() {
        TeamHighScoreModelReqBo bo = new TeamHighScoreModelReqBo();
        bo.setCompetitionId(122L);
        List<CompetitionTeamHighScoreModelVo> teamHighScoreList = iBizCompetitionModelService.getTeamHighScoreList(bo);
        System.out.println(teamHighScoreList);
    }
}
