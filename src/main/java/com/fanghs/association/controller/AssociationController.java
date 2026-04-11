package com.fanghs.association.controller;

import com.fanghs.association.bean.*;
import com.fanghs.association.service.*;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;

@RequestMapping("/dept")
@Controller
public class AssociationController extends BaseController {

    private String PREFIX = "/system/dept/";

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

    /**
     * 获取部门的tree列表
     */
    @RequestMapping(value = "/tree")
    @ResponseBody
    public List tree(HttpSession session) {
        User user = (User)session.getAttribute("user");
        List<Role>  roleLists = this.userService.queryUserRoleList(user.getId());
        List roleId = new ArrayList();
        for (Role role : roleLists){
            roleId.add(role.getId());
        }
        if (roleId.contains(1)){
            //超级管理员显示全部社团
            List associationTree = this.associationService.getAllAssociationNameWithId();
            return associationTree;
        }else {
            //社团管理员、会员显示加入的社团
            List userAssociationTree = this.associationService.getUserAssociation(user.getId(),null);
            return userAssociationTree;
        }
    }

    /**
     * 跳转到社团一览页面
     */
    @RequestMapping("/club")
    public String allClub(Model model) {
        return PREFIX + "allclub";
    }

    /**
     * 获取所有的社团（包括社团信息）
     * @param condition
     * @return
     */
    @RequestMapping(value = "/allclub")
    @ResponseBody
    public Object allClub(String condition, String clubCategory, HttpSession session) {
        if ("6".equals(clubCategory)){
            User user = (User)session.getAttribute("user");
            List<Map<String, Object>> userList = this.associationService.getUserAssociation(user.getId(),condition);
            return super.warpObject(new DeptWarpper(userList));
        }else {
            List<Map<String, Object>> list = this.associationService.allAssociation(condition, clubCategory);
            return super.warpObject(new DeptWarpper(list));
        }
    }

    /**
     * 申请加入社团
     */
    @RequestMapping(value = "/apply")
    @ResponseBody
    public Object join(@RequestParam int deptId, HttpSession session) {
        JoinAssociation join = new JoinAssociation();
        User user = (User) session.getAttribute("user");
        join.setAssociationId(deptId);
        join.setUserId(user.getId());
        join.setApplyTime(new Date());
        join.setState(0);
        JoinAssociation joinAssociation1 = this.joinAssociationService.checkJoin(join);
        if (joinAssociation1!=null){
            throw new ServiceException(402,"你已经提交申请，请等待管理员审核！！！");
        }
        int i = this.userService.insert(join);
        if (i==-1){
            throw new ServiceException(402,"你已是该社团会员！！！");
        }
        Message message = new Message();
        message.setTitle("审核成员加入社团");
        String associationName = this.associationService.getAssociationIdById(deptId).getAssociation_name();
        message.setContent(user.getUsername()+"申请加入"+associationName+",请及时处理。");
        message.setSendUser(6);
        message.setCreatetime(new Date());
        List list = this.associationService.getAssociationAdministratorId(deptId);
        for (int j =0; j<list.size(); j++){
            message.setReceiveUser((int)list.get(j));
            this.messageService.insert(message);
        }
        return SUCCESS_TIP;
    }

    /**
     * 跳转到创建社团
     */
    @RequestMapping("/dept_apply")
    public String deptAdd() {
        return PREFIX + "dept_add";
    }

    /**
     * 申请创建社团
     */
    @RequestMapping(value = "/add")
    @ResponseBody
    public Object add(HttpServletRequest request,HttpSession session) {
        String account = request.getParameter("fullname");
        User LoginUser = (User) session.getAttribute("user");
        if (account.equals(LoginUser.getAccount())){
            User user = this.userService.getUserByAccount(account);
            EstablishAssociation establishAssociation = new EstablishAssociation();
            establishAssociation.setAssociation_name(request.getParameter("simplename"));
            establishAssociation.setApply_time(new Date());
            establishAssociation.setReason(request.getParameter("tips"));
            establishAssociation.setUser_id(user.getId());
            establishAssociation.setState(0);
            int i = this.establishAssociationService.insert(establishAssociation);
            if (i==-1){
                throw new ServiceException(402,"你已经提交申请，请等待管理员审核！！！");
            }
        }else {
            throw new ServiceException(402,"学号填写错误，请输入该用户账号学号！！！");
        }
        return SUCCESS_TIP;
    }

