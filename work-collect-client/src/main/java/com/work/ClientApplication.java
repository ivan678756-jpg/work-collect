package com.work;

import com.work.collect.client.client.TGClientContainer;
import com.work.collect.client.core.TGClient;
import org.drinkless.tdlib.TdApi;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import java.util.concurrent.CountDownLatch;

@SpringBootApplication
public class ClientApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(ClientApplication.class);
        TGClientContainer container = context.getBean(TGClientContainer.class);

        TGClient client = container.getClient("855312291186");

        TdApi.InputMessagePhoto content = new TdApi.InputMessagePhoto();
        TdApi.SendMessage message = new TdApi.SendMessage(0
                ,null,null,null,null,content);

//        client.send(message,null);
        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
