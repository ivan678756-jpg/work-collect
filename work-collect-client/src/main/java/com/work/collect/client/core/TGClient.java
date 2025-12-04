package com.work.collect.client.core;

import lombok.Getter;
import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;

public class TGClient {
    @Getter
    private Client client;
    @Getter
    private String key;
    @Getter
    private Integer apiId;
    @Getter
    private String apiHash;

    public TGClient(Integer apiId, String apiHash) {
        this.apiId = apiId;
        this.apiHash = apiHash;
    }

    public void start(String key, TGUpdateHandler handler) {
        this.key = key;
        this.client = Client.create(new UpdateHandler(this, handler)
                , null, null);
    }

    public void send(TdApi.Function query, Client.ResultHandler resultHandler) {
        client.send(query, resultHandler);
    }

    public void send(TdApi.Function query, Client.ResultHandler resultHandler, Client.ExceptionHandler exceptionHandler) {
        client.send(query, resultHandler, exceptionHandler);
    }


}
