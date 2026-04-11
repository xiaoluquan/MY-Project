package com.fanghs.association.controller;

import com.fanghs.association.bean.JoinAssociation;
import com.fanghs.association.bean.Message;
import com.fanghs.association.bean.User;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.JoinAssociationService;
import com.fanghs.association.service.MessageService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ResponseData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/apply")
public class ApplyController extends BaseController {

    @Autowired
    private JoinAssociationService joinAssociationService;

    @Autowired
    private UserService userService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private AssociationService associationService;

    @GetMapping("/club_apply")
    public ResponseData club_apply(HttpSession session, @RequestParam(required = false) String condition) {
        User user = (User) session.getAttribute("user");
        List<Map<String, Object>> list = this.joinAssociationService.listByUserId(user.getId(), condition);
        return ResponseData.success(new DeptWarpper(list).wrap());
    }

    /**
     * 同意加入社团申请
     * @param applyId 申请ID
     * @param session 用户会话
     */
    @PutMapping("/agree")
    public ResponseData agree(@RequestParam int applyId, HttpSession session) {
        JoinAssociation joinAssociation = this.joinAssociationService.getJoinAssociationById(applyId);
        User user = this.userService.getUserById(joinAssociation.getUserId());
        int associationId = joinAssociation.getAssociationId();
        int roleId = 3;
        this.joinAssociationService.insertJoinAssociation(user.getId(), associationId, roleId);
        joinAssociation.setState(1);
        this.joinAssociationService.updateById(joinAssociation);

        User loginUser = (User) session.getAttribute("user");
        String associationName = this.associationService.getAssociationIdById(joinAssociation.getAssociationId()).getAssociation_name();
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setContent("你申请加入" + associationName + "经社团管理员同意,欢迎加入。");
        message.setCreatetime(new Date());
        message.setSendUser(loginUser.getId());
        message.setReceiveUser(joinAssociation.getUserId());
        this.messageService.insert(message);
        return SUCCESS_TIP;
    }

    /**
     * 批量同意加入社团申请
     * @param session 用户会话
     * @param condition 搜索条件
     */
    @PutMapping("/agree_all")
    public ResponseData agree_all(HttpSession session, @RequestParam(required = false) String condition) {
        User user = (User) session.getAttribute("user");
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setCreatetime(new Date());
        message.setSendUser(user.getId());
        List<Map<String, Object>> list = this.joinAssociationService.listByUserId(user.getId(), condition);
        for (Map<String, Object> map : list) {
            int userId = (int) map.get("user_id");
            int associationId = (int) map.get("association_id");
            int roleId = 3;
            this.joinAssociationService.insertJoinAssociation(userId, associationId, roleId);
            JoinAssociation joinAssociation = new JoinAssociation();
            joinAssociation.setState(1);
            joinAssociation.setId((Integer) map.get("id"));
            joinAssociationService.updateById(joinAssociation);
            String associationName = this.associationService.getAssociationIdById(associationId).getAssociation_name();
            message.setContent("你申请加入" + associationName + "经社团管理员同意,欢迎加入。");
            message.setReceiveUser(userId);
            this.messageService.insert(message);
        }
        return SUCCESS_TIP;
    }

    /**
     * 拒绝加入社团申请
     * @param applyId 申请ID
     * @param session 用户会话
     */
    @PutMapping("/disagree")
    public ResponseData disagree(@RequestParam int applyId, HttpSession session) {
        JoinAssociation joinAssociation = this.joinAssociationService.getJoinAssociationById(applyId);
        joinAssociation.setState(2);
        this.joinAssociationService.updateById(joinAssociation);

        User user = (User) session.getAttribute("user");
        String associationName = this.associationService.getAssociationIdById(joinAssociation.getAssociationId()).getAssociation_name();
        Message message = new Message();
        message.setTitle("加入社团通知");
        message.setContent("你申请加入" + associationName + "被拒绝，如有需要，可重新申请加入");
        message.setCreatetime(new Date());
        message.setSendUser(user.getId());
        message.setReceiveUser(joinAssociation.getUserId());
        this.messageService.insert(message);
        return SUCCESS_TIP;
    }
}