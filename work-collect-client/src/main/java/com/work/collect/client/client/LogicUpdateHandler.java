package com.work.collect.client.client;

import cn.hutool.core.date.DateUtil;
import com.work.collect.common.constants.ContentType;
import com.work.collect.common.constants.TextEntityType;
import com.work.collect.common.model.*;
import com.work.collect.common.service.ChatService;
import com.work.collect.client.core.TGClient;
import com.work.collect.client.core.TGUpdateHandler;
import com.work.collect.client.http.CollectServerClient;
import com.work.collect.client.utils.MessageMatcher;
import lombok.extern.slf4j.Slf4j;
import org.drinkless.tdlib.TdApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@Component
@Slf4j
public class LogicUpdateHandler implements TGUpdateHandler {
    @Autowired
    private MessageMatcher messageMatcher;

    @Value("${file_path}")
    private String filePath;

    @Autowired
    private CollectServerClient serverClient;

    @Autowired
    private ChatService chatService;

    @Override
    public void updateNewMessage(TGClient client, TdApi.UpdateNewMessage updateNewMessage) {
        TdApi.Message message = updateNewMessage.message;

        if (chatService.isForwardChatId(message.chatId)) {
            return;
        }

        MessageModel messageModel = new MessageModel();
        messageModel.setId(message.id);
        messageModel.setChatId(message.chatId);
        messageModel.setDate(message.date);

        TdApi.MessageSender senderId = message.senderId;
        if (senderId.getConstructor() == TdApi.MessageSenderUser.CONSTRUCTOR) {
            messageModel.setSenderUserId(((TdApi.MessageSenderUser) senderId).userId);
        }

        TdApi.MessageContent content = message.content;
        MessageContentModel contentModel = parseMessageContent(client, content);
        if (contentModel == null) {
            return;
        }

        String text = contentModel.toText();
        boolean isWork = messageMatcher.isWork(text);
        if (!isWork) {
            return;
        }
        log.info("receive message {}:{}:\n{}", message.chatId, message.id, text);
        messageModel.setContent(contentModel);

        serverClient.upload(messageModel);
    }

    private MessageContentModel parseMessageContent(TGClient client, TdApi.MessageContent content) {
        switch (content.getConstructor()) {
            case TdApi.MessageText.CONSTRUCTOR -> {
                return parseMessageText((TdApi.MessageText) content);
            }
            case TdApi.MessagePhoto.CONSTRUCTOR -> {
                return parseMessagePhoto(client, (TdApi.MessagePhoto) content);
            }
        }
        return null;
    }

    private MessageContentModel parseMessageText(TdApi.MessageText messageText) {
        MessageContentModel contentModel = new MessageContentModel();
        contentModel.setContentType(ContentType.Text);

        TdApi.FormattedText formattedText = messageText.text;
        FormattedTextModel textModel = parseFormattedText(formattedText);
        contentModel.setText(textModel);
        return contentModel;
    }

