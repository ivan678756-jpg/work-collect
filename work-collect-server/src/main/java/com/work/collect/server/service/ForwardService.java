package com.work.collect.server.service;

import cn.hutool.core.collection.CollectionUtil;
import com.pengrad.telegrambot.model.MessageEntity;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SendPhoto;
import com.work.base.bot.BotClient;
import com.work.base.bot.BotClientContainer;
import com.work.collect.server.bot.BotSender;
import com.work.collect.common.model.*;
import com.work.collect.common.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class ForwardService {

    @Autowired
    private ChatService chatService;

    /**
     * 消息转发
     */
    public void forward(MessageModel messageModel) {
        List<BotClient> clients = BotClientContainer.allClients();
        for (BotClient client : clients) {
            Set<Long> chatIds = chatService.listForwardChatIds(client.getBotId());
            for (Long chatId : chatIds) {
                BaseRequest<?, ?> request = createRequest(messageModel.getContent(), chatId);
                BotSender.execute(client, request);
            }
        }
    }

    private BaseRequest<?, ?> createRequest(MessageContentModel contentModel, Long chatId) {
        switch (contentModel.getContentType()) {
            case Text -> {
                return createSendTextRequest(contentModel, chatId);
            }
            case Photo -> {
                return createSendPhotoRequest(contentModel, chatId);
            }
            default -> {
                return null;
            }
        }
    }

    private SendMessage createSendTextRequest(MessageContentModel content, Long chatId) {
        FormattedTextModel textModel = content.getText();
        SendMessage sendMessage = new SendMessage(chatId, textModel.getText());

        List<TextEntityModel> entities = textModel.getEntities();
        if (CollectionUtil.isNotEmpty(entities)) {
            List<MessageEntity> messageEntityList = new ArrayList<>();
            for (TextEntityModel entityModel : entities) {
                MessageEntity.Type type = MessageEntity.Type.valueOf(entityModel.getType().name());
                MessageEntity entity = new MessageEntity(type, entityModel.getOffset(), entityModel.getLength());
                entity.customEmojiId(entityModel.getCustomEmojiId());
                entity.url(entityModel.getUrl());
                entity.language(entityModel.getLanguage());
                if (entityModel.getUserId() != null) {
                    User user = new User(entityModel.getUserId());
                    entity.user(user);
                }
                messageEntityList.add(entity);
            }
            sendMessage.entities(messageEntityList);
        }
        return sendMessage;
    }

    private SendPhoto createSendPhotoRequest(MessageContentModel content, Long chatId) {
        FormattedTextModel captionModel = content.getCaption();
        PhotoModel photoModel = content.getPhoto();

        String path = photoModel.getPath();

        SendPhoto sendPhoto = new SendPhoto(chatId, new File(path));

        if (captionModel != null) {
            sendPhoto.caption(captionModel.getText());
        }

        List<MessageEntity> messageEntityList = new ArrayList<>();
        List<TextEntityModel> entities = captionModel.getEntities();
        for (TextEntityModel entityModel : entities) {
            MessageEntity.Type type = MessageEntity.Type.valueOf(entityModel.getType().name());
            MessageEntity entity = new MessageEntity(type, entityModel.getOffset(), entityModel.getLength());
            entity.customEmojiId(entityModel.getCustomEmojiId());
            entity.url(entityModel.getUrl());
            entity.language(entityModel.getLanguage());
            if (entityModel.getUserId() != null) {
                User user = new User(entityModel.getUserId());
                entity.user(user);
            }
            messageEntityList.add(entity);
        }
        sendPhoto.captionEntities(messageEntityList);
        return sendPhoto;
    }
}
