package com.ruoyi.competition.config.milvus;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.ruoyi.competition.config.ollama.OllamaEmbedder;
import com.ruoyi.competition.domain.MilvusOptrate;
import com.ruoyi.competition.domain.vo.MilvusOptrateVo;
import io.milvus.client.MilvusServiceClient;
import io.milvus.common.clientenum.ConsistencyLevelEnum;
import io.milvus.grpc.DataType;
import io.milvus.grpc.MutationResult;
import io.milvus.grpc.SearchResults;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import io.milvus.param.R;
import io.milvus.param.RpcStatus;
import io.milvus.param.collection.CreateCollectionParam;
import io.milvus.param.collection.FieldType;
import io.milvus.param.collection.HasCollectionParam;
import io.milvus.param.collection.LoadCollectionParam;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.highlevel.dml.DeleteIdsParam;
import io.milvus.param.highlevel.dml.QuerySimpleParam;
import io.milvus.param.highlevel.dml.response.DeleteResponse;
import io.milvus.param.highlevel.dml.response.QueryResponse;
import io.milvus.param.index.CreateIndexParam;
import io.milvus.response.QueryResultsWrapper;
import io.milvus.response.SearchResultsWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 需求向量操作管理
 * @author czz
 * */
@Slf4j
@RequiredArgsConstructor
@Component
public class MilvusDemandClient {
    @Value("${milvus.collectionDemandName}")
    private String COLLECTION_NAME;
    @Value("${milvus.vectorDIM}")
    private int VECTOR_DIM;//向量维度
    @Value("${milvus.vectorField}")
    private String VECTOR_FIELD;

    private final MilvusServiceClient client;
    private final OllamaEmbedder ollamaEmbedder;

    /**
     * 创建Collection
     * */
    public R<RpcStatus> createCollection() {
        FieldType id = FieldType.newBuilder()
            .withName("demand_id")
            .withDataType(DataType.Int64)
            .withPrimaryKey(true)
            .withAutoID(false)
            .withDescription("主键")
            .build();
        FieldType type_id  = FieldType.newBuilder()
            .withName("title")
            .withDataType(DataType.VarChar)
            .withMaxLength(500)
            .withDescription("标题名称")
            .build();
        FieldType title  = FieldType.newBuilder()
            .withName("description")
            .withDataType(DataType.VarChar)
            .withMaxLength(10000)
            .withDescription("描述")
            .build();

        //向量字段
        FieldType vector = FieldType.newBuilder()
            .withName(VECTOR_FIELD)
            .withDataType(DataType.FloatVector)
            .withDimension(VECTOR_DIM)
            .withDescription(VECTOR_FIELD)
            .build();

        CreateCollectionParam param = CreateCollectionParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .addFieldType(id)
            .addFieldType(type_id)
            .addFieldType(title)
            .addFieldType(vector)
            .build();

        R<RpcStatus> response = client.createCollection(param);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("创建collection失败： {}", response.getMessage());
        }
        return response;
    }

    /**
     *判断collection是否存在
     * */
    public Boolean isExitCollection(){
        R<Boolean> response = client.hasCollection(
            HasCollectionParam.newBuilder()
                .withCollectionName(COLLECTION_NAME)
                .build());
        return response.getData();
    }

    /**
     *加载milvus集合
     * */
    public R<RpcStatus> loadCollection() {
        LoadCollectionParam param = LoadCollectionParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .withReplicaNumber(1)
            .withSyncLoad(Boolean.TRUE)
            .withSyncLoadWaitingInterval(500L)
            .withSyncLoadWaitingTimeout(30L)
            .build();
        R<RpcStatus> response = client.loadCollection(param);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("加载milvus集合失败： {}", response.getMessage());
        }
        return response;
    }

    /**
     *创建索引
     * */
    public R<RpcStatus> createIndex() throws JsonProcessingException {
        // 构造 HNSW 索引的额外参数
        Map<String, Object> extraParams = new HashMap<>();
        extraParams.put("M", "32"); // 控制每个节点的连接数
        extraParams.put("efConstruction", "200");//索引构建精度，精度越大内存、时间消耗越多

        CreateIndexParam param = CreateIndexParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .withFieldName(VECTOR_FIELD)
            .withIndexType(IndexType.HNSW)
            .withMetricType(MetricType.IP)
            .withExtraParam(new ObjectMapper().writeValueAsString(extraParams))
            .build();
        R<RpcStatus> response = client.createIndex(param);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("创建milvus索引失败： {}", response.getMessage());
        }
        return response;
    }

    /**
     *插入向量数据
     * */
    public void insertMilvus(MilvusOptrate record){
        try{
            List<InsertParam.Field> fields = new ArrayList<>();
            fields.add(new InsertParam.Field("demand_id", Collections.singletonList(record.getDemand_id())));
            fields.add(new InsertParam.Field("title", Collections.singletonList(record.getTitle())));
            fields.add(new InsertParam.Field("description", Collections.singletonList(record.getDescription())));
            //获取模型数据
            float[] targetVectors = ollamaEmbedder.buildVectors("", record.getDescription());
            List<Float> targetVectorsList = new ArrayList<>(targetVectors.length);
            for (float value : targetVectors) {
                targetVectorsList.add(value);
            }
            fields.add(new InsertParam.Field("emb_doc", Collections.singletonList(targetVectorsList)));
            InsertParam insertParam = InsertParam.newBuilder()
                .withCollectionName(COLLECTION_NAME)
                .withFields(fields)
                .build();
            R<MutationResult> response = client.insert(insertParam);
            if (response.getStatus() != R.Status.Success.getCode()) {
                log.error("向量数据入库失败，status: {}", response.getStatus());
            }
        }catch(Exception e){
            log.error("向量数据入库异常:" + e);
        }
    }

    /**
     *修改数据
     * */
