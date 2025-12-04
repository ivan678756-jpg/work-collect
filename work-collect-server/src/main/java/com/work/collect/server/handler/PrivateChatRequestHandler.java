package com.work.collect.server.handler;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.work.base.bot.BotClient;
import com.work.collect.server.bot.BotSender;
import com.work.collect.server.service.AuthService;
import com.work.collect.common.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class PrivateChatRequestHandler {

    @Autowired
    private AuthService authService;

    @Autowired
    private ChatService chatService;

    public void authAdmin(BotClient botClient, Long userId, Long chatId) {
        authService.setAdmin(userId);
        BotSender.sendText(botClient, chatId, "admin auth success!");
    }

    public void listForwardChat(BotClient botClient, Long chatId) {
        Set<Long> chatIds = chatService.listForwardChatIds(botClient.getBotId());
        if(chatIds.isEmpty()){
            return;
        }
        String text = StrUtil.join("\n", chatIds);
        BotSender.sendText(botClient, chatId, text);
    }

    public void addForwardChat(BotClient botClient, Long chatId, String text) {
        if (!NumberUtil.isNumber(text)) {
            return;
        }
        chatService.addForwardChatId(botClient.getBotId(), Long.parseLong(text));
        BotSender.sendText(botClient, chatId, "add forward chat success!");
    }

    public void deleteForwardChat(BotClient botClient, Long chatId, String text) {
        if (!NumberUtil.isNumber(text)) {
            return;
        }
        chatService.removeForwardChatId(botClient.getBotId(), Long.parseLong(text));
        BotSender.sendText(botClient, chatId, "delete forward chat success!");
    }
}
