package com.work.collect.server.http.controller;

import com.work.collect.common.model.MessageModel;
import com.work.collect.server.http.resp.BaseResponse;
import com.work.collect.common.service.ChatService;
import com.work.collect.server.service.CollectService;
import com.work.collect.server.service.ForwardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("collect")
public class CollectController {

    @Autowired
    private CollectService collectService;

    @Autowired
    private ForwardService forwardService;

    @Autowired
    private ChatService chatService;

    @RequestMapping("upload")
    public BaseResponse<?> upload(@RequestBody MessageModel messageModel) {
        if (chatService.isForwardChatId(messageModel.getChatId())) {
            log.error("忽略来源于转发群的消息");
            return BaseResponse.ok();
        }

        try {
            collectService.saveWorkInfo(messageModel);
        } catch (Exception e) {
            log.error("存储消息失败", e);
            return BaseResponse.failed();
        }

        return BaseResponse.ok();
    }
}