//    public void updateMilvus(FaqRecord record) {
//        List<InsertParam.Field> fields = new ArrayList<>();
//        fields.add(new InsertParam.Field("id", Collections.singletonList(Long.valueOf(record.getId()))));
//        fields.add(new InsertParam.Field("type_id", Collections.singletonList(Long.valueOf(record.getTypeId()))));
//        fields.add(new InsertParam.Field("title", Collections.singletonList(record.getTitle())));
//        fields.add(new InsertParam.Field("content", Collections.singletonList(record.getContent())));
//        fields.add(new InsertParam.Field("title_vector", embeddingClient.getEmbedding(record.getTitle())));
//        UpsertParam insertParam = UpsertParam.newBuilder()
//            .withCollectionName(COLLECTION_NAME)
//            .withFields(fields)
//            .build();
//        R<MutationResult> response = client.upsert(insertParam);
//        if (response.getStatus() != R.Status.Success.getCode()) {
//            System.out.println(response.getMessage());
//        }
//    }

    /**
     *获取向量集合数据
     * */
    public List<QueryResultsWrapper.RowRecord> list(){
        List<QueryResultsWrapper.RowRecord> rowRecords = new ArrayList<>();
        QuerySimpleParam querySimpleParam = QuerySimpleParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .withOutputFields(Lists.newArrayList("*"))
            .withFilter("demand_id > 0")
            .withLimit(100L)
            .withOffset(0L)
            .build();
        R<QueryResponse> response = client.query(querySimpleParam);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("获取向量集合数据失败： {}", response.getMessage());
        }

        for (QueryResultsWrapper.RowRecord rowRecord : response.getData().getRowRecords()) {
            rowRecords.add(rowRecord);
        }
        return rowRecords;
    }

    /**
     * 通过ids删除数据
     *
     * @return
     */
    public void delete(List<Long> ids) {
        DeleteIdsParam param = DeleteIdsParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .withPrimaryIds(ids)
            .build();

        R<DeleteResponse> response = client.delete(param);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("删除向量数据失败： {}", response.getMessage());
        }
    }

    /**
     * 比较向量相似度
     * */
    public List<MilvusOptrateVo> search(List<Long> ids, String keyword,int topk) throws Exception {
        List<MilvusOptrateVo> result = new ArrayList<>();
        float[] targetVectors = ollamaEmbedder.buildVectors("", keyword);
        List<Float> targetVectorsList = new ArrayList<>(targetVectors.length);
        for (float value : targetVectors) {
            targetVectorsList.add(value);
        }
        //查询条件
        String expr = "demand_id in [" +
                ids.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(", ")) +
                "]";
        SearchParam param = SearchParam.newBuilder()
            .withCollectionName(COLLECTION_NAME)
            .withMetricType(MetricType.IP)
            .withTopK(topk)
            .withVectors(Collections.singletonList(targetVectorsList))
            .withVectorFieldName(VECTOR_FIELD)
            .withConsistencyLevel(ConsistencyLevelEnum.EVENTUALLY)
            .withOutFields(Arrays.asList("demand_id", "title" ,"description"))
            .withParams("{\"nprobe\":10}")
            .withExpr(expr)//查询条件
            .build();
        R<SearchResults> response = client.search(param);
        if (response.getStatus() != R.Status.Success.getCode()) {
            log.error("比较向量相似度失败： {}", response.getMessage());
        }
        SearchResultsWrapper wrapper = new SearchResultsWrapper(response.getData().getResults());
        List<SearchResultsWrapper.IDScore> scores = wrapper.getIDScore(0);
        for (SearchResultsWrapper.IDScore score:scores) {
            Float scoreValue = score.getScore();
            Map<String, Object> fieldValues = score.getFieldValues();
            MilvusOptrateVo vo = JSON.parseObject(JSON.toJSONString(fieldValues), MilvusOptrateVo.class);
            vo.setSimilarity(scoreValue);
            result.add(vo);
        }
        return result;
    }
}
