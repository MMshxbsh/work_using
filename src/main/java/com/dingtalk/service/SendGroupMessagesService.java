package com.dingtalk.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class SendGroupMessagesService {

    public void send(String sessionHook, String senderStaffId, String content) {
        JSONObject body = new JSONObject();
        body.put("msgtype", "text");
        
        JSONObject text = new JSONObject();
        text.put("content", content);
        body.put("text", text);

        JSONObject at = new JSONObject();
        JSONArray atUserIds = new JSONArray();
        atUserIds.add(senderStaffId);
        at.put("atUserIds", atUserIds);
        at.put("isAtAll", false);
        body.put("at", at);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(sessionHook);
            httpPost.setHeader("Content-Type", "application/json; charset=utf-8");
            
            StringEntity entity = new StringEntity(body.toJSONString(), StandardCharsets.UTF_8);
            httpPost.setEntity(entity);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode == 200) {
                    HttpEntity responseEntity = response.getEntity();
                    if (responseEntity != null) {
                        String responseBody = EntityUtils.toString(responseEntity, StandardCharsets.UTF_8);
                        log.info("消息发送成功: {}", responseBody);
                    }
                } else {
                    log.error("消息发送失败，HTTP状态码: {}", statusCode);
                }
            }
        } catch (Exception e) {
            log.error("发送消息时发生异常", e);
            throw new RuntimeException(e);
        }
    }
}