package com.work.collect.client.core;

import org.drinkless.tdlib.TdApi;

public interface TGUpdateHandler {

    default void updateNewMessage(TGClient client, TdApi.UpdateNewMessage updateNewMessage) {
    }

    ;
}
