package com.work.collect.server.service;

import com.work.base.utils.JsonUtil;
import com.work.collect.common.model.MessageModel;
import com.work.collect.server.db.entity.WorkInfo;
import com.work.collect.server.db.mapper.WorkInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@Service
public class CollectService {

    @Autowired
    private WorkInfoMapper workInfoMapper;

    @Autowired
    private ForwardService forwardService;


    public void saveWorkInfo(MessageModel messageModel) {
        String info = JsonUtil.writeValueAsString(messageModel.getContent().toText());
        String hash = sha256(info);
        //加锁避免同一个数据被并发插入多次
        synchronized (hash.intern()) {
            WorkInfo workInfo = workInfoMapper.findByHash(hash);
            long now = System.currentTimeMillis();
            if (workInfo != null) {
                long duration = now - workInfo.getUpdateTime();
                workInfoMapper.updateUpdateTime(workInfo.getId(), now);

                if (duration > 1000L * 60 * 60 * 24) {
                    //如果消息已经超过一天，然后进行了重发，那么认为它是一条新消息
                    forwardService.forward(messageModel);
                }
            } else {
                workInfo = new WorkInfo();
                workInfo.setChatId(messageModel.getChatId());
                workInfo.setFromUserId(messageModel.getSenderUserId());
                workInfo.setUpdateTime(now);
                workInfo.setInfo(info);
                workInfo.setHash(hash);
                workInfoMapper.insert(workInfo);

                log.info("save work info success:\n {}", messageModel.getContent().toText());

                forwardService.forward(messageModel);
            }
        }
    }

    private String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuffer sb = new StringBuffer();
            for (Byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
