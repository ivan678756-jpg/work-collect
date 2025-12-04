package com.work.collect.client.http;

import com.work.base.utils.HttpClient;
import com.work.base.utils.HttpClientFactory;
import com.work.collect.common.model.MessageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
public class CollectServerClient {

    @Value("${collect_server_url}")
    private String collectServerUrl;
    private ScheduledExecutorService delaySchedule = Executors.newScheduledThreadPool(1);

    private HttpClient httpClient = HttpClientFactory.create();

    public void upload(MessageModel messageModel) {
        try {
            String path = collectServerUrl + "/collect/upload";
            httpClient.postJson(path, messageModel);
        } catch (Exception e) {
            log.info("upload失败，稍后重试");
            delaySchedule.schedule(() -> upload(messageModel), 30, TimeUnit.SECONDS);
        }
    }
}
