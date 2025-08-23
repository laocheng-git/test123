package com.ruoyi.competition.service;


import com.ruoyi.competition.domain.vo.GenerateDescriptionsVo;

/**
 * ollama操作Service接口
 */
public interface OllamaOperateService {

    String generateDescriptionsByKeyWords(GenerateDescriptionsVo vo);

}
