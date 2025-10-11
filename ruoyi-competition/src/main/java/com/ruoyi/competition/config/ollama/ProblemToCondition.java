package com.ruoyi.competition.config.ollama;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.competition.config.QueryCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  问题描述转查询条件
 * @author chengzz
 * */
@Slf4j
@Component
public class ProblemToCondition {

    @Value("${ollama.problemToCondition}")
    private String url;
    @Value("${ollama.problemToken}")
    private String token;

    public List<QueryCondition> generateRequirement(String question, String cons) {
        List<QueryCondition> finalList = new ArrayList<>();
        try {
            // 创建连接
            URL endpoint = new URL(url);
            HttpURLConnection conn = (HttpURLConnection) endpoint.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", token);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000); // 30 秒
            conn.setReadTimeout(30000);

            // 构造请求体
            JSONObject inputs = new JSONObject();
            inputs.set("question", question);
            inputs.set("cons", cons);

            JSONObject payload = new JSONObject();
            payload.set("inputs", inputs);
            payload.set("response_mode", "blocking");
            payload.set("user", "abc-123");

            // 发送请求体
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = payload.toString().getBytes(StandardCharsets.UTF_8);
                os.write(input);
                os.flush();
            }

            // 获取响应
            int status = conn.getResponseCode();
            InputStream responseStream = (status >= 200 && status < 300) ?
                conn.getInputStream() : conn.getErrorStream();

            // 解析
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                JSONObject jsonResponse = JSONUtil.parseObj(sb.toString());
                log.info("模型返回数据：" + jsonResponse.toStringPretty());
                finalList = parseFilters(jsonResponse);
            }
        } catch (Exception e) {
            log.error("请求问题描述转查询条件工作流异常:" + e);
            throw new RuntimeException("请求问题描述转查询条件工作流异常");
        }
        return finalList;
    }

    /**
     * 解析响应数据
     * */
    private List<QueryCondition> parseFilters(JSONObject responseJson) {
        try {
            JSONObject outputs = responseJson
                .getJSONObject("data")
                .getJSONObject("outputs");
            JSONArray filters = outputs
                .getJSONObject("conditions_object")
                .getJSONArray("filters");
            if (CollUtil.isEmpty(filters)) {
                throw new RuntimeException("未获取到filters相关的数据");
            }
            return filters.stream()
                .map(obj -> (JSONObject) obj)
                .map(filter -> new QueryCondition()
                    .setField(filter.getStr("field"))
                    .setOp(filter.getStr("op"))
                    .setValue(filter.get("value")) // 可能是单个值或数组
                    .setType(filter.getStr("type")))
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("解析筛选条件时发生错误: " + e.getMessage());
        }
    }
}
