package com.ruoyi.competition.service.impl;

import com.ruoyi.competition.config.ollama.RequirementGenerator;
import com.ruoyi.competition.domain.vo.GenerateDescriptionsVo;
import com.ruoyi.competition.service.OllamaOperateService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

/**
 * ollama操作Service业务层处理
 */
@RequiredArgsConstructor
@Service
public class OllamaOperateServiceImpl implements OllamaOperateService {

    private final RequirementGenerator requirementGenerator;
    @Override
    public String generateDescriptionsByKeyWords(GenerateDescriptionsVo vo) {
        // 生成需求描述
        return requirementGenerator.generateRequirement(
            vo.getKeyWords(),
            vo.getDemandType(),
            vo.getBelongingField(),
            vo.getTaskScene(),
            vo.getTaskDirection()
        );
    }
}
