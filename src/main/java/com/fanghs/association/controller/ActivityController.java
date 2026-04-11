package com.fanghs.association.controller;

import com.fanghs.association.bean.*;
import com.fanghs.association.service.ActivityService;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.MessageService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/activity")
public class ActivityController extends BaseController {

    private String PREFIX = "/system/activity/";

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @Autowired
    private AssociationService associationService;

    @Autowired
    private MessageService messageService;

    /**
     * 跳转到所有社团活动首页
     */
    @RequestMapping("")
    public String index() {
        return PREFIX + "activity";
    }

    /**
     * 获取活动列表
     * @param condition
     * @param activity_category
     * @param beginTime
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public Object list(@RequestParam(required = false) String condition,
                       @RequestParam(required = false) String activity_category,
                       @RequestParam(required = false) String beginTime,
                       HttpSession session) {
        User user = (User)session.getAttribute("user");
        if ("1".equals(activity_category)){
            List<Map<String, Object>> user_activity_list = this.activityService.getUserActivity(user.getId(),condition,beginTime);
            return super.warpObject(new DeptWarpper(user_activity_list));
        }else {
            List<Map<String, Object>> activity_list = this.activityService.activity_association(-1,condition,beginTime);
            return super.warpObject(new DeptWarpper(activity_list));
        }
    }

    /**
     * 报名社团活动
     */
    @RequestMapping(value = "/join")
    @ResponseBody
    public Object join(@RequestParam int activityId, HttpSession session) {
        JoinActivity join = new JoinActivity();
        User user = (User) session.getAttribute("user");
        join.setActivityId(activityId);
        join.setUserId(user.getId());
        join.setApplyTime(new Date());
        join.setState(1);
        int i = this.userService.insert(join);
        if (i==-1){
            throw new ServiceException(402,"请勿重复申请！！！");
        }
        return SUCCESS_TIP;
    }

    /**
     * 跳转到申请社团活动
     */
    @RequestMapping("/activity_apply")
    public String activityApply() {
        return PREFIX + "activity_add";
    }



    /**
     * 申请社团活动
     */
    @RequestMapping(value = "/add")
    @ResponseBody
    public Object add(HttpServletRequest request, HttpSession session) throws ParseException {
        Activity activity = new Activity();
        User user = (User)session.getAttribute("user");
        List<Map<String, Object>> list = this.associationService.userManagerActivity(user.getId());
        List associationList = new ArrayList();
            for (int i = 0; i < list.size(); i++){
                Map map = list.get(i);
                associationList.add(map.get("association_name"));
            }
            if (!associationList.contains(request.getParameter("activityCategory"))){
                System.out.println(associationList.contains(request.getParameter("activityCategory")));
                throw new ServiceException(402,"请输入你管理的社团名称！！！");
            }else {
                Association association = this.associationService.getAssociationIdByName(request.getParameter("activityCategory"));
                SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
                activity.setActivity_person_id(user.getId());
                activity.setActivity_start_time(sf.parse(request.getParameter("activityStartTime")));
                activity.setActivity_end_time(sf.parse(request.getParameter("activityEndTime")));
                activity.setActivity_place(request.getParameter("activityPlace"));
                activity.setActivity_name(request.getParameter("activityName"));
                activity.setAssociation_id(association.getId());
                activity.setActivity_state(2);
                this.activityService.insert(activity);
                Message message = new Message();
                message.setTitle("审核社团活动申请");
                message.setContent(user.getUsername()+"为"+association.getAssociation_name()+"申请举办"+activity.getActivity_name()+"活动,请及时处理。");
                message.setSendUser(user.getId());
                message.setReceiveUser(6);//id=6;为超级管理员，当前系统只有应该超级管理员
                message.setCreatetime(new Date());
                this.messageService.insert(message);
                return SUCCESS_TIP;
            }
        }

    /**
     * 跳转到审核活动页面
     * @return
     */
    @RequestMapping("/toExamineActivity")
    public String toExamineActivity() {
        return PREFIX + "activity_apply";
    }


    /**
     * 获取申请列表
     * @param condition
     * @return
     */
    @RequestMapping("/apply")
    @ResponseBody
    public Object ActivityList(@RequestParam(required = false) String condition){
        List<Map<String, Object>> applyList = this.activityService.getApplyList(condition);
        return super.warpObject(new DeptWarpper(applyList));
    }


    /**
     * 审批社团活动(通过)
     */
    @RequestMapping(value = "/apply_agree")
    @ResponseBody
    public Object apply_agree(int activityId, HttpSession session){
        //判断是否为超级管理员
        User user = (User)session.getAttribute("user");
        List<Role>  roleLists = this.userService.queryUserRoleList(user.getId());
        List roleId = new ArrayList();
        for (Role role : roleLists){
            roleId.add(role.getId());
        }
        if (roleId.contains(1)){
            int activityState = 3;
            //通过活动id修改活动状态
            this.activityService.updateActivityStateById(activityId,activityState);
            //获取活动
            Activity activity = this.activityService.selectById(activityId);
            JoinActivity joinActivity = new JoinActivity();
            joinActivity.setApplyTime(new Date());
            joinActivity.setActivityId(activity.getId());
            joinActivity.setUserId(activity.getActivity_person_id());
            joinActivity.setState(1);
            //活动负责人加入活动
            this.userService.insert(joinActivity);
            return SUCCESS_TIP;
        }else {
            throw new ServiceException(402,"权限不足");
        }
    }

    /**
     * 审批社团活动(拒绝)
     */
    @RequestMapping(value = "/apply_refuse")
    @ResponseBody
    public Object apply_activity(int activityId){
            int activityState = -1;
            //通过活动id修改活动状态 -1:拒绝发起
            this.activityService.updateActivityStateById(activityId,activityState);
            return SUCCESS_TIP;
        }

}
