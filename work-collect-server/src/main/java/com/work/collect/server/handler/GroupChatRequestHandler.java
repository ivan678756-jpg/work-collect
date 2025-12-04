package com.work.collect.server.handler;

import com.work.base.bot.BotClient;
import com.work.collect.server.bot.BotSender;
import org.springframework.stereotype.Component;

@Component
public class GroupChatRequestHandler {

    public void sendChatId(BotClient client, Long chatId) {
        BotSender.sendText(client, chatId,"chat_id:" + chatId);
    }
}
