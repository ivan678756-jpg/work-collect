package com.work.collect.client.core;

import lombok.extern.slf4j.Slf4j;
import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class UpdateHandler implements Client.ResultHandler {

    private static final ExecutorService executors = Executors.newFixedThreadPool(8);

    private TGClient tgClient;
    private TGUpdateHandler handler;

    public UpdateHandler(TGClient tgClient, TGUpdateHandler handler) {
        this.tgClient = tgClient;
        this.handler = handler;
    }

    @Override
    public void onResult(TdApi.Object object) {
        executors.submit(() -> {
            try {
                handleResult(object);
            } catch (Exception e) {
                log.error("处理结果失败", e);
            }
        });
    }

    private void handleResult(TdApi.Object object) {
        switch (object.getConstructor()) {
            case TdApi.UpdateAuthorizationState.CONSTRUCTOR:
                onAuthorizationStateUpdated(((TdApi.UpdateAuthorizationState) object).authorizationState);
                break;
            case TdApi.UpdateNewMessage.CONSTRUCTOR: {
                TdApi.UpdateNewMessage updateNewMessage = (TdApi.UpdateNewMessage) object;
                handler.updateNewMessage(tgClient, updateNewMessage);
                break;
            }
            default:
                // print("Unsupported update:" + newLine + object);
        }
    }

    private void onAuthorizationStateUpdated(TdApi.AuthorizationState authorizationState) {
        if (authorizationState.getConstructor() == TdApi.AuthorizationStateWaitTdlibParameters.CONSTRUCTOR) {
            TdApi.SetTdlibParameters request = new TdApi.SetTdlibParameters();
            String key = tgClient.getKey();
            request.databaseDirectory = "tdlib/" + key;
            request.useMessageDatabase = true;
            request.useSecretChats = true;
            request.apiId = tgClient.getApiId();
            request.apiHash = tgClient.getApiHash();
            request.systemLanguageCode = "en";
            request.deviceModel = "Desktop";
            request.applicationVersion = "1.0";

            tgClient.getClient().send(request, new AuthorizationRequestHandler(key));
        }
    }

    private static class AuthorizationRequestHandler implements Client.ResultHandler {
        private String key;

        public AuthorizationRequestHandler(String key) {
            this.key = key;
        }

        @Override
        public void onResult(TdApi.Object object) {
            switch (object.getConstructor()) {
                case TdApi.Error.CONSTRUCTOR:
                    log.info("Receive an error:{}", object);
                    break;
                case TdApi.Ok.CONSTRUCTOR:
                    log.info("Client auth success:{}", key);
                    // result is already received through UpdateAuthorizationState, nothing to do
                    break;
                default:
                    log.info("Receive wrong response from TDLib:{}", object);
            }
        }
    }
}
