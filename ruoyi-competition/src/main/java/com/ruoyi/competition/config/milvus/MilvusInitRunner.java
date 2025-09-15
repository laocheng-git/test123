package com.ruoyi.competition.config.milvus;

import io.milvus.param.R;
import io.milvus.param.RpcStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MilvusInitRunner implements ApplicationRunner {

    private final MilvusDemandClient milvusDemandClient;

    private final MilvusModelSelectionClient milvusModelSelectionClient;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Milvus init start...");
        /*需求*/
        Boolean exitCollection = milvusDemandClient.isExitCollection();
        log.info("Milvus check demand collection [FAQ] exits Result: " + exitCollection);
        if (!exitCollection) {
            R<RpcStatus> createResult = milvusDemandClient.createCollection();
            log.info("Milvus create demand collection [FAQ] result: {}", createResult);
            R<RpcStatus> index = milvusDemandClient.createIndex();
            log.info("Milvus create demand index result: {}", index);
            R<RpcStatus> loadResult = milvusDemandClient.loadCollection();
            log.info("Milvus load demand collection result: {}", loadResult);
        }
        /*模型遴选*/
        Boolean modelExitCollection = milvusModelSelectionClient.isExitCollection();
        log.info("Milvus check modelSelection collection [FAQ] exits Result: " + modelExitCollection);
        if(!modelExitCollection){
            R<RpcStatus> createModelSelectionResult = milvusModelSelectionClient.createCollection();
            log.info("Milvus create modelSelection collection [FAQ] result: {}", createModelSelectionResult);
            R<RpcStatus> modelSelectionIndex = milvusModelSelectionClient.createIndex();
            log.info("Milvus create modelSelection index result: {}", modelSelectionIndex);
            R<RpcStatus> modelSelectionLoadResult = milvusModelSelectionClient.loadCollection();
            log.info("Milvus load modelSelection collection result: {}", modelSelectionLoadResult);
        }
        log.info("Milvus init end...");
    }
}
