package com.fanghs.association.controller;

import com.fanghs.association.bean.Association;
import com.fanghs.association.service.ActivityService;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.RedisUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/welcome")
public class WelcomeController extends BaseController {

    @Autowired
    private AssociationService associationService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private RedisUtils redisUtils;

    private static final ObjectMapper MAPPER = new ObjectMapper();


    /**
     * 获取所有的社团信息
     * @param condition
     * @return
     */
    @RequestMapping(value = "/clublist")
    @ResponseBody
    public Object clublist(@Param("condition") String condition) {
        List<Map<String, Object>> list = this.associationService.associationList(condition);
        return super.warpObject(new DeptWarpper(list));
    }

    /**
     * 跳转社团详情页
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/clubdetil/{id}")
    public Object clubDetil(@PathVariable("id") int id, Model model) {
        if (id <=0 || "".equals(id)){
            return "/404";
        }
        model.addAttribute("item", id);
        return "/clubdetail";
    }

    /**
     * 社团详细信息
     * @param id
     * @param model
     * @return
     */
    @RequestMapping(value = "/club/{id}")
    @ResponseBody
    public Object club(@PathVariable("id") int id, Model model) {
        List<Map<String, Object>> list = this.associationService.queryAssociationInfo(id);
        model.addAttribute("item", id);
        return super.warpObject(new DeptWarpper(this.associationService.queryAssociationInfo(id)));
    }

    /**
     * 社团活动列表
     * @param id
     * @param condition
     * @return
     */
    @RequestMapping(value = "/clubactivity/{id}")
    @ResponseBody
    public Object clublist(@PathVariable int id, String condition) {
        List<Map<String, Object>> activity_list = this.activityService.activity_association(id, condition,null);
        return super.warpObject(new DeptWarpper(activity_list));
    }

    /**
     * 按分类查看社团
     * @param categoryId
     * @param condition
     * @return
     */
    @RequestMapping(value = "/clublist/category/{categoryId}")
    @ResponseBody
    public Object associationListWithTypeId(@Param("categoryId") int categoryId, String condition) {
        List<Map<String, Object>> list = this.associationService.associationListWithTypeId(categoryId, condition);
        return super.warpObject(new DeptWarpper(list));
    }

}
