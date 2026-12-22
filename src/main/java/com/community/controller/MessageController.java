package com.community.controller;

import com.community.entity.Message;
import com.community.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 消息通知接口。
 * receiveUserId 用于区分消息接收人：管理员收到新申请通知，居民收到状态变化通知。
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/list")
    public List<Message> list(@RequestParam(required = false) Integer receiveUserId) {
        if (receiveUserId != null) {
            return messageService.listByReceiver(receiveUserId);
        }
        return messageService.lambdaQuery().orderByDesc(Message::getId).list();
    }
}
