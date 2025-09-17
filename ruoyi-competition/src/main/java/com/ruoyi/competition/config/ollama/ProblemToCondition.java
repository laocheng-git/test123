package com.ruoyi.competition.config.ollama;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.json.*;
import com.ruoyi.competition.config.QueryCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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
            inputs.put("question", question);
            inputs.put("cons", cons);

            JSONObject payload = new JSONObject();
            payload.put("inputs", inputs);
            payload.put("response_mode", "blocking");
            payload.put("user", "abc-123");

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
//                System.out.println(jsonResponse.toStringPretty());
                log.info(jsonResponse.toStringPretty());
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
            JSONObject data = responseJson.getJSONObject("data");
            JSONObject outputs = data.getJSONObject("outputs");
            JSONObject conditions = outputs.getJSONObject("conditions_object");
            JSONArray filters = conditions.getJSONArray("filters");
            if (filters == null || filters.size() == 0) {
                throw new RuntimeException("未获取到filters相关的数据");
            }
            List<QueryCondition> qcList = new ArrayList<>();
            for (int i = 0; i < filters.size(); i++) {
                QueryCondition qc = new QueryCondition();
                JSONObject filter = filters.getJSONObject(i);
                String field = filter.getStr("field");
                String operation = filter.getStr("op");
                Object value = filter.get("value");  // 可能是单个值或数组
                String type = filter.getStr("type");
                qc.setField(field)
                    .setOp(operation)
                    .setValue(value)
                    .setType(type);
                qcList.add(qc);
            }
            return qcList;
        } catch (Exception e) {
            throw new RuntimeException("解析筛选条件时发生错误: " + e.getMessage());
        }
    }
}
