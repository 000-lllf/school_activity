package com.example.activity.controller;

import com.example.activity.entity.Activity;
import com.example.activity.entity.User;
import com.example.activity.service.ActivityService;
import com.example.activity.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    /**
     * 获取当前用户
     */
    private User getCurrentUser() {
        return userService.getCurrentUser();
    }

    /**
     * 检查是否是管理员
     */
    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equals(user.getRole());
    }

    /**
     * 管理员首页
     */
    @GetMapping("/")
    public String adminHome(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        model.addAttribute("user", currentUser);
        return "redirect:/admin/activity/review";
    }

    /**
     * 待审核活动列表
     */
    @GetMapping("/activity/review")
    public String reviewList(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        List<Activity> activities = activityService.getPendingReviewActivities();
        model.addAttribute("activities", activities);
        model.addAttribute("user", currentUser);
        return "activity-review";
    }

    /**
     * 审核详情页面
     */
    @GetMapping("/activity/review/{id}")
    public String reviewPage(@PathVariable Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        Activity activity = activityService.getById(id);
        if (activity == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "活动不存在");
            return "redirect:/admin/activity/review";
        }

        // 可以查看所有活动的详情，不只是待审核的
        // 但只有待审核的活动才显示审核按钮
        model.addAttribute("activity", activity);
        model.addAttribute("user", currentUser);
        return "detail";
    }

    /**
     * 审核通过
     */
    @PostMapping("/activity/review/{id}/approve")
    public String approveActivity(@PathVariable Integer id,
                                  RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        try {
            // 先检查活动是否仍然待审核
            Activity activity = activityService.getById(id);
            if (activity == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "活动不存在");
                return "redirect:/admin/activity/review";
            }

            if (activity.getReviewStatus() != 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "该活动已审核，无法重复审核");
                return "redirect:/admin/activity/review";
            }

            boolean result = activityService.reviewActivity(id, 1, null);
            if (result) {
                redirectAttributes.addFlashAttribute("successMessage", "审核通过成功");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "审核通过失败");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "审核失败：" + e.getMessage());
        }

        return "redirect:/admin/activity/review";
    }

    /**
     * 审核拒绝页面
     */
    @GetMapping("/activity/review/{id}/reject")
    public String rejectPage(@PathVariable Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        Activity activity = activityService.getById(id);
        if (activity == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "活动不存在");
            return "redirect:/admin/activity/review";
        }

        if (activity.getReviewStatus() != 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "该活动已审核，无法重复审核");
            return "redirect:/admin/activity/review";
        }

        model.addAttribute("activity", activity);
        model.addAttribute("user", currentUser);
        return "reject-activity";
    }

    /**
     * 审核拒绝
     */
    @PostMapping("/activity/review/{id}/reject")
    public String rejectActivity(@PathVariable Integer id,
                                 @RequestParam String rejectionReason,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        try {
            // 先检查活动是否仍然待审核
            Activity activity = activityService.getById(id);
            if (activity == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "活动不存在");
                return "redirect:/admin/activity/review";
            }

            if (activity.getReviewStatus() != 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "该活动已审核，无法重复审核");
                return "redirect:/admin/activity/review";
            }

            // 验证拒绝原因
            if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "拒绝原因不能为空");
                return "redirect:/admin/activity/review/" + id + "/reject";
            }

            boolean result = activityService.reviewActivity(id, 2, rejectionReason.trim());
            if (result) {
                redirectAttributes.addFlashAttribute("successMessage", "审核拒绝成功");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "审核拒绝失败");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "审核失败：" + e.getMessage());
        }

        return "redirect:/admin/activity/review";
    }

    /**
     * 查看已审核活动详情（可选功能）
     */
    @GetMapping("/activity/detail/{id}")
    public String viewActivityDetail(@PathVariable Integer id,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        Activity activity = activityService.getById(id);
        if (activity == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "活动不存在");
            return "redirect:/admin/activity/review";
        }

        model.addAttribute("activity", activity);
        model.addAttribute("user", currentUser);
        return "detail";
    }

    /**
     * 学生管理页面
     */
    @GetMapping("/users")
    public String studentManagePage(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        List<User> students = userService.getAllStudents();
        model.addAttribute("students", students);
        model.addAttribute("user", currentUser);
        return "student-manage"; // 你的学生管理页面模板
    }

    /**
     * 重置学生密码（从学生管理页面直接调用）
     */
    @PostMapping("/users/reset-password")
    public String resetPassword(@RequestParam String studentId,
                                RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !isAdmin(currentUser)) {
            return "redirect:/login";
        }

        try {
            // 调用服务重置密码
            String defaultPassword = "123456";

            boolean success = userService.resetPasswordByAdmin(studentId, defaultPassword);
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "学号 " + studentId + " 的密码已重置为：123456");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "学号 " + studentId + " 的密码重置失败");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "密码重置失败：" + e.getMessage());
        }

        return "redirect:/admin/users";
    }
}