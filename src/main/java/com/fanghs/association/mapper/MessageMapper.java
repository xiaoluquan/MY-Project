package com.fanghs.association.mapper;

import com.fanghs.association.bean.Message;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface MessageMapper {

    /**
     * 添加消息
     * @param message
     * @return
     */
    int insert(Message message);

    /**
     * 获取我接收的信息列表
     * @param condition
     * @return
     */
    List<Map<String, Object>> userMessage(@Param("condition") String condition,int id);
}
