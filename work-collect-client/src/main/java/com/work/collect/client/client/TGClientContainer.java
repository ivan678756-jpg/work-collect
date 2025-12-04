package com.work.collect.client.client;

import com.work.collect.client.core.LogMessageHandler;
import com.work.collect.client.core.TGClient;
import com.work.collect.client.core.TGUpdateHandler;
import lombok.extern.slf4j.Slf4j;
import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOError;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class TGClientContainer implements InitializingBean {
    @Value("${api_id}")
    private Integer apiId;

    @Value("${api_hash}")
    private String apiHash;

    @Autowired
    private TGUpdateHandler handler;

    private Map<String, TGClient> clients = Collections.emptyMap();

    public TGClient getClient(String key) {
        return clients.remove(key);
    }

    private void start() {
        // set log message handler to handle only fatal errors (0) and plain log messages (-1)
        Client.setLogMessageHandler(0, new LogMessageHandler());

        // disable TDLib log and redirect fatal errors and plain log messages to a file
        try {
            Client.execute(new TdApi.SetLogVerbosityLevel(0));
            Client.execute(new TdApi.SetLogStream(new TdApi.LogStreamFile("log/tdlib.log", 1 << 27, false)));
        } catch (Client.ExecutionException error) {
            throw new IOError(new IOException("Write access to the current directory is required"));
        }

        File tglibDir = new File("tdlib");
        if (!tglibDir.exists() || !tglibDir.isDirectory()) {
            throw new RuntimeException("tdlib dir not found!");
        }

        Map<String, TGClient> newClients = new HashMap<>();
        for (File userDir : Objects.requireNonNull(tglibDir.listFiles())) {
            String name = userDir.getName();
            TGClient client = new TGClient(apiId, apiHash);
            client.start(name, handler);
            newClients.put(name, client);
        }
        this.clients = newClients;

        log.info("tg client container start success!!");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        start();
    }
}
