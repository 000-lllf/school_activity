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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/organizer")  // 使用您项目中的路径
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    // 时间格式化器
    private static final DateTimeFormatter INPUT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    // 获取当前用户
    private User getCurrentUser() {
        return userService.getCurrentUser();
    }

    /**
     * 创建活动页面 - 对应您项目中的 /organizer/create
     */
    @GetMapping("/create")
    public String createPage(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("activity", new Activity());
        model.addAttribute("categories", new String[]{"Sports", "Values", "Academic", "Arts", "Volunteering"});
        model.addAttribute("user", currentUser);

        return "create";
    }

    /**
     * 创建活动
     */
    @PostMapping("/create")
    public String createActivity(@ModelAttribute Activity activity,
                                 @RequestParam("activityStartTimeStr") String activityStartTimeStr,
                                 @RequestParam("activityEndTimeStr") String activityEndTimeStr,
                                 @RequestParam("registrationStartTimeStr") String registrationStartTimeStr,
                                 @RequestParam("registrationEndTimeStr") String registrationEndTimeStr,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            // 转换时间
            activity.setActivityStartTime(LocalDateTime.parse(activityStartTimeStr, INPUT_FORMATTER));
            activity.setActivityEndTime(LocalDateTime.parse(activityEndTimeStr, INPUT_FORMATTER));
            activity.setRegistrationStartTime(LocalDateTime.parse(registrationStartTimeStr, INPUT_FORMATTER));
            activity.setRegistrationEndTime(LocalDateTime.parse(registrationEndTimeStr, INPUT_FORMATTER));

            // 使用当前用户ID
            activityService.createActivity(activity, currentUser.getId());

            redirectAttributes.addFlashAttribute("successMessage", "活动创建成功，等待审核");
            return "redirect:/organizer/manage";  // 重定向到管理页面

        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("activity", activity);
            model.addAttribute("categories", new String[]{"体育", "德育", "学术", "艺术", "志愿"});
            model.addAttribute("user", currentUser);
            return "create";
        }
    }

    /**
     * 编辑活动页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Activity activity = activityService.getById(id);
        if (activity == null) {
            return "redirect:/organizer/manage";
        }

        // 只能编辑自己创建的活动
        if (!activity.getOrganizerId().equals(currentUser.getId())) {
            return "redirect:/organizer/manage";
        }

        // 将时间转换为表单需要的格式
        model.addAttribute("activity", activity);
        model.addAttribute("activityStartTime", activity.getActivityStartTime().format(INPUT_FORMATTER));
        model.addAttribute("activityEndTime", activity.getActivityEndTime().format(INPUT_FORMATTER));
        model.addAttribute("registrationStartTime", activity.getRegistrationStartTime().format(INPUT_FORMATTER));
        model.addAttribute("registrationEndTime", activity.getRegistrationEndTime().format(INPUT_FORMATTER));
        model.addAttribute("categories", new String[]{"体育", "德育", "学术", "艺术", "志愿"});
        model.addAttribute("user", currentUser);

        return "edit";  // 直接返回 templates/edit.html
    }

    /**
     * 编辑活动
     */
    @PostMapping("/edit/{id}")
    public String editActivity(@PathVariable Integer id,
                               @ModelAttribute Activity activity,
                               @RequestParam("activityStartTimeStr") String activityStartTimeStr,
                               @RequestParam("activityEndTimeStr") String activityEndTimeStr,
                               @RequestParam("registrationStartTimeStr") String registrationStartTimeStr,
                               @RequestParam("registrationEndTimeStr") String registrationEndTimeStr,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            // 转换时间字符串为LocalDateTime
            activity.setActivityStartTime(LocalDateTime.parse(activityStartTimeStr, INPUT_FORMATTER));
            activity.setActivityEndTime(LocalDateTime.parse(activityEndTimeStr, INPUT_FORMATTER));
            activity.setRegistrationStartTime(LocalDateTime.parse(registrationStartTimeStr, INPUT_FORMATTER));
            activity.setRegistrationEndTime(LocalDateTime.parse(registrationEndTimeStr, INPUT_FORMATTER));

            activityService.editActivity(id, activity, currentUser.getId());

            redirectAttributes.addFlashAttribute("successMessage", "活动编辑成功");
            return "redirect:/organizer/manage";

        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("activity", activity);
            model.addAttribute("activityStartTime", activityStartTimeStr);
            model.addAttribute("activityEndTime", activityEndTimeStr);
            model.addAttribute("registrationStartTime", registrationStartTimeStr);
            model.addAttribute("registrationEndTime", registrationEndTimeStr);
            model.addAttribute("categories", new String[]{"Sports", "Values", "Academic", "Arts", "Volunteering"});
            model.addAttribute("user", currentUser);
            return "edit";
        }
    }

    /**
     * 我的活动列表 - 对应 /organizer/manage
     */
    @GetMapping("/manage")
    public String myActivities(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Activity> activities = activityService.getUserActivities(currentUser.getId());
        model.addAttribute("activities", activities);
        model.addAttribute("user", currentUser);
        return "my-activities";
    }

    /**
     * 活动详情页面
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        Activity activity = activityService.getById(id);
        if (activity == null) {
            return "redirect:/organizer/manage";
        }

        model.addAttribute("activity", activity);
        model.addAttribute("user", currentUser);
        return "detail";
    }
}
