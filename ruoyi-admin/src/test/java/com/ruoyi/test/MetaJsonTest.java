package com.ruoyi.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.competition.domain.vo.AutoScoreMetaJson;

import java.io.File;
import java.util.Arrays;

public class MetaJsonTest {

    public static void main(String[] args) throws Exception {
        AutoScoreMetaJson.Resources resources = new AutoScoreMetaJson.Resources();
        resources.setCpu(1);
        resources.setMemory("1Gi");
        resources.setGpus(0);
        // Create container object
        AutoScoreMetaJson.Container container = new AutoScoreMetaJson.Container();
        container.setImage("python:3.10-slim");
        container.setCmd(Arrays.asList(
            "python",
            "-c",
            "import csv,os;os.makedirs('output',exist_ok=True);open('output/pred.csv','w',encoding='utf-8').write(open('output/pred.csv','r',encoding='utf-8').read() if os.path.exists('output/pred.csv') else \"id,report\n1,今天天气晴朗，适合开展社区活动。\n2,报告指出项目进展顺利，后续将进行用户测试。\n\")"
        ));

        // Create the JobMeta object
        AutoScoreMetaJson jobMeta = new AutoScoreMetaJson();
        jobMeta.setJob_id("text-event-demo-001");
        jobMeta.setTask_type("text");
        jobMeta.setScorer("text_event_analysis");
        jobMeta.setInput_uri("file://./input");
        jobMeta.setOutput_uri("file://./output");
        jobMeta.setTime_limit(60);
        jobMeta.setResources(resources);
        jobMeta.setContainer(container);

        // Write to file using Jackson
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File("meta.json"), jobMeta);

        System.out.println("meta.json file has been created.");
    }
}
