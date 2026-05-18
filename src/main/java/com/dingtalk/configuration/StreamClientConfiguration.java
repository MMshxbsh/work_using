package com.dingtalk.configuration;

import com.dingtalk.controller.CallbackListener;
import com.dingtalk.open.app.api.OpenDingTalkClient;
import com.dingtalk.open.app.api.OpenDingTalkStreamClientBuilder;
import com.dingtalk.open.app.api.security.AuthClientCredential;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StreamClientConfiguration {

    private static final Logger log = LoggerFactory.getLogger(StreamClientConfiguration.class);

    @Value("${app.appKey}")
    private String clientId;

    @Value("${app.appSecret}")
    private String clientSecret;

    @Value("${app.streamTopic}")
    private String streamTopic;

    @Bean(initMethod = "start")
    public OpenDingTalkClient configureStreamClient(@Autowired CallbackListener callbackListener) {
        log.info("正在启动钉钉 Stream 客户端，topic={}", streamTopic);
        return OpenDingTalkStreamClientBuilder.custom()
                .credential(new AuthClientCredential(clientId, clientSecret))
                .registerCallbackListener(streamTopic, callbackListener)
                .build();
    }
}
