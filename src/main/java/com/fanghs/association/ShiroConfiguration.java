package com.fanghs.association;

import com.fanghs.association.realm.UserRealm;
import com.fanghs.association.shiro.ApiAuthcFilter;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;


@Configuration
public class ShiroConfiguration {

    //配置自定义realm
    @Bean
    public UserRealm getRealm(){
        return new UserRealm();
    }

    //配置安全管理器
    @Bean
    public SecurityManager securityManager(UserRealm realm){
        //使用默认的安全管理器
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager(realm);
        securityManager.setRealm(realm);
        return securityManager;
    }

    //Filter工厂，设置对应的过滤条件和跳转条件
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager){
        //1.创建shiro过滤器工厂
        
        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        //2.设备安全管理器
        shiroFilterFactoryBean.setSecurityManager(securityManager);
        //3.通用配置
        shiroFilterFactoryBean.setLoginUrl("/mgr/login");   //设置登录页面
        shiroFilterFactoryBean.setUnauthorizedUrl("/mgr/login");  //授权失败跳转页面

        // API 未登录时返回 401 JSON（而不是跳转页面）
        Map<String, Filter> filters = new HashMap<>();
        filters.put("apiAuthc", new ApiAuthcFilter());
        shiroFilterFactoryBean.setFilters(filters);
        //4.配置过滤器集合
        /*
        * key : 请求路径
        * value： 过滤器类型
         */
        Map<String,String> filterMap = new LinkedHashMap<>();
        filterMap.put("/css/**", "anon");
        filterMap.put("/img/**", "anon");
        filterMap.put("/js/**", "anon");
        filterMap.put("/fonts/**", "anon");
        filterMap.put("/modular/**", "anon");
        filterMap.put("/assets/**", "anon");  // Vue 构建产物
        filterMap.put("/favicon.ico", "anon");

        // API：AI 问答在未登录时也要可用；必须写在 /api/** 之前
        filterMap.put("/api/ai/**", "anon");
        filterMap.put("/api/auth/**", "anon");
        // 公开接口：登录注册、统计、社团列表、活动、我的社团等
        filterMap.put("/api/user/login", "anon");
        filterMap.put("/api/user/register", "anon");
        filterMap.put("/api/user/list", "anon");
        filterMap.put("/api/apply/**", "anon");
        filterMap.put("/api/dept/**", "anon");
        filterMap.put("/api/activity/**", "anon");
        filterMap.put("/api/health", "anon");
        filterMap.put("/api/welcome/**", "anon");
        filterMap.put("/api/**", "apiAuthc");

        filterMap.put("/mgr/login", "anon");
        filterMap.put("/mgr/loginIn", "anon");
        filterMap.put("/", "anon");
        filterMap.put("/index", "anon");
        filterMap.put("/mgr/register", "anon");
        filterMap.put("/welcome/**", "anon");
        filterMap.put("/ai-chat", "anon");
        filterMap.put("/**", "authc");
        //5.设置过滤器
        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterMap);
        return shiroFilterFactoryBean;
    }

    //开启shiro注解支持
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager){
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }
}
