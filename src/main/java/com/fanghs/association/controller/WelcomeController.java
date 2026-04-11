package com.fanghs.association.controller;

import com.fanghs.association.bean.Association;
import com.fanghs.association.bean.User;
import com.fanghs.association.mapper.ActivityMapper;
import com.fanghs.association.mapper.AssociationMapper;
import com.fanghs.association.mapper.JoinAssociationMapper;
import com.fanghs.association.mapper.UserMapper;
import com.fanghs.association.service.ActivityService;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ResponseData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/welcome")
public class WelcomeController extends BaseController {

    @Autowired
    private AssociationService associationService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private AssociationMapper associationMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JoinAssociationMapper joinAssociationMapper;

    @GetMapping("/clublist")
    public ResponseData clublist(@RequestParam(required = false) String condition) {
        List<Map<String, Object>> list = this.associationService.associationList(condition);
        return ResponseData.success(new DeptWarpper(list).wrap());
    }

    /**
     * 获取社团详情
     * @param id 社团ID
     */
    @GetMapping("/club/{id}")
    public ResponseData club(@PathVariable("id") int id) {
        List<Map<String, Object>> list = this.associationService.queryAssociationInfo(id);
        return ResponseData.success(new DeptWarpper(list).wrap());
    }

    /**
     * 获取社团活动列表
     * @param id 社团ID
     * @param condition 搜索条件
     */
    @GetMapping("/clubactivity/{id}")
    public ResponseData clubActivity(@PathVariable int id,
                                     @RequestParam(required = false) String condition) {
        List<Map<String, Object>> activityList = this.activityService.activity_association(id, condition, null);
        return ResponseData.success(new DeptWarpper(activityList).wrap());
    }

    /**
     * 按分类获取社团列表
     * @param categoryId 分类ID
     * @param condition 搜索条件
     */
    @GetMapping("/clublist/category/{categoryId}")
    public ResponseData associationListWithTypeId(@PathVariable int categoryId,
                                                   @RequestParam(required = false) String condition) {
        List<Map<String, Object>> list = this.associationService.associationListWithTypeId(categoryId, condition);
        return ResponseData.success(new DeptWarpper(list).wrap());
    }

    /**
     * 获取系统统计数据
     * 包括社团总数、活动总数、用户总数和申请总数
     */
    @GetMapping("/stats")
    public ResponseData stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalClubs", associationMapper.getTotalCount());
        stats.put("totalActivities", activityMapper.getTotalCount());
        stats.put("totalUsers", userMapper.getTotalCount(null));
        stats.put("totalApplies", joinAssociationMapper.getTotalCount());
        return ResponseData.success(stats);
    }

    /**
     * 获取用户加入的社团列表
     * @param userId 用户ID
     */
    @GetMapping("/myclubs")
    public ResponseData myClubs(@RequestParam int userId) {
        List<Map<String, Object>> list = associationService.getUserAssociation(userId, null);
        return ResponseData.success(new DeptWarpper(list).wrap());
    }
}