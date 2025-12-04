package com.work.collect.server.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("work_info")
public class WorkInfo {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String info;

    private String hash;

    @TableField("chat_id")
    private Long chatId;

    @TableField("from_user_id")
    private Long fromUserId;

    @TableField("update_time")
    private Long updateTime;

}
