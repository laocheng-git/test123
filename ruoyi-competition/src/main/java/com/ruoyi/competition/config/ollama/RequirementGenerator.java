package com.ruoyi.competition.config.ollama;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.configurationprocessor.json.JSONArray;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class RequirementGenerator {

    @Value("${ollama.ollamaQianWen}")
    private String apiUrl;
    @Value("${ollama.apiKey}")
    private String apiKey;
    @Value("${ollama.qianWenModel}")
    private String llmModel;
    private Map<String, String> headers;

    public RequirementGenerator() {
        this.headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        if (apiKey != null) {
            headers.put("Authorization", "Bearer " + apiKey);
        }
    }

    public String generateRequirement(String keywords, String requirementType, String requirementDomain,
                                      String taskScenario, String taskDirection) {
        String prompt = createPrompt(keywords, requirementType, requirementDomain, taskScenario, taskDirection);
        String response = callLLMApi(prompt);
        return response;
    }

    public String createPrompt(String keywords, String requirementType, String requirementDomain,
                               String taskScenario, String taskDirection) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个专业的需求分析师，需要基于提供的信息生成详细的需求描述。请按照以下思维链（Chain of Thought）步骤进行分析：\n\n")
            .append("输入信息：\n")
            .append("- 关键字：").append(keywords).append("\n")
            .append("- 需求类型：").append(requirementType).append("\n")
            .append("- 需求领域：").append(requirementDomain).append("\n")
            .append("- 任务场景：").append(taskScenario).append("\n")
            .append("- 任务方向：").append(taskDirection).append("\n\n")
            .append("参考示例：\n\n")
            .append("示例1：电商领域智能推荐\n")
            .append("输入：\n")
            .append("- 关键字：个性化推荐\n")
            .append("- 需求类型：功能需求\n")
            .append("- 需求领域：电商平台\n")
            .append("- 任务场景：用户浏览商品\n")
            .append("- 任务方向：提升购买转化率\n\n")
            .append("输出结构：\n")
            .append("1. 需求概述：构建基于用户行为分析的个性化商品推荐系统\n")
            .append("2. 背景说明：电商平台用户购买转化率低，需要通过智能推荐提升用户购物体验\n")
            .append("3. 功能要求：实时推荐算法、用户画像分析、商品标签系统等\n")
            .append("4. 性能要求：推荐响应时间<200ms，推荐准确率>85%\n")
            .append("5. 使用场景：用户首页推荐、商品详情页关联推荐、购物车推荐等\n")
            .append("6. 验收标准：用户点击率提升20%，购买转化率提升15%\n\n")
            .append("示例2：金融领域风控系统\n")
            .append("输入：\n")
            .append("- 关键字：风险控制\n")
            .append("- 需求类型：技术需求\n")
            .append("- 需求领域：金融科技\n")
            .append("- 任务场景：贷款审批流程\n")
            .append("- 任务方向：降低坏账率\n\n")
            .append("输出结构：\n")
            .append("1. 需求概述：建立智能化贷款风险评估与控制系统\n")
            .append("2. 背景说明：传统人工审批效率低且风险识别不准确，需要AI辅助决策\n")
            .append("3. 功能要求：多维度风险评分、实时欺诈检测、决策规则引擎等\n")
            .append("4. 性能要求：风险评估准确率>90%，处理时间<5秒\n")
            .append("5. 使用场景：贷款申请实时审批、存量客户风险监控等\n")
            .append("6. 验收标准：坏账率降低30%，审批效率提升50%\n\n")
            .append("示例3：教育领域学习平台\n")
            .append("输入：\n")
            .append("- 关键字：自适应学习\n")
            .append("- 需求类型：产品需求\n")
            .append("- 需求领域：在线教育\n")
            .append("- 任务场景：个性化学习路径\n")
            .append("- 任务方向：提升学习效果\n\n")
            .append("输出结构：\n")
            .append("1. 需求概述：开发基于学习者能力的自适应学习路径系统\n")
            .append("2. 背景说明：传统教学模式无法满足不同学习者的个性化需求\n")
            .append("3. 功能要求：学习能力评估、动态课程推荐、学习进度跟踪等\n")
            .append("4. 性能要求：学习路径调整实时性、推荐准确率>80%\n")
            .append("5. 使用场景：新用户能力测评、课程学习过程、复习巩固阶段\n")
            .append("6. 验收标准：学习完成率提升25%，知识掌握度提升30%\n\n")
            .append("思维链分析过程：\n\n")
            .append("步骤1：理解核心需求\n")
            .append("首先分析关键字\"").append(keywords).append("\"在\"").append(requirementDomain).append("\"领域中的含义和重要性。\n\n")
            .append("步骤2：场景分析\n")
            .append("在\"").append(taskScenario).append("\"场景下，分析用户可能面临的具体问题和挑战。\n\n")
            .append("步骤3：目标导向分析\n")
            .append("基于\"").append(taskDirection).append("\"方向，明确需求要解决的核心目标和期望成果。\n\n")
            .append("步骤4：需求类型匹配\n")
            .append("结合\"").append(requirementType).append("\"类型，确定需求的具体表现形式和实现方式。\n\n")
            .append("步骤5：需求整合\n")
            .append("将以上分析整合，形成完整、清晰、可执行的需求描述。\n\n")
            .append("请按照上述思维链进行分析，并参考示例的输出结构，最终输出一个详细的需求描述。\n\n")
            .append("重要格式要求：\n")
            .append("- 请使用普通文本格式输出，不要使用markdown格式\n")
            .append("- 不要使用**加粗**、#标题、-列表等markdown语法\n")
            .append("- 直接使用数字编号和冒号来组织内容\n")
            .append("- 每个部分之间用空行分隔\n\n")
            .append("输出要求包含以下6个部分：\n\n")
            .append("1. 需求概述：简要说明需求的核心内容\n")
            .append("2. 背景说明：描述需求产生的背景和重要性\n")
            .append("3. 功能要求：具体的功能需求列表（至少3-5个具体功能点）\n")
            .append("4. 性能要求：相关的性能指标和约束（包含具体数值指标）\n")
            .append("5. 使用场景：详细的使用场景描述（至少2-3个场景）\n")
            .append("6. 验收标准：明确的验收标准和成功指标（包含可量化的指标）\n\n")
            .append("请确保生成的需求描述具有以下特点：\n")
            .append("- 逻辑清晰，结构完整\n")
            .append("- 描述具体，可操作性强\n")
            .append("- 考虑实际应用场景\n")
            .append("- 包含可衡量的指标\n")
            .append("- 内容详实，每个部分都有具体的描述\n")
            .append("- 使用普通文本格式，避免任何markdown语法\n\n")
            .append("输出：\n");
        return prompt.toString();
    }

    public String callLLMApi(String prompt) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = createPostRequest(prompt);
            try (CloseableHttpResponse response = client.execute(post)) {
                return handleResponse(response);
            } catch (Exception e) {
                throw new RuntimeException("请求执行失败: " + e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException("HTTP客户端创建失败:  " + e.getMessage());
        }
    }

    private HttpPost createPostRequest(String prompt) {
        HttpPost post = new HttpPost(apiUrl);
        JSONObject json = new JSONObject();
        try {
            json.put("model", llmModel);
            json.put("messages", createMessagesArray(prompt));
            json.put("temperature", 0.7);
            json.put("max_tokens", 2000);
        } catch (Exception e) {
            throw new RuntimeException("创建请求模型数据异常: " + e);
        }
        post.setEntity(new StringEntity(json.toString(), "UTF-8"));
        post.setHeader("Content-Type", "application/json");
        post.setHeader("Authorization", "Bearer " + apiKey);
        addCustomHeaders(post);
        return post;
    }

    private JSONArray createMessagesArray(String prompt) {
        JSONArray messages = new JSONArray();
        try {
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);
            messages.put(message);
        } catch (Exception e) {
            throw new RuntimeException("创建请求模型数据异常: " + e);
        }
        return messages;
    }

    private void addCustomHeaders(HttpPost post) {
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            post.setHeader(entry.getKey(), entry.getValue());
        }
    }

    private String handleResponse(CloseableHttpResponse response) {
        try {
            HttpEntity entity = response.getEntity();
            String responseString = EntityUtils.toString(entity);
            JSONObject responseJson = new JSONObject(responseString);
            if (responseJson.has("error")) {
                return "生成失败: " + responseJson.getString("error");
            }
            if (responseJson.has("choices")) {
                JSONArray choices = responseJson.getJSONArray("choices");
                if (choices.length() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    return extractMessageFromChoice(choice);
                }
            }
            if (responseJson.has("content")) {
                return responseJson.getString("content");
            }
            return "无法解析API响应";
        } catch (Exception e) {
            throw new RuntimeException("响应解析异常: " + e.getMessage());
        }
    }

    private String extractMessageFromChoice(JSONObject choice) {
        try {
            if (choice.has("message")) {
                JSONObject message = choice.getJSONObject("message");
                return message.getString("content");
            }
            return "响应中无有效消息";
        } catch (Exception e) {
            throw new RuntimeException("提取消息异常: " + e.getMessage());
        }
    }
}
