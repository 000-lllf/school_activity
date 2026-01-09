package com.example.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.activity.dto.MainStatsDTO;
import com.example.activity.entity.Activity;
import com.example.activity.entity.SignUp;
import com.example.activity.entity.User;
import com.example.activity.mapper.SignUpMapper;
import com.example.activity.service.ActivityService;
import com.example.activity.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class MainController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @Autowired
    private SignUpMapper signUpMapper;

    @GetMapping("/main")
    public String main(Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 获取统计数据
        MainStatsDTO stats = getMainStats(currentUser);

        model.addAttribute("user", currentUser);
        model.addAttribute("stats", stats);

        return "main";
    }

    /**
     * 获取首页统计数据
     */
    private MainStatsDTO getMainStats(User currentUser) {
        MainStatsDTO stats = new MainStatsDTO();

        // 总活动数（所有已审核的活动）
        List<Activity> approvedActivities = activityService.getApprovedActivities();
        stats.setTotalActivities(approvedActivities != null ? approvedActivities.size() : 0);

        // 我的参与数（当前用户参与的活动）
        QueryWrapper<SignUp> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", currentUser.getStudentId());
        Long count = signUpMapper.selectCount(queryWrapper);
        stats.setMyParticipations(count != null ? count.intValue() : 0);

        // 我创建的活动数
        List<Activity> myCreatedActivities = activityService.getUserActivities(currentUser.getId());
        stats.setMyCreatedActivities(myCreatedActivities != null ? myCreatedActivities.size() : 0);

        // 如果是管理员，显示待审核数和总用户数
        if ("ADMIN".equals(currentUser.getRole())) {
            // 待审核活动数
            List<Activity> pendingActivities = activityService.getPendingReviewActivities();
            stats.setPendingApproval(pendingActivities != null ? pendingActivities.size() : 0);

            // 总用户数
            List<User> allUsers = userService.getAllUsers();
            stats.setTotalUsers(allUsers != null ? allUsers.size() : 0);
        } else {
            // 非管理员显示0或隐藏
            stats.setPendingApproval(0);
            stats.setTotalUsers(0);
        }

        return stats;
    }
}