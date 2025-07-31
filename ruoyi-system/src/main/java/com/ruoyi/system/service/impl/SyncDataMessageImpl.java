package com.ruoyi.system.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.vo.DdioPushMessageVo;
import com.ruoyi.system.service.ISyncDataMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.*;

/**
 * @description:
 * @author: zhanglj
 * @create: 2025-06-04 9:59
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SyncDataMessageImpl implements ISyncDataMessage {

    @Value("${notice}")
    private String notice;

    @Value("${ddioUrl}")
    private String ddioUrl;
    @Value("${ddioAccessType}")
    private String ddioAccessType;
    @Value("${ddioAppID}")
    private String ddioAppID;
    @Value("${ddioAppSecret}")
    private String ddioAppSecret;

    /**
     * 通知第三方部门信息有变化
     */
    @Override
    public void noticeOther() {
        Runnable runnable = () -> {
            HttpResponse response = HttpRequest.put(notice)
                .execute();
            String body = response.body();
            System.out.println("body = " + body);
        };
        Thread thread2 = new Thread(runnable);
        thread2.run();
    }


    public static void main(String[] args) {
        try {
            String ddioUrl = "https://172.16.7.12:10443/platform";
            String ddioAccessType = "CLIENT";
            String ddioAppID = "4611686027040362501";
            String ddioAppSecret = "bB6rUZTZUrl6HPcttaJ1EjmhfYGykvK1XUq-GILs2ZbCXKQ8TQgVLOKd58BC7FQ2i1mURFnyOqe8obPGtdGSIA==";

           // 构建查询字符串
            String queryString = "accessType=" + URLEncoder.encode(ddioAccessType, String.valueOf(StandardCharsets.UTF_8))
                + "&appID=" + URLEncoder.encode(ddioAppID, String.valueOf(StandardCharsets.UTF_8))
                + "&appSecret=" + URLEncoder.encode(ddioAppSecret, String.valueOf(StandardCharsets.UTF_8));

            String s = HttpRequest.get(ddioUrl + "/api2/token?" + queryString)
                .setSSLSocketFactory(createUnVerifySSLSocketFactory())
               // .setHostnameVerifier((hostname, session) -> true) // 添加主机名验证
                .execute()
                .body();
            System.out.println("s = " + s);
            JSONObject jsonObject = new JSONObject(s);
            if (ObjectUtil.isNull(jsonObject)) {
                return ;
            }
            Integer code = jsonObject.getInt("code");
            if (!ObjectUtil.equal(code, 0)) {
                return ;
            }
            JSONObject result = jsonObject.getJSONObject("result");
            String token = result.getStr("access_token");

            String param = "{\"changeVersion\":\"1749203589678\",\"userSyncList\":[{\"operateType\":2,\"operateID\":\"1846523586621227010\",\"userSync\":{\"enName\":\"测试用户\",\"status\":\"1\",\"bizStatus\":\"\",\"sex\":\"1\",\"accounts\":[],\"externalOrgs\":{\"externalOrg\":1845659568365727746},\"account\":{\"accountValue\":\"1846523586621227010\",\"type\":2}}}]}";
            String body = HttpRequest.post(ddioUrl + "/api2/toSync/orgAndUser")
                .header("access-token", token)
                .body(param)
                .setSSLSocketFactory(createUnVerifySSLSocketFactory()) // 跳过 SSL 证书验证
                .execute()
                .body();
            System.out.println("body = " + body);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    @Override
    public String platformDdioGetToken() {
        try {
            // 构建查询字符串
            String queryString = "accessType=" + URLEncoder.encode(ddioAccessType, String.valueOf(StandardCharsets.UTF_8))
                + "&appID=" + URLEncoder.encode(ddioAppID, String.valueOf(StandardCharsets.UTF_8))
                + "&appSecret=" + URLEncoder.encode(ddioAppSecret, String.valueOf(StandardCharsets.UTF_8));
            log.info("queryString = " + queryString);
            String s = HttpRequest.get(ddioUrl + "/api2/token?" + queryString)
                .setSSLSocketFactory(createUnVerifySSLSocketFactory())
                .setHostnameVerifier((hostname, session) -> true) // 添加主机名验证
                .execute()
                .body();
            log.info("s = " + s);
            JSONObject jsonObject = new JSONObject(s);

            if (ObjectUtil.isNull(jsonObject)) {
                return null;
            }
            Integer code = jsonObject.getInt("code");
            if (!ObjectUtil.equal(code, 0)) {
                return null;
            }
            JSONObject result = jsonObject.getJSONObject("result");
            if (ObjectUtil.isNotNull(result)) {
                return result.getStr("access_token");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    @Override
    public void platformDdioPushMessage(String param) {
        String token = platformDdioGetToken();
            if (StringUtils.isEmpty(token)) {
            throw new RuntimeException("获取token失败");
        }
        System.out.println("token = " + token);
        System.out.println("param = " + param);
        try {
            String body = HttpRequest.post(ddioUrl + "/api2/toSync/orgAndUser")
                .header("access-token", token)
                .body(param)
                .setSSLSocketFactory(createUnVerifySSLSocketFactory()) // 跳过 SSL 证书验证
                .execute()
                .body();
            System.out.println("body = " + body);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public void getSysDeptPullMessage(SysDept dept, Integer type) {
        {
            DdioPushMessageVo ddioPushMessageVo = new DdioPushMessageVo();
            ddioPushMessageVo.setChangeVersion(new Date().getTime()+"");

            List<DdioPushMessageVo.Org> orgSyncList = new ArrayList<>();
            DdioPushMessageVo.Org org = new DdioPushMessageVo.Org();
            org.setOperateType(type);
            org.setOperateID(dept.getDeptId()+"");
            DdioPushMessageVo.Org.OrgSync orgSync = new DdioPushMessageVo.Org.OrgSync();
            orgSync.setExternalOrg(dept.getDeptId()+"");
            orgSync.setOrgName(dept.getDeptName());
            orgSync.setParentExtOrg(dept.getParentId()+"");
            orgSync.setOrderNum(dept.getOrderNum()+"");

            Map<String, Object> extend = new HashMap<>();
            extend.put("id", dept.getDeptId());
            orgSync.setExtend(extend);
            org.setOrgSync(orgSync);
            orgSyncList.add(org);
            ddioPushMessageVo.setOrgSyncList(orgSyncList);

            String paramStr = JSONUtil.toJsonStr(ddioPushMessageVo);
            platformDdioPushMessage(paramStr);
        }
    }

    @Override
    public void getSysUserPullMessage(SysUser sysUser, Integer type) {
        DdioPushMessageVo ddioPushMessageVo = new DdioPushMessageVo();
        ddioPushMessageVo.setChangeVersion(new Date().getTime()+"");

        List<DdioPushMessageVo.User> userSyncList = new ArrayList<>();
        DdioPushMessageVo.User user = new DdioPushMessageVo.User();
        user.setOperateType(type);
        user.setOperateID(sysUser.getUserId()+"");

        DdioPushMessageVo.User.UserSync userSync = new DdioPushMessageVo.User.UserSync();
        userSync.setEnName(sysUser.getNickName());
        String status = sysUser.getStatus();
        status="0".equals(status)?"1":"6";
        userSync.setStatus(status);
        userSync.setBizStatus(0);
        String sex = sysUser.getSex();
        sex="0".equals(sex)?"1":"2";
        userSync.setSex(sex);
        userSync.setBirthday(sysUser.getBirthDate());



        //修改删除用它
        DdioPushMessageVo.User.UserSync.Account account = new DdioPushMessageVo.User.UserSync.Account();
        account.setAccountValue(sysUser.getUserName());
        account.setType(7);
        if (type==2|| type==3){
            userSync.setAccount(account);
        }

        //新增用它
        ArrayList<DdioPushMessageVo.User.UserSync.Account> accounts = new ArrayList<>();
        accounts.add(account);

        if (type==1){
            userSync.setAccounts(accounts);
        }



        List<Map<String, Object>> externalOrgs = new ArrayList<>();
        Map<String, Object> externalOrgMap = new HashMap<>();
        externalOrgMap.put("externalOrg", sysUser.getDeptId());
        externalOrgMap.put("orderNum", "1");
        externalOrgs.add(externalOrgMap);
        userSync.setExternalOrgs(externalOrgs);

        user.setUserSync(userSync);

        userSyncList.add(user);
        ddioPushMessageVo.setUserSyncList(userSyncList);

        String paramStr = JSONUtil.toJsonStr(ddioPushMessageVo);
        platformDdioPushMessage(paramStr);
    }


    public static SSLSocketFactory createUnVerifySSLSocketFactory() {
        try {
            // 创建一个不验证证书链的信任管理器
            X509TrustManager x509TrustManager = new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                    // 跳过客户端证书验证
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                    // 跳过服务器证书验证
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            };

            // 使用 TLS 1.2 协议初始化 SSLContext
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{x509TrustManager}, null);

            return sslContext.getSocketFactory();
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException("Failed to create unverified SSL socket factory", e);
        }
    }
}
