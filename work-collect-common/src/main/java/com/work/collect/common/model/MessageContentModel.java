package com.work.collect.common.model;

import com.work.collect.common.constants.ContentType;
import lombok.Data;

@Data
public class MessageContentModel {
    private ContentType contentType;

    private FormattedTextModel text;

    private PhotoModel photo;
    private FormattedTextModel caption;

    public String toText() {
        if (contentType == ContentType.Text) {
            return text.getText();
        } else {
            return caption.getText();
        }
    }
}
