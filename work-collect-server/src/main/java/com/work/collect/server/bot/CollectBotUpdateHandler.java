package com.work.collect.server.bot;

import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.work.base.bot.BotClient;
import com.work.base.bot.BotUpdateHandler;
import com.work.collect.server.handler.GroupChatRequestHandler;
import com.work.collect.server.handler.PrivateChatRequestHandler;
import com.work.collect.server.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

@Component
public class CollectBotUpdateHandler implements BotUpdateHandler {

    @Autowired
    private PrivateChatRequestHandler privateHandler;

    @Autowired
    private GroupChatRequestHandler groupChatRequestHandler;

    @Autowired
    private AuthService authService;

    @Value("${admin.security}")
    private String adminSecurity;

    @Override
    public void handler(BotClient botClient, List<Update> updates) {
        for (Update update : updates) {
            Message message = update.message();
            if (message != null) {
                if ((message.chat().type().equals(Chat.Type.group) || message.chat().type().equals(Chat.Type.supergroup))) {
                    handleGroupMessage(botClient, message);
                } else if (message.chat().type().equals(Chat.Type.Private)) {
                    handlePrivateMessage(botClient, message);
                }
            }
        }
    }

    private void handleGroupMessage(BotClient botClient, Message message) {
        User user = message.from();
        if (user == null || user.isBot()) {
            return;
        }

        String text = message.text();
        if (!StringUtils.hasLength(text)) {
            return;
        }
        if ("/chat_id".equals(text)) {
            groupChatRequestHandler.sendChatId(botClient, message.chat().id());
        }
    }

    private void handlePrivateMessage(BotClient botClient, Message message) {
        User user = message.from();
        if (user == null || user.isBot()) {
            return;
        }

        String text = message.text();
        if (!StringUtils.hasLength(text)) {
            return;
        }

        Chat chat = message.chat();
        if (adminSecurity.equals(text)) {
            privateHandler.authAdmin(botClient, user.id(), chat.id());
        } else {
            if (authService.isAdmin(user.id())) {
                if ("/list_fchat".equals(text)) {
                    privateHandler.listForwardChat(botClient, chat.id());
                } else if (text.startsWith("/add_fchat")) {
                    text = text.substring("/add_fchat ".length());
                    privateHandler.addForwardChat(botClient, chat.id(), text);
                } else if (text.startsWith("/delete_fchat ")) {
                    text = text.substring("/add_fchat ".length());
                    privateHandler.deleteForwardChat(botClient, chat.id(), text);
                }
            }
        }

    }
}
