package com.fanghs.association.service;

import com.fanghs.association.bean.Message;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface MessageService {

    int insert(Message message);

    List<Map<String, Object>> userMessage(@Param("condition") String condition, int id);
}
