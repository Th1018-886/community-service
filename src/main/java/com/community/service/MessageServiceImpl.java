package com.community.service;

import com.community.entity.Message;
import com.community.mapper.MessageMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void notify(Integer receiveUserId, String content) {
        if (receiveUserId == null) {
            return;
        }
        Message message = new Message();
        message.setReceiveUserId(receiveUserId);
        message.setContent(content);
        message.setCreateTime(LocalDateTime.now().format(TIME_FORMATTER));
        save(message);
    }

    @Override
    public List<Message> listByReceiver(Integer receiveUserId) {
        return lambdaQuery()
                .eq(Message::getReceiveUserId, receiveUserId)
                .orderByDesc(Message::getId)
                .list();
    }
}
