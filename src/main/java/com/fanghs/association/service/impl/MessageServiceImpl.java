package com.fanghs.association.service.impl;

import com.fanghs.association.bean.Message;
import com.fanghs.association.mapper.MessageMapper;
import com.fanghs.association.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public int insert(Message message) {
        return this.messageMapper.insert(message);
    }

    @Override
    public List<Map<String, Object>> userMessage(String condition, int id) {
        return this.messageMapper.userMessage(condition, id);
    }
}
