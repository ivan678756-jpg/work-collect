package com.work.collect.common.model;

import com.work.collect.common.constants.TextEntityType;
import lombok.Data;

@Data
public class TextEntityModel {
    private int offset;
    private int length;
    private TextEntityType type;
    //text_link
    private String url;
    //pre
    private String language;
    //text_mention
    private Long userId;
    //custom_emoji
    private String customEmojiId;
}
