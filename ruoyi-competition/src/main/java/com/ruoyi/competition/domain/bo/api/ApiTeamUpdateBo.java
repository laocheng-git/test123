package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class ApiTeamUpdateBo implements Serializable {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 团队名称
     */
    @NotBlank(message = "团队名称不能为空")
    private String teamName;

    /**
     * 团队描述
     */
    @NotBlank(message = "团队描述不能为空")
    private String teamDesc;
}
