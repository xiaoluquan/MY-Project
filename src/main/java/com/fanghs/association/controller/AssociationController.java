package com.fanghs.association.controller;

import com.fanghs.association.bean.*;
import com.fanghs.association.service.*;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ResponseData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;

@RestController
@RequestMapping("/api/dept")
public class AssociationController extends BaseController {

    @Autowired
    private AssociationService associationService;

    @Autowired
    private JoinAssociationService joinAssociationService;

    @Autowired
    private UserService userService;

    @Autowired
    private EstablishAssociationService establishAssociationService;

    @Autowired
    private MessageService messageService;

    @GetMapping("/tree")
    public ResponseData tree(HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Role> roleLists = this.userService.queryUserRoleList(user.getId());
        List<Integer> roleId = new ArrayList<>();
        for (Role role : roleLists) {
            roleId.add(role.getId());
        }
        if (roleId.contains(1)) {
            List associationTree = this.associationService.getAllAssociationNameWithId();
            return ResponseData.success(associationTree);
        } else {
            List userAssociationTree = this.associationService.getUserAssociation(user.getId(), null);
            return ResponseData.success(userAssociationTree);
        }
    }

    /**
     * 获取社团列表
     * @param condition 搜索条件
     * @param clubCategory 分类筛选（6表示我的社团）
     * @param session 用户会话
     */
    @GetMapping("/allclub")
    public ResponseData allClub(@RequestParam(required = false) String condition,
                                @RequestParam(required = false) String clubCategory,
                                HttpSession session) {
        if ("6".equals(clubCategory)) {
            User user = (User) session.getAttribute("user");
            List<Map<String, Object>> userList = this.associationService.getUserAssociation(user.getId(), condition);
            return ResponseData.success(new DeptWarpper(userList).wrap());
        } else {
            List<Map<String, Object>> list = this.associationService.allAssociation(condition, clubCategory);
            return ResponseData.success(new DeptWarpper(list).wrap());
        }
    }

    /**
     * 用户申请加入社团
     * @param deptId 社团ID
     * @param session 用户会话
     */
    @PostMapping("/apply")
    public ResponseData join(@RequestParam int deptId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        JoinAssociation join = new JoinAssociation();
        join.setAssociationId(deptId);
        join.setUserId(user.getId());
        join.setApplyTime(new Date());
        join.setState(0);
        JoinAssociation joinAssociation1 = this.joinAssociationService.checkJoin(join);
        if (joinAssociation1 != null) {
            return ResponseData.error(402, "你已经提交申请，请等待管理员审核");
        }
        int i = this.userService.insert(join);
        if (i == -1) {
            return ResponseData.error(402, "你已是该社团会员");
        }
        Message message = new Message();
        message.setTitle("审核成员加入社团");
        String associationName = this.associationService.getAssociationIdById(deptId).getAssociation_name();
        message.setContent(user.getUsername() + "申请加入" + associationName + ",请及时处理。");
        message.setSendUser(6);
        message.setCreatetime(new Date());
        List<Integer> adminIds = this.associationService.getAssociationAdministratorId(deptId);
        for (int j = 0; j < adminIds.size(); j++) {
            message.setReceiveUser(adminIds.get(j));
            this.messageService.insert(message);
        }
        return SUCCESS_TIP;
    }

    /**
     * 申请创建社团
     * @param request 请求参数
     * @param session 用户会话
     */
    @PostMapping("/add")
    public ResponseData add(HttpServletRequest request, HttpSession session) {
        String account = request.getParameter("fullname");
        User LoginUser = (User) session.getAttribute("user");
        if (account.equals(LoginUser.getAccount())) {
            User user = this.userService.getUserByAccount(account);
            EstablishAssociation establishAssociation = new EstablishAssociation();
            establishAssociation.setAssociation_name(request.getParameter("simplename"));
            establishAssociation.setApply_time(new Date());
            establishAssociation.setReason(request.getParameter("tips"));
            establishAssociation.setUser_id(user.getId());
            establishAssociation.setState(0);
            int i = this.establishAssociationService.insert(establishAssociation);
            if (i == -1) {
                return ResponseData.error(402, "你已经提交申请，请等待管理员审核");
            }
        } else {
            return ResponseData.error(402, "学号填写错误，请输入该用户账号学号");
        }
        return SUCCESS_TIP;
    }

    /**
     * 获取社团创建申请列表
     * @param currentPage 当前页码
     */
    @GetMapping("/establishList")
    public ResponseData findAll(@RequestParam(defaultValue = "1") int currentPage) {
        PageInfo<EstablishAssociation> establishAssociationPageInfo = this.establishAssociationService.findAll(currentPage);
        return ResponseData.success(establishAssociationPageInfo);
    }

    /**
     * 同意创建社团申请
     * @param id 申请ID
     */
    @PutMapping("/agreeEstablish")
    public ResponseData agreeEstablish(@RequestParam int id) {
        int state = 1;
        this.establishAssociationService.updateStateById(id, state);
        EstablishAssociation establishAssociation = this.establishAssociationService.selectById(id);
        Association association = new Association();
        association.setAssociation_name(establishAssociation.getAssociation_name());
        association.setCreateTime(new Date());
        association.setAssociation_type(1);
        this.associationService.insertAssociation(association);

        Association association1 = this.associationService.getAssociationIdByName(establishAssociation.getAssociation_name());
        int associationId = association1.getId();
        int userId = establishAssociation.getUser_id();
        int roleId = 2;
        this.joinAssociationService.insertJoinAssociation(userId, associationId, roleId);
        return SUCCESS_TIP;
    }

    /**
     * 拒绝创建社团申请
     * @param id 申请ID
     */
    @PutMapping("/disagreeEstablish")
    public ResponseData disagreeEstablish(@RequestParam int id) {
        int state = 2;
        this.establishAssociationService.updateStateById(id, state);
        return SUCCESS_TIP;
    }

    /**
     * 获取社团详情
     * @param id 社团ID
     */
    @GetMapping("/associationInfo")
    public ResponseData associationInfo(@RequestParam int id) {
        Association association = this.associationService.getAssociationIdById(id);
        return ResponseData.success(association);
    }

    /**
     * 更新社团信息
     * @param request 请求参数
     * @param id 社团ID
     * @param session 用户会话
     */
    @PutMapping("/associationInfoUpdate")
    public ResponseData associationInfoUpdate(HttpServletRequest request, @RequestParam int id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Integer> userId = this.associationService.getAssociationAdministratorId(id);
        Association association = this.associationService.getAssociationIdById(id);
        if (userId.contains(user.getId())) {
            association.setAssociation_type(Integer.parseInt(request.getParameter("association_type")));
            association.setImg(request.getParameter("img"));
            association.setDescription(request.getParameter("description"));
            association.setNotice(request.getParameter("notice"));
            this.associationService.updateAssociation(association);
            return ResponseData.success("更新成功");
        } else {
            return ResponseData.error(403, "权限不足");
        }
    }
}