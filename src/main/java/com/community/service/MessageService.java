package com.community.service;

import com.community.entity.Message;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MessageService extends IService<Message> {

    /**
     * 给指定用户写入一条消息通知。
     */
    void notify(Integer receiveUserId, String content);

    /**
     * 查询某个用户收到的消息，按时间倒序。
     */
    List<Message> listByReceiver(Integer receiveUserId);
}
