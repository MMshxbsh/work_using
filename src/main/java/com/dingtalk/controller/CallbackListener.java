package com.dingtalk.controller;

import com.dingtalk.open.app.api.callback.OpenDingTalkCallbackListener;
import com.dingtalk.service.ReceiveGroupMessagesService;
import com.dingtalk.service.SendGroupMessagesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSONObject;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class CallbackListener implements OpenDingTalkCallbackListener<JSONObject, JSONObject> {

    private static final Logger log = LoggerFactory.getLogger(CallbackListener.class);

    private final ReceiveGroupMessagesService receiveGroupMessagesService;
    private final SendGroupMessagesService sendGroupMessagesService;

    public CallbackListener(ReceiveGroupMessagesService receiveGroupMessagesService, SendGroupMessagesService sendGroupMessagesService) {
        this.receiveGroupMessagesService = receiveGroupMessagesService;
        this.sendGroupMessagesService = sendGroupMessagesService;
    }

    @Override
    public JSONObject execute(JSONObject request) {
        MessageData data = extractMessageData(request);
//        if (data != null && validateMessage(data)) {
//            String process_result = receiveGroupMessagesService.process_message(data.conversationTitle, data.senderNick, data.createTime, data.content);
//            sendGroupMessagesService.send(data.sessionWebHook, data.senderStaffId, process_result);
//        }
        return new JSONObject();
    }

    private MessageData extractMessageData(JSONObject request) {
        try {
            String sessionHook = request.getString("sessionWebhook");
            String conversationType = request.getString("conversationType");
            String msgtype = request.getString("msgtype");
            String conversationTitle = request.getString("conversationTitle");

            String createAt = request.getString("createAt");
            String createTime = LocalDateTime
                    .ofInstant(Instant.ofEpochMilli(Long.parseLong(createAt)), ZoneId.of("Asia/Shanghai"))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

            String senderStaffId = request.getString("senderStaffId");
            String senderNick = request.getString("senderNick");

            JSONObject text = request.getJSONObject("text");
            String content = text.getString("content").trim();

            log.info(content);
            return new MessageData(sessionHook, conversationType, msgtype, conversationTitle, createTime, senderStaffId, senderNick, content);
        } catch (Exception e) {
            log.error("从request中解析数据时发生错误，错误原因为：", e);
            return null;
        }
    }

    private boolean validateMessage(MessageData data) {
        try {
            if (!data.conversationType.equals("2")) {
                String msg = "⚠" + data.senderNick + "在" + data.createTime + "时间误向机器人私聊发送消息，消息无效！";
                log.error(msg);
                return false;
            }

            if (!data.msgtype.equals("text")) {
                String msg = "⚠" + data.conversationTitle + "成员" + data.senderNick + "在" + data.createTime + "时间所发送的消息类型不是text！";
                log.error(msg);
                return false;
            }
            String msg = "✔" + data.conversationTitle + "成员" + data.senderNick + "在" + data.createTime + "时间报送的数据：\n" + data.content +
                    "\n已成功接收，准备校验";
            log.info(msg);
            return true;

        } catch (Exception e) {
            log.error("⚠" + data.conversationTitle + "成员" + data.senderNick + "在" + data.createTime + "时间报送的数据：\n" + data.content +
                    "\n在validateMessage发生未知错误：\n", e);
            return false;
        }
    }

    private record MessageData(
            String sessionWebHook,
            String conversationType,
            String msgtype,
            String conversationTitle,
            String createTime,
            String senderStaffId,
            String senderNick,
            String content
    ) {}
}