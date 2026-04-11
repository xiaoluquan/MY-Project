package com.fanghs.association.controller;

import com.fanghs.association.bean.*;
import com.fanghs.association.service.ActivityService;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.MessageService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ResponseData;
import com.fanghs.association.util.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/activity")
public class ActivityController extends BaseController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @Autowired
    private AssociationService associationService;

    @Autowired
    private MessageService messageService;

    @GetMapping("/list")
    public ResponseData list(@RequestParam(required = false) String condition,
                             @RequestParam(required = false) String activity_category,
                             @RequestParam(required = false) String beginTime,
                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        if ("1".equals(activity_category)) {
            List<Map<String, Object>> user_activity_list = this.activityService.getUserActivity(user.getId(), condition, beginTime);
            return ResponseData.success(new DeptWarpper(user_activity_list).wrap());
        } else {
            List<Map<String, Object>> activity_list = this.activityService.activity_association(-1, condition, beginTime);
            return ResponseData.success(new DeptWarpper(activity_list).wrap());
        }
    }

    /**
     * 用户申请参加活动
     * @param activityId 活动ID
     * @param session 用户会话
     */
    @PostMapping("/join")
    public ResponseData join(@RequestParam int activityId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        JoinActivity join = new JoinActivity();
        join.setActivityId(activityId);
        join.setUserId(user.getId());
        join.setApplyTime(new Date());
        join.setState(1);
        int i = this.userService.insert(join);
        if (i == -1) {
            return ResponseData.error(402, "请勿重复申请");
        }
        return SUCCESS_TIP;
    }

    /**
     * 社团管理员创建活动
     * @param request 请求参数
     * @param session 用户会话
     */
    @PostMapping("/add")
    public ResponseData add(HttpServletRequest request, HttpSession session) throws ParseException {
        User user = (User) session.getAttribute("user");
        List<Map<String, Object>> list = this.associationService.userManagerActivity(user.getId());
        List<String> associationList = new ArrayList<>();
        for (Map<String, Object> map : list) {
            associationList.add((String) map.get("association_name"));
        }
        if (!associationList.contains(request.getParameter("activityCategory"))) {
            return ResponseData.error(402, "请输入你管理的社团名称");
        }

        Activity activity = new Activity();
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
        message.setContent(user.getUsername() + "为" + association.getAssociation_name() + "申请举办" + activity.getActivity_name() + "活动,请及时处理。");
        message.setSendUser(user.getId());
        message.setReceiveUser(6);
        message.setCreatetime(new Date());
        this.messageService.insert(message);
        return SUCCESS_TIP;
    }

    /**
     * 获取活动申请列表
     * @param condition 搜索条件
     */
    @GetMapping("/apply")
    public ResponseData ActivityList(@RequestParam(required = false) String condition) {
        List<Map<String, Object>> applyList = this.activityService.getApplyList(condition);
        return ResponseData.success(new DeptWarpper(applyList).wrap());
    }

    /**
     * 同意活动申请
     * @param activityId 活动ID
     * @param session 用户会话
     */
    @PutMapping("/apply_agree")
    public ResponseData apply_agree(@RequestParam int activityId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Role> roleLists = this.userService.queryUserRoleList(user.getId());
        List<Integer> roleId = new ArrayList<>();
        for (Role role : roleLists) {
            roleId.add(role.getId());
        }
        if (!roleId.contains(1)) {
            return ResponseData.error(402, "权限不足");
        }
        int activityState = 3;
        this.activityService.updateActivityStateById(activityId, activityState);
        Activity activity = this.activityService.selectById(activityId);
        JoinActivity joinActivity = new JoinActivity();
        joinActivity.setApplyTime(new Date());
        joinActivity.setActivityId(activity.getId());
        joinActivity.setUserId(activity.getActivity_person_id());
        joinActivity.setState(1);
        this.userService.insert(joinActivity);
        return SUCCESS_TIP;
    }

    /**
     * 拒绝活动申请
     * @param activityId 活动ID
     */
    @PutMapping("/apply_refuse")
    public ResponseData apply_refuse(@RequestParam int activityId) {
        int activityState = -1;
        this.activityService.updateActivityStateById(activityId, activityState);
        return SUCCESS_TIP;
    }
}