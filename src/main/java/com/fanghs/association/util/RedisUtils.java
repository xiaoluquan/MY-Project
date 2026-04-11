package com.fanghs.association.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {

    @Autowired
    private RedisTemplate<String,Object> template;

    public Boolean expire(String key,long time){
        try {
            if (time>0){
                template.expire(key,time, TimeUnit.SECONDS);
            }
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    /*
    *获取过期时间
    * @param key
    * @return
     */
    public long getException(String key){
        return template.getExpire(key);
    }

    /*
    *判断key是否存在
     */
    public boolean hasKey(String key){
        try {
            return template.hasKey(key);
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    /*
    *删除缓存
     */
    public void del(String... key){
        if (key!=null && key.length==1){
            template.delete(key[0]);
        }else {
            template.delete((Collection<String>) CollectionUtils.arrayToList(key));
        }
    }

    /*
    *获取key的值
     */
    public Object get(String key){
        return key==null?null:template.opsForValue().get(key);
    }

    /*
    *设置key的值
     */
    public boolean set(String key,Object value){
        try{
            template.opsForValue().set(key,value);
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    /*
    *设置键并设置有效时间
     */
    public boolean set(String key,Object value,long time){
        try {
            if (time>0){
                template.opsForValue().set(key, value, time, TimeUnit.SECONDS);
                return true;
            }else {
                template.opsForValue().set(key, value);
                return true;
            }
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }


}
