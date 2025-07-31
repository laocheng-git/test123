package com.ruoyi.system.service;

import com.ruoyi.system.domain.vo.MigrateUserImportVo;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Auther: rj
 * @Date: 2025/03/11/18:24
 * @Description:
 */
public interface UserImportService {

    void importUserData(List<MigrateUserImportVo> userList);
}
