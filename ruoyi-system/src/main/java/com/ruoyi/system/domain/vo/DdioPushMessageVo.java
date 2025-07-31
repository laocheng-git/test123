package com.ruoyi.system.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: Ddio
 * @author: zhanglj
 * @create: 2025-06-04 10:52
 */
@Data
public class DdioPushMessageVo implements Serializable {
    //批次号
    private String changeVersion;
    //组织机构数据
    private List<Org> orgSyncList;
    //用户数据
    private List<User> userSyncList;

    @Data
    public static class Org {
        // 操作类型1:新增，2:修改，3:删除
        private Integer operateType;
        //数据id
        private String operateID;
        //数据id
        private OrgSync orgSync;

        @Data
        public static class OrgSync {
            //第三方组织机构编号
            private String externalOrg;
            //第三方组织机构父编号（id）
            private String parentExtOrg;
            //组织名称
            private String orgName;
            //同级组织排序
            private String orderNum;
            //组织机构扩展字段 若设置该属性值，则会覆盖原有对应数据
            private Object extend;


        }
    }

    @Data
    public static class User {
        // 操作类型1:新增，2:修改，3:删除
        private Integer operateType;
        //数据id
        private String operateID;

        private UserSync userSync;

        @Data
        public static class UserSync {
            //企业用户名
            private String enName;
            //用户状态1:正常，3:未激活，6:冻结 用户在密信系统默认密码123456，未激活状态下进行登录需要修改密码
            private String status;
            //员工等级，
            private Integer bizStatus;
            //性别: 2:女,1:男
            private String sex;
            //生日
            private Date birthday;
            //账号对象集合,新增的时候使用
            private List<Account> accounts;
            //第三方组织机构编号集合，
            private List<Map<String, Object>> externalOrgs;
            private Account account;

            @Data
            public static class Account {
                //账号值
                private String accountValue;
                //账号类型 修改和删除操作，
                private Integer type;
            }
        }
    }
}

