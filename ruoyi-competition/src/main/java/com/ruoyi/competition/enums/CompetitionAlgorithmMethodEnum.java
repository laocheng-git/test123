package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CompetitionAlgorithmMethodEnum {


    TEXT_CLASSIFICATION_DICHOTOMY("text_classification_dichotomy","文本分类-二分类"),
    TEXT_CLASSIFICATION_MULTI("text_classification_multi","实体识别-多分类"),
    CLASSIFICATION_MULTI("classification_multi","实体识别"),
    TEXT_RE_PRF("text_re_prf","关系抽取类"),
    TEXT_GENERATION_QUALITY("text_generation_quality","语义文本生成"),
    TEXT_EVENT_EXTRACTION_PRF("text_event_extraction_prf","事件抽取PRF"),
    GENERATION_QUALITY("generation_quality","生成类算法质量评估"),
    TEXT_QA_SEMANTIC("text_qa_semantic","智能问答场景");

    private final String code;
    private final String msg;

    public static CompetitionAlgorithmMethodEnum getObjByCode(String code) {
        for (CompetitionAlgorithmMethodEnum obj : CompetitionAlgorithmMethodEnum.values()) {
            if (obj.getCode().equals(code)) {
                return obj;
            }
        }
        return null;
    }
}
