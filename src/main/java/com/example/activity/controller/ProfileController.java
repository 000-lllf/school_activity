package com.example.activity.controller;

import com.example.activity.dto.AccountDeleteRequest;
import com.example.activity.dto.ProfileUpdateRequest;
import com.example.activity.entity.User;
import com.example.activity.service.EmailCodeService;
import com.example.activity.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailCodeService emailCodeService;


    /**
     * 个人设置页面
     */
    @GetMapping("")
    public String profile(Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);
        model.addAttribute("profileUpdateRequest", new ProfileUpdateRequest());
        model.addAttribute("accountDeleteRequest", new AccountDeleteRequest());
        return "profile";
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    @ResponseBody
    public String sendEmailCode(@RequestParam String email) {
        try {
            // 验证邮箱是否属于当前用户或是否为空
            User currentUser = userService.getCurrentUser();
            String userEmail = email != null && !email.trim().isEmpty() ?
                    email : currentUser.getEmail();

            if (userEmail == null || userEmail.trim().isEmpty()) {
                return "请先设置邮箱";
            }

            // 检查邮箱格式
            if (!isValidEmail(userEmail)) {
                return "邮箱格式不正确";
            }

            emailCodeService.sendCode(userEmail);
            return "success";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * 更新个人信息 - 主要处理密码修改
     */
    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute ProfileUpdateRequest request,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", currentUser);
            model.addAttribute("accountDeleteRequest", new AccountDeleteRequest());
            return "profile";
        }

        try {
            // 调用 UserServiceImpl 中的 updatePassword 方法
            User updatedUser = userService.updatePassword(request);
            redirectAttributes.addFlashAttribute("successMessage", "密码更新成功");

            // 修改密码后需要重新登录
            redirectAttributes.addFlashAttribute("infoMessage", "密码已修改，请重新登录");
            return "redirect:/logout";

        } catch (RuntimeException e) {
            model.addAttribute("user", currentUser);
            model.addAttribute("accountDeleteRequest", new AccountDeleteRequest());
            model.addAttribute("errorMessage", e.getMessage());
            return "profile";
        }
    }

    /**
     * 验证当前密码
     */
    @PostMapping("/verify-password")
    @ResponseBody
    public boolean verifyPassword(@RequestParam String password) {
        return userService.verifyCurrentPassword(password);
    }

    /**
     * 验证邮箱验证码
     */
    @PostMapping("/verify-email-code")
    @ResponseBody
    public boolean verifyEmailCode(@RequestParam String email,
                                   @RequestParam String code) {
        try {
            User currentUser = userService.getCurrentUser();
            String userEmail = email != null && !email.trim().isEmpty() ?
                    email : currentUser.getEmail();

            if (userEmail == null || userEmail.trim().isEmpty()) {
                return false;
            }

            return emailCodeService.verifyCode(userEmail, code);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 注销账号
     */
    @PostMapping("/delete_account")
    public String deleteAccount(@Valid @ModelAttribute AccountDeleteRequest request,
                                BindingResult bindingResult,
                                HttpServletRequest httpRequest,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            User currentUser = userService.getCurrentUser();
            model.addAttribute("user", currentUser);
            model.addAttribute("profileUpdateRequest", new ProfileUpdateRequest());
            return "profile";
        }

        try {
            userService.deleteAccount(request);
            httpRequest.getSession().invalidate();
            redirectAttributes.addFlashAttribute("successMessage", "账号已成功注销");
            return "redirect:/login";
        } catch (RuntimeException e) {
            User currentUser = userService.getCurrentUser();
            model.addAttribute("user", currentUser);
            model.addAttribute("profileUpdateRequest", new ProfileUpdateRequest());
            model.addAttribute("errorMessage", e.getMessage());
            return "profile";
        }
    }

    /**
     * 单独更新邮箱
     */
    @PostMapping("/update-email")
    @ResponseBody
    public String updateEmail(@RequestParam String email,
                              @RequestParam String password) {
        try {
            if (!userService.verifyCurrentPassword(password)) {
                return "密码错误";
            }
            userService.updateEmail(email);
            return "success";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 单独更新手机号
     */
    @PostMapping("/update-phone")
    @ResponseBody
    public String updatePhone(@RequestParam String phone,
                              @RequestParam String password) {
        try {
            if (!userService.verifyCurrentPassword(password)) {
                return "密码错误";
            }
            userService.updatePhone(phone);
            return "success";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }

    /**
     * 更新学院专业信息
     */
    @PostMapping("/update-college-major")
    @ResponseBody
    public String updateCollegeMajor(@RequestParam String college,
                                     @RequestParam String major) {
        try {
            // 验证参数
            if (college == null || college.trim().isEmpty()) {
                return "请选择学院";
            }

            if (major == null || major.trim().isEmpty()) {
                return "请输入专业";
            }

            userService.updateCollegeAndMajor(college, major);
            return "success";
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }
}