    private FormattedTextModel parseFormattedText(TdApi.FormattedText formattedText) {
        FormattedTextModel textModel = new FormattedTextModel();
        textModel.setText(formattedText.text);

        List<TextEntityModel> entityModelList = new ArrayList<>();
        for (TdApi.TextEntity entity : formattedText.entities) {
            TextEntityModel entityModel = new TextEntityModel();
            entityModel.setLength(entity.length);
            entityModel.setOffset(entity.offset);

            switch (entity.type.getConstructor()) {
                case TdApi.TextEntityTypeBlockQuote.CONSTRUCTOR -> entityModel.setType(TextEntityType.blockquote);
                case TdApi.TextEntityTypeBold.CONSTRUCTOR -> entityModel.setType(TextEntityType.bold);
                case TdApi.TextEntityTypeBotCommand.CONSTRUCTOR -> entityModel.setType(TextEntityType.bot_command);
                case TdApi.TextEntityTypeCashtag.CONSTRUCTOR -> entityModel.setType(TextEntityType.cashtag);
                case TdApi.TextEntityTypeCode.CONSTRUCTOR -> entityModel.setType(TextEntityType.code);
                case TdApi.TextEntityTypeCustomEmoji.CONSTRUCTOR -> {
                    entityModel.setType(TextEntityType.custom_emoji);
                    entityModel.setCustomEmojiId(String.valueOf(((TdApi.TextEntityTypeCustomEmoji) entity.type).customEmojiId));
                }
                case TdApi.TextEntityTypeEmailAddress.CONSTRUCTOR -> entityModel.setType(TextEntityType.email);
                case TdApi.TextEntityTypeExpandableBlockQuote.CONSTRUCTOR ->
                        entityModel.setType(TextEntityType.expandable_blockquote);
                case TdApi.TextEntityTypeHashtag.CONSTRUCTOR -> entityModel.setType(TextEntityType.hashtag);
                case TdApi.TextEntityTypeItalic.CONSTRUCTOR -> entityModel.setType(TextEntityType.italic);
                case TdApi.TextEntityTypeMention.CONSTRUCTOR -> entityModel.setType(TextEntityType.mention);
                case TdApi.TextEntityTypeMentionName.CONSTRUCTOR -> {
                    entityModel.setType(TextEntityType.text_mention);
                    entityModel.setUserId(((TdApi.TextEntityTypeMentionName) entity.type).userId);
                }
                case TdApi.TextEntityTypePhoneNumber.CONSTRUCTOR -> entityModel.setType(TextEntityType.phone_number);
                case TdApi.TextEntityTypePre.CONSTRUCTOR -> entityModel.setType(TextEntityType.pre);
                case TdApi.TextEntityTypePreCode.CONSTRUCTOR -> {
                    entityModel.setType(TextEntityType.pre);
                    entityModel.setLanguage(((TdApi.TextEntityTypePreCode) entity.type).language);
                }
                case TdApi.TextEntityTypeSpoiler.CONSTRUCTOR -> entityModel.setType(TextEntityType.spoiler);
                case TdApi.TextEntityTypeStrikethrough.CONSTRUCTOR -> entityModel.setType(TextEntityType.strikethrough);
                case TdApi.TextEntityTypeTextUrl.CONSTRUCTOR -> entityModel.setType(TextEntityType.text_link);
                case TdApi.TextEntityTypeUnderline.CONSTRUCTOR -> entityModel.setType(TextEntityType.underline);
                case TdApi.TextEntityTypeUrl.CONSTRUCTOR -> entityModel.setType(TextEntityType.url);
            }

            if (entityModel.getType() != null) {
                entityModelList.add(entityModel);
            }
        }
        textModel.setEntities(entityModelList);
        return textModel;
    }

    private MessageContentModel parseMessagePhoto(TGClient client, TdApi.MessagePhoto messagePhoto) {
        MessageContentModel contentModel = new MessageContentModel();
        contentModel.setContentType(ContentType.Photo);

        TdApi.Photo photo = messagePhoto.photo;
        TdApi.PhotoSize maxPhoto = photo.sizes[photo.sizes.length - 1];
        PhotoModel photoModel = new PhotoModel();
        photoModel.setHeight(maxPhoto.height);
        photoModel.setWidth(maxPhoto.width);

        CountDownLatch cdl = new CountDownLatch(1);
        client.send(new TdApi.DownloadFile(maxPhoto.photo.id, 1, 0, 0, true), result -> {
            if (result instanceof TdApi.File file) {
                String path = file.local.path;
                try {
                    String date = DateUtil.format(new Date(), "yyyyMMdd");
                    if (!Files.exists(Paths.get(filePath))) {
                        Files.createDirectory(Paths.get(filePath));
                    }
                    String saveFileName = path.substring(path.lastIndexOf("/") + 1);

                    String dirPath = filePath + "/" + date;
                    if (!Files.exists(Paths.get(dirPath))) {
                        Files.createDirectory(Paths.get(dirPath));
                    }

                    String fullFilePath = dirPath + "/" + saveFileName;

                    if (!Files.exists(Paths.get(fullFilePath))) {
                        Files.copy(Paths.get(path), Paths.get(fullFilePath));
                    }

                    String saveFilePath = date + "/" + saveFileName;
                    photoModel.setPath(saveFilePath);
                } catch (IOException e) {
                    log.error("下载文件失败", e);
                }
            }
            cdl.countDown();
        }, error -> {
            log.error("下载文件失败...", error);
            cdl.countDown();
        });

        try {
            cdl.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        if (photoModel.getPath() != null) {
            contentModel.setPhoto(photoModel);
        } else {
            return null;
        }


        TdApi.FormattedText formattedText = messagePhoto.caption;
        if (formattedText != null) {
            FormattedTextModel captionModel = parseFormattedText(formattedText);
            contentModel.setCaption(captionModel);
        }
        return contentModel;
    }
}
