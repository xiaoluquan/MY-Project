package com.fanghs.association.controller;

import com.fanghs.association.bean.JoinAssociation;
import com.fanghs.association.bean.Message;
import com.fanghs.association.bean.User;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.JoinAssociationService;
import com.fanghs.association.service.MessageService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/apply")
public class ApplyController extends BaseController{

    private String PREFIX = "/system/apply/";

    @Autowired
    private JoinAssociationService joinAssociationService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AssociationService associationService;


    /**
     * 跳转到申请加入社团首页
     */
    @RequestMapping("")
    public String index() {
        return PREFIX + "apply";
    }

    /**
     * 获取我管理的社团的申请列表
     */
    @RequestMapping(value = "/club_apply")
    @ResponseBody
    public Object club_apply(HttpSession session,String condition) {
        User user = (User) session.getAttribute("user");
        List<Map<String, Object>> list = this.joinAssociationService.listByUserId(user.getId(),condition);
        return super.warpObject(new DeptWarpper(list));
    }

    /**
     * 通过加入社团申请
     * @param applyId
     * @return
     */
    @RequestMapping(value = "/agree")
    @ResponseBody
    public Object agree(@RequestParam int applyId,HttpSession session) {
        JoinAssociation joinAssociation = this.joinAssociationService.getJoinAssociationById(applyId);
        User user = this.userService.getUserById(joinAssociation.getUserId());
        int associationId = joinAssociation.getAssociationId();
        int roleId = 3;   //3：社团会员
        this.joinAssociationService.insertJoinAssociation(user.getId(),associationId,roleId);
        joinAssociation.setState(1);
        this.joinAssociationService.updateById(joinAssociation);
        User loginUser = (User)session.getAttribute("user");
        String associationName = this.associationService.getAssociationIdById(joinAssociation.getAssociationId()).getAssociation_name();
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setContent("你申请加入"+associationName+"经社团管理员同意,欢迎加入。");
        message.setCreatetime(new Date());
        message.setSendUser(loginUser.getId());
        message.setReceiveUser(joinAssociation.getUserId());
        this.messageService.insert(message);
        return SUCCESS_TIP;
    }

    /**
     * 一键通过加入社团申请
     * @return
     */
    @RequestMapping(value = "/agree_all")
    @ResponseBody
    public Object agree_all(HttpSession session,String condition) {
        User user = (User) session.getAttribute("user");
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setCreatetime(new Date());
        message.setSendUser(user.getId());
        List<Map<String, Object>> list = this.joinAssociationService.listByUserId(user.getId(),condition);
        try {
            for (int i = 0; i < list.size(); i++){
                Map map = list.get(i);
                int userId = (int) map.get("user_id");
                int associationId = (int) map.get("association_id");
                int roleId = 3;
                this.joinAssociationService.insertJoinAssociation(userId,associationId,roleId);
                JoinAssociation joinAssociation = new JoinAssociation();
                joinAssociation.setState(1);
                joinAssociation.setId((Integer) map.get("id"));
                joinAssociationService.updateById(joinAssociation);
                String associationName = this.associationService.getAssociationIdById(associationId).getAssociation_name();
                message.setContent("你申请加入"+associationName+"经社团管理员同意,欢迎加入。");
                message.setReceiveUser(userId);
                this.messageService.insert(message);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return SUCCESS_TIP;
    }


    /**
     * 拒绝加入社团申请
     * @param applyId
     * @return
     */
    @RequestMapping(value = "/disagree")
    @ResponseBody
    public Object disagree(@RequestParam int applyId,HttpSession session) {
        JoinAssociation joinAssociation = this.joinAssociationService.getJoinAssociationById(applyId);
        joinAssociation.setState(2); //申请状态：0：待处理；1：同意；2：不同意。
        this.joinAssociationService.updateById(joinAssociation);
        User user = (User)session.getAttribute("user");
        String associationName = this.associationService.getAssociationIdById(joinAssociation.getAssociationId()).getAssociation_name();
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setContent("你申请加入"+associationName+"被拒绝，如有需要，可重新申请加入！！！");
        message.setCreatetime(new Date());
        message.setSendUser(user.getId());
        message.setReceiveUser(joinAssociation.getUserId());
        this.messageService.insert(message);
        return SUCCESS_TIP;
    }



}
