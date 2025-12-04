package com.work.collect.server.bot;

import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.work.base.bot.BotClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BotSender {
    private static ExecutorService executor = Executors.newFixedThreadPool(8);

    public static void sendText(BotClient client, Long chatId, String text) {
        SendMessage sendMessage = new SendMessage(chatId, text);
        execute(client, sendMessage);
    }

    public static void execute(BotClient client, BaseRequest<?, ?> request) {
        executor.submit(() -> client.execute(request));
    }

    public static void execute(BotClient client, BaseRequest request, Callback callback) {
        executor.submit(() -> client.execute(request, callback));
    }
}
