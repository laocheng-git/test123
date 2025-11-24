package com.ruoyi.test;

import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import io.milvus.param.R;
import io.milvus.param.collection.HasCollectionParam;

public class MilvusConnectionTest {

    private static final String HOST = "192.168.1.203";
    private static final int PORT = 19530;

    public static void main(String[] args) {
        System.out.println("=== Milvus 连接测试 ===");

        MilvusServiceClient client = null;
        try {
            // 1. 创建连接
            client = createConnection();

            // 2. 测试连接状态
            testConnection(client);

//            insertDemo(client);

            System.out.println("✅ 所有测试通过！");

        } catch (Exception e) {
            System.err.println("❌ 测试失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭连接
            if (client != null) {
                client.close();
                System.out.println("🔌 连接已关闭");
            }
        }
    }

    private static void insertDemo() {
//        MilvusOptrate record  = new MilvusOptrate()
//            .setDemand_id(1L)
//            .setTitle("11223")
//            .setDescription("234256");
//        MilvusServiceClient client = createConnection();
//
//        List<InsertParam.Field> fields = new ArrayList<>();
//        fields.add(new InsertParam.Field("demand_id", Collections.singletonList(record.getDemand_id())));
//        fields.add(new InsertParam.Field("title", Collections.singletonList(record.getTitle())));
//        fields.add(new InsertParam.Field("description", Collections.singletonList(record.getDescription())));
//
//        //获取模型数据
//        float[] targetVectors = ollamaEmbedder.buildVectors("", record.getDescription());
//        List<Float> targetVectorsList = new ArrayList<>(targetVectors.length);
//        for (float value : targetVectors) {
//            targetVectorsList.add(value);
//        }
//        fields.add(new InsertParam.Field("emb_doc", Collections.singletonList(targetVectorsList)));
//        InsertParam insertParam = InsertParam.newBuilder()
//            .withCollectionName(COLLECTION_NAME)
//            .withFields(fields)
//            .build();
//        R<MutationResult> response = client.insert(insertParam);
//        client.insert();
    }

    /**
     * 创建 Milvus 连接
     */
    private static MilvusServiceClient createConnection() {
        System.out.println("1. 正在连接 Milvus...");

        ConnectParam connectParam = ConnectParam.newBuilder()
            .withHost(HOST)
            .withPort(PORT)
            .withConnectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .withKeepAliveTime(10, java.util.concurrent.TimeUnit.SECONDS)
            .withKeepAliveTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .build();

        MilvusServiceClient client = new MilvusServiceClient(connectParam);

        System.out.println("✅ Milvus 客户端创建成功");
        return client;
    }

    /**
     * 测试连接状态
     */
    private static void testConnection(MilvusServiceClient client) {
        System.out.println("2. 测试连接状态...");

        R<Boolean> response = client.hasCollection(HasCollectionParam.newBuilder()
            .withCollectionName("non_existent_collection")
            .build());

        if (response.getStatus() == R.Status.Success.getCode()) {
            System.out.println("✅ 连接测试成功");
        } else {
            throw new RuntimeException("连接测试失败: " + response.getMessage());
        }
    }




}
