package com.ruoyi.competition.config.ollama;

import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.apache.http.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 将描述转变成向量数据
 * @author chengzz
 * */
@Slf4j
@Component
public class OllamaEmbedder {
    //ollama
    @Value("${ollama.ollamaBgem3}")
    private String OLLAMA_ADDRESS;
    @Value("${ollama.modelNameBge3}")
    private String OLLAMA_MODEL;
    //dify
    @Value("${dify.bgem3Url}")
    private String OLLAMA_ADDRESS_DIFY;
    @Value("${dify.bgem3Model}")
    private String OLLAMA_MODEL_DIFY;

    private static final int RETRY_NUM = 3;  // 重试次数

    // L2 归一化方法
    private float[] l2Normalize(float[] vec) {
        float norm = 0.0f;
        for (float v : vec) {
            norm += v * v;
        }
        norm = (float) Math.sqrt(norm);

        if (norm == 0) {
            return vec;
        }

        for (int i = 0; i < vec.length; i++) {
            vec[i] /= norm;
        }
        return vec;
    }

    // 调用 Ollama API 获取文本的嵌入向量
    private float[] embedOllama(String text) throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("model", OLLAMA_MODEL);
        payload.put("prompt", text);

        for (int i = 0; i < RETRY_NUM; i++) {
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                HttpPost post = new HttpPost(OLLAMA_ADDRESS);
                post.setEntity(new StringEntity(payload.toString()));
                post.setHeader("Content-Type", "application/json");

                try (CloseableHttpResponse response = client.execute(post)) {
                    HttpEntity entity = response.getEntity();
                    String responseString = EntityUtils.toString(entity);
                    JSONObject responseJson = JSON.parseObject(responseString);

                    if (responseJson.containsKey("embedding")) {
                        float[] embedding = responseJson.getObject("embedding", float[].class);
                        return l2Normalize(embedding);  // 返回 L2 归一化后的向量
                    } else {
                        log.error("获取向量数据失败，未找到相关的向量返回结果。");
                    }
                }
            } catch (Exception e) {
                log.warn(String.format("嵌入失败 (try %d/3): %s", i + 1, e.getMessage()));
                TimeUnit.MILLISECONDS.sleep((long) (800 * (i + 1)));  // 重试等待
            }
        }
        log.error("重试 {} 次后，无法从Ollama获取嵌入数据。", RETRY_NUM );
        return new float[0];
    }

    // 调用Dify获取文本的嵌入向量
    private float[] embedDify(String text) throws Exception {
        JSONObject payload = new JSONObject();

        JSONArray texts = new JSONArray();
        texts.put(text);
        payload.put("mode", OLLAMA_MODEL_DIFY);
        payload.put("texts", texts);

        for (int i = 0; i < RETRY_NUM; i++) {
            try (CloseableHttpClient client = HttpClients.createDefault()) {
                HttpPost post = new HttpPost(OLLAMA_ADDRESS_DIFY);
                post.setEntity(new StringEntity(payload.toString()));
                post.setHeader("Content-Type", "application/json");

                try (CloseableHttpResponse response = client.execute(post)) {
                    HttpEntity entity = response.getEntity();
                    String responseString = EntityUtils.toString(entity);
                    JSONObject responseJson = JSON.parseObject(responseString);
                    if (responseJson.containsKey("data")) {
                        List<List<Object>> data = responseJson.getObject("data", List.class);
                        List<Object> firstRow = data.get(0);
                        float[] embedding = new float[firstRow.size()];
                        for (int l = 0; l < firstRow.size(); l++) {
                            embedding[l] = ((Number) firstRow.get(l)).floatValue();
                        }

                        return l2Normalize(embedding);
                    } else {
                        log.error("获取向量数据失败，未找到相关的向量返回结果。");
                    }
                }
            } catch (Exception e) {
                log.warn(String.format("嵌入失败 (try %d/3): %s", i + 1, e.getMessage()));
                TimeUnit.MILLISECONDS.sleep((long) (800L * (i + 1)));  // 重试等待
            }
        }
        log.error("重试 {} 次后，无法从Ollama获取嵌入数据。", RETRY_NUM );
        return new float[0];
    }

    // 生成文本向量
    public float[] buildVectors(String title, String description) throws Exception {
        String normalizedDescription = normalize(description);
        //Dify
        return embedDify(normalizedDescription);
        //Ollama
//        return embedOllama(normalizedDescription);
    }

    private String normalize(String text) {
        // 可以根据实际情况实现此方法，例如去除特殊字符、转小写等
        return text.trim().toLowerCase();
    }
}
