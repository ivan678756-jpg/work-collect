package com.work.collect.client.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class MessageMatcher implements InitializingBean {

    private List<String> keys;
    private static final ScheduledExecutorService scheduled = Executors.newScheduledThreadPool(1);

    private void loadKeys() {
        File file = new File("config/match_key.txt");
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            List<String> newKeys = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                newKeys.add(line);
            }
            keys = newKeys;
        } catch (IOException e) {
            log.error("load keys error.", e);
        }
    }

    public boolean isWork(String text) {
        if(text.length() < 20){
            return false;
        }

        for (String key : keys) {
            if (text.contains(key)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        loadKeys();
        scheduled.scheduleWithFixedDelay(this::loadKeys, 30, 30, TimeUnit.SECONDS);
    }
}
