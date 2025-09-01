package com.ruoyi.test;

import com.ruoyi.competition.service.IBizCompetitionApplyService;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class CompetitionTest {

    @Autowired
    private ICompetitionSynStatusService competitionSynStatusService;

    @Autowired
    private IBizCompetitionApplyService bizCompetitionApplyService;

//    @Test
//    public void synStatus()
//    {
//        competitionSynStatusService.autoPublishResult(101L);
//    }

  /*  public static void main(String[] args) {

        Double aDouble = DoubleUtils.randomScale2Value(80, 100);
        System.out.println(aDouble);
    }*/

    @Test
    public void synStatusById()
    {
//        bizCompetitionApplyService.testPassIncre(47L);
    }

}
