package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CompetitionAlgorithmMethodEnum {

    CLASSIFICATION("classification","实体识别"),
    TEXT_CLASSIFICATION_PRF("text_classification_prf","文本分类"),
    TEXT_RE_PRF("text_re_prf","关系抽取类PRF"),
    TEXT_GENERATION_QUALITY("text_generation_quality","生成类算法"),
    TEXT_EVENT_EXTRACTION_PRF("text_event_extraction_prf","事件抽取PRF"),
    TEXT_GENERATION_SEMANTIC("text_generation_semantic","反馈技术分类"),
    TEXT_QA_SEMANTIC("text_qa_semantic","智能问答场景");

    private final String code;
    private final String msg;
}
