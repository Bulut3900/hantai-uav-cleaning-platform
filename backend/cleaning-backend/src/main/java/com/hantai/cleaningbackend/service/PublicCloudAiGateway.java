package com.hantai.cleaningbackend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PublicCloudAiGateway implements AiInferenceGateway {

    private final ChatClient chatClient;

    public PublicCloudAiGateway(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public String analyzeWorkRecord(String recordInfo) {
        try {
            String prompt = """
                这是一条无人机清洗作业记录：%s
                请判断：
                1. 作业效率是否正常（标准约 1000㎡/小时）
                2. 是否存在需要关注的异常（如效率过低、超时）
                3. 用一句话总结
                信息不足时直接说无法判断。
                请严格输出 JSON 格式，不要带 markdown 标记：
                {"efficiency":"normal/slow/fast/unknown","has_issue":true/false,"summary":"..."}
                """.formatted(recordInfo);

            return chatClient.prompt().user(prompt).call().content();
        } catch (Exception e) {
            log.error("AI 分析失败，进入兜底逻辑", e);
            return "{\"efficiency\":\"unknown\",\"has_issue\":false,\"summary\":\"AI分析失败，请人工复核\"}";
        }
    }

    @Override
    public String analyzeDroneHealth(String droneInfo) {
        try {
            String prompt = """
                你是一个工业级无人机（九思 D15R 高压清洗机）的维保专家。
                请根据以下设备的历史数据，给出健康评估和维保建议。
                
                【必须严格遵守的维保规则】
                1. 首保（小保）：累计飞行满 100 小时。需检查桨叶、紧固件、喷嘴磨损。
                2. 大保（深度维保）：累计飞行满 300 小时。需更换电机轴承、高压水泵密封圈、整机线路检测。
                3. 日历期限：无论飞行时长多少，满 6 个月必须进行电池健康度检测与固件升级。
                
                设备数据如下：
                %s
                
                请根据数据判断它处于哪个阶段：
                - 如果 >= 300小时，health_score 降低至 60 以下，need_maintenance 必须为 true，suggestion 提示大保。
                - 如果 >= 100小时 且 < 300小时，health_score 降至 75 左右，need_maintenance 必须为 true，suggestion 提示小保。
                - 如果 < 100小时，且无异常记录，health_score 在 90 以上，need_maintenance 为 false。
                
                请严格输出 JSON 格式，不要带 markdown 标记，不要加任何解释文字，直接输出：
                {"health_score": 0到100的数字, "need_maintenance": true或false, "suggestion": "维修建议文本"}
                """.formatted(droneInfo);

            return chatClient.prompt().user(prompt).call().content();
        } catch (Exception e) {
            log.error("设备健康 AI 分析失败", e);
            return "{\"health_score\": 0, \"need_maintenance\": true, \"suggestion\": \"AI分析失败，请人工检修\"}";
        }
    }
}

