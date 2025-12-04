package com.work.collect.common.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ChatService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private String ALL_FORWARD_CHAT_KEY = "all_forward_chat";

    public void addForwardChatId(Long botId, Long chatId) {
        String key = createForwardChatIdKey(botId);
        redisTemplate.opsForSet().add(key, String.valueOf(chatId));
        redisTemplate.opsForSet().add(ALL_FORWARD_CHAT_KEY, String.valueOf(chatId));
    }

    public boolean isForwardChatId(Long chatId) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(ALL_FORWARD_CHAT_KEY, String.valueOf(chatId)));
    }


    public void removeForwardChatId(Long botId, Long chatId) {
        String key = createForwardChatIdKey(botId);
        redisTemplate.opsForSet().remove(key, String.valueOf(chatId));
        redisTemplate.opsForSet().remove(ALL_FORWARD_CHAT_KEY, String.valueOf(chatId));
    }

    private String createForwardChatIdKey(Long botId) {
        return "bot:forward_chat_id:" + botId;
    }

    public Set<Long> listForwardChatIds(Long botId) {
        String key = createForwardChatIdKey(botId);
        Set<String> chatIds = redisTemplate.opsForSet().members(key);
        if (chatIds == null) {
            return Collections.emptySet();
        }
        return chatIds.stream().map(Long::parseLong).collect(Collectors.toSet());
    }


}
