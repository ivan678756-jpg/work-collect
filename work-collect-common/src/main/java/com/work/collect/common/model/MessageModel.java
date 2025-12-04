package com.work.collect.common.model;

import lombok.Data;

@Data
public class MessageModel {
    private long id;
    private Long senderUserId;
    private long chatId;
    private int date;
    private MessageContentModel content;
}