    /**
     * 跳转到申请创建社团列表
     */
    @RequestMapping("/establishList")
    @ResponseBody
    public ModelAndView findAll(@RequestParam(defaultValue = "1")int currentPage) {
        PageInfo<EstablishAssociation> establishAssociationPageInfo = this.establishAssociationService.findAll(currentPage);
        ModelAndView mv = new ModelAndView();
        mv.addObject("establishAssociationPageInfo", establishAssociationPageInfo);
        mv.setViewName(PREFIX + "dept_agree");
        return mv;
    }

    /**
     * 同意申请
     * @param id
     * @return
     */
    @RequestMapping("/agreeEstablish")
    public String agreeEstablish(int id){
        int state = 1;      //1:同意
        //修改活动状态
        this.establishAssociationService.updateStateById(id,state);
        //获取该记录
        EstablishAssociation establishAssociation = this.establishAssociationService.selectById(id);
        Association association = new Association();
        //获取社团名称
        association.setAssociation_name(establishAssociation.getAssociation_name());
//        //获取img地址
//        association.setImg("http://pic1.cxtuku.com/00/16/14/b604ffa0822c.jpg");
        //获取当前时间
        association.setCreateTime(new Date());
        //社团类别默认为体育竞技(association_type=1)
        association.setAssociation_type(1);
        //插入该社团到t_association表中
        this.associationService.insertAssociation(association);

        //通过association_name查询该记录并获得该社团id
        Association association1 = this.associationService.getAssociationIdByName(establishAssociation.getAssociation_name());
        //获取该社团id
        int associationId = association1.getId();
        //获取申请人id
        int userId = establishAssociation.getUser_id();
        //角色为该社团管理员 roleId=2
        int roleId = 2;
        //插入数据到t_user_association表
        this.joinAssociationService.insertJoinAssociation(userId,associationId,roleId);
        return "redirect:establishList";
    }
    /**
     * 拒绝申请
     * @param id
     * @return
     */
    @RequestMapping("/disagreeEstablish")
    public String disagreeEstablish(int id){
        int state = 2;      //2:不同意
        //修改活动状态
        this.establishAssociationService.updateStateById(id,state);
        return "redirect:establishList";
    }


    @RequestMapping("/associationInfo")
    @ResponseBody
    public ModelAndView associationInfo(int id) {
        Association association = this.associationService.getAssociationIdById(id);
        ModelAndView mv = new ModelAndView();
        mv.addObject("association", association);
        mv.setViewName(PREFIX + "association_info");
        return mv;
    }

    @RequestMapping("/associationInfoUpdate")
    @ResponseBody
    public ModelAndView associationInfoUpdate(HttpServletRequest request,int id,HttpSession session) {
        User user = (User)session.getAttribute("user");
        List<Integer> userId = this.associationService.getAssociationAdministratorId(id);
        Association association = this.associationService.getAssociationIdById(id);
        ModelAndView mv = new ModelAndView();
        if (userId.contains(user.getId())) {
            association.setAssociation_type(Integer.parseInt(request.getParameter("association_type")));
            association.setImg(request.getParameter("img"));
            association.setDescription(request.getParameter("description"));
            association.setNotice(request.getParameter("notice"));
            this.associationService.updateAssociation(association);
            mv.addObject("tips","更新成功。");
        }else {
            mv.addObject("tips","更新失败，权限不足！！！");
        }
        mv.addObject("association", association);
        mv.setViewName(PREFIX + "association_info");
        return mv;
    }

}
