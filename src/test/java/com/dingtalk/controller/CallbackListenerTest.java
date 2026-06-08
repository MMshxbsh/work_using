package com.dingtalk.controller;

import com.alibaba.fastjson2.JSONObject;
import com.dingtalk.service.ReceiveGroupMessagesService;
import com.dingtalk.service.SendGroupMessagesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CallbackListener 单元测试
 * 
 * 测试范围：
 * 1. extractMessageData 方法的消息解析逻辑
 * 2. validateMessage 方法的消息校验逻辑
 * 3. execute 方法的完整流程
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("钉钉回调监听器测试")
class CallbackListenerTest {

    private CallbackListener callbackListener;

    @Mock
    private ReceiveGroupMessagesService receiveGroupMessagesService;

    @Mock
    private SendGroupMessagesService sendGroupMessagesService;

    @BeforeEach
    void setUp() {
        callbackListener = new CallbackListener(receiveGroupMessagesService, sendGroupMessagesService);
    }

    /**
     * 测试：正常解析群聊文本消息
     */
    @Test
    @DisplayName("成功解析群聊文本消息")
    void testExtractMessageData_ValidGroupTextMessage() throws Exception {
        // Given: 构造合法的钉钉回调请求JSON
        JSONObject request = buildValidRequest();

        // When: 通过反射调用私有方法 extractMessageData
        var result = invokeExtractMessageData(request);

        // Then: 验证解析结果
        assertNotNull(result, "解析结果不应为null");
        
        // 使用反射访问 record 的字段
        assertEquals("test_webhook_url", getFieldValue(result, "sessionWebHook"));
        assertEquals("2", getFieldValue(result, "conversationType"), "会话类型应为2（群聊）");
        assertEquals("text", getFieldValue(result, "msgtype"), "消息类型应为text");
        assertEquals("测试群组", getFieldValue(result, "conversationTitle"));
        assertEquals("张三", getFieldValue(result, "senderNick"));
        assertEquals("E123456", getFieldValue(result, "senderStaffId"));
        assertEquals("今天还款100元", getFieldValue(result, "content"));
        
        // 验证时间格式是否正确转换
        String createTime = (String) getFieldValue(result, "createTime");
        assertNotNull(createTime);
        assertTrue(createTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}"),
                "时间格式应为 yyyy-MM-dd HH:mm:ss.SSS");
    }

    /**
     * 测试：解析缺少必填字段的消息
     */
    @Test
    @DisplayName("解析缺少sessionWebhook的消息应返回null")
    void testExtractMessageData_MissingSessionWebhook() throws Exception {
        // Given: 缺少 sessionWebhook 字段
        JSONObject request = new JSONObject();
        request.put("conversationType", "2");
        request.put("msgtype", "text");
        request.put("conversationTitle", "测试群组");
        request.put("createAt", String.valueOf(System.currentTimeMillis()));
        request.put("senderStaffId", "E123456");
        request.put("senderNick", "张三");
        
        JSONObject text = new JSONObject();
        text.put("content", "测试内容");
        request.put("text", text);

        // When
        var result = invokeExtractMessageData(request);

        // Then: 由于缺少必填字段，可能返回null或抛出异常被捕获
        assertNull(result, "缺少必填字段时应返回null");
    }

    /**
     * 测试：解析缺少text对象的消息
     */
    @Test
    @DisplayName("解析缺少text对象的消息应返回null")
    void testExtractMessageData_MissingTextObject() throws Exception {
        // Given: 缺少 text 对象
        JSONObject request = new JSONObject();
        request.put("sessionWebhook", "test_webhook_url");
        request.put("conversationType", "2");
        request.put("msgtype", "text");
        request.put("conversationTitle", "测试群组");
        request.put("createAt", String.valueOf(System.currentTimeMillis()));
        request.put("senderStaffId", "E123456");
        request.put("senderNick", "张三");
        // 故意不添加 text 字段

        // When
        var result = invokeExtractMessageData(request);

        // Then
        assertNull(result, "缺少text对象时应返回null");
    }

    /**
     * 测试：解析空content的消息
     */
    @Test
    @DisplayName("解析content为空字符串的消息")
    void testExtractMessageData_EmptyContent() throws Exception {
        // Given: content 为空字符串
        JSONObject request = buildValidRequest();
        JSONObject text = new JSONObject();
        text.put("content", "   ");  // 只有空格
        request.put("text", text);

        // When
        var result = invokeExtractMessageData(request);

        // Then: trim后应该还是空字符串
        assertNotNull(result);
        assertEquals("", getFieldValue(result, "content"), "空内容trim后应为空字符串");
    }

    /**
     * 测试：解析非法时间戳
     */
    @Test
    @DisplayName("解析非法时间戳应返回null")
    void testExtractMessageData_InvalidTimestamp() throws Exception {
        // Given: createAt 不是合法的时间戳
        JSONObject request = buildValidRequest();
        request.put("createAt", "invalid_timestamp");

        // When
        var result = invokeExtractMessageData(request);

        // Then
        assertNull(result, "非法时间戳应导致解析失败并返回null");
    }

    /**
     * 测试：validateMessage 验证群聊文本消息
     */
    @Test
    @DisplayName("验证群聊文本消息应返回true")
    void testValidateMessage_ValidGroupTextMessage() throws Exception {
        // Given: 构造合法的 MessageData
        var messageData = createMessageData("2", "text");

        // When
        boolean result = invokeValidateMessage(messageData);

        // Then
        assertTrue(result, "群聊文本消息应通过验证");
    }

    /**
     * 测试：validateMessage 拒绝私聊消息
     */
    @Test
    @DisplayName("验证私聊消息应返回false")
    void testValidateMessage_RejectPrivateMessage() throws Exception {
        // Given: conversationType = "1" 表示私聊
        var messageData = createMessageData("1", "text");

        // When
        boolean result = invokeValidateMessage(messageData);

        // Then
        assertFalse(result, "私聊消息应被拒绝");
    }

    /**
     * 测试：validateMessage 拒绝非文本消息
     */
    @Test
    @DisplayName("验证非文本消息应返回false")
    void testValidateMessage_RejectNonTextMessage() throws Exception {
        // Given: msgtype = "image" 表示图片消息
        var messageData = createMessageData("2", "image");

        // When
        boolean result = invokeValidateMessage(messageData);

        // Then
        assertFalse(result, "非文本消息应被拒绝");
    }

    /**
     * 测试：execute 方法处理完整流程
     */
    @Test
    @DisplayName("execute方法应返回空JSONObject")
    void testExecute_ReturnsEmptyJSONObject() {
        // Given
        JSONObject request = buildValidRequest();

        // When
        JSONObject result = callbackListener.execute(request);

        // Then
        assertNotNull(result, "返回值不应为null");
        assertTrue(result.isEmpty(), "当前实现应返回空JSONObject");
    }

    /**
     * 测试：时间戳转换的正确性
     */
    @Test
    @DisplayName("时间戳应正确转换为北京时间")
    void testTimestampConversion_ToShanghaiTime() {
        // Given: 固定时间戳（2024-01-01 12:00:00 UTC）
        long timestamp = 1704067200000L;  // 2024-01-01 12:00:00 UTC
        
        // When: 转换为上海时间
        String createTime = LocalDateTime
                .ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.of("Asia/Shanghai"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));

        // Then: 上海时间应该是 2024-01-01 20:00:00.000 (UTC+8)
        assertEquals("2024-01-01 20:00:00.000", createTime,
                "时间戳应正确转换为上海时间（UTC+8）");
    }

    // ==================== 辅助方法 ====================

    /**
     * 通过反射获取字段值
     */
    private Object getFieldValue(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    /**
     * 构造合法的钉钉回调请求JSON
     */
    private JSONObject buildValidRequest() {
        JSONObject request = new JSONObject();
        request.put("sessionWebhook", "test_webhook_url");
        request.put("conversationType", "2");
        request.put("msgtype", "text");
        request.put("conversationTitle", "测试群组");
        request.put("createAt", String.valueOf(System.currentTimeMillis()));
        request.put("senderStaffId", "E123456");
        request.put("senderNick", "张三");
        
        JSONObject text = new JSONObject();
        text.put("content", "今天还款100元");
        request.put("text", text);
        
        return request;
    }

    /**
     * 创建 MessageData 对象（通过反射）
     */
    private Object createMessageData(String conversationType, String msgtype) throws Exception {
        // 获取私有内部类 MessageData
        Class<?> messageDataClass = Class.forName("com.dingtalk.controller.CallbackListener$MessageData");
        
        // 获取构造器并创建实例
        var constructor = messageDataClass.getDeclaredConstructor(
                String.class, String.class, String.class, String.class,
                String.class, String.class, String.class, String.class
        );
        constructor.setAccessible(true);
        
        return constructor.newInstance(
                "test_webhook_url",
                conversationType,
                msgtype,
                "测试群组",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")),
                "E123456",
                "张三",
                "今天还款100元"
        );
    }

    /**
     * 通过反射调用私有方法 extractMessageData
     */
    private Object invokeExtractMessageData(JSONObject request) throws Exception {
        Method method = CallbackListener.class.getDeclaredMethod("extractMessageData", JSONObject.class);
        method.setAccessible(true);
        return method.invoke(callbackListener, request);
    }

    /**
     * 通过反射调用私有方法 validateMessage
     */
    private boolean invokeValidateMessage(Object messageData) throws Exception {
        Class<?> messageDataClass = Class.forName("com.dingtalk.controller.CallbackListener$MessageData");
        Method method = CallbackListener.class.getDeclaredMethod("validateMessage", messageDataClass);
        method.setAccessible(true);
        return (boolean) method.invoke(callbackListener, messageData);
    }
}
