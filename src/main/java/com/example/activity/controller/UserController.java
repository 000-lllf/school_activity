package com.example.activity.controller;

import com.example.activity.dto.RegisterRequest;
import com.example.activity.entity.User;
import com.example.activity.service.UserService;
import com.example.activity.util.CaptchaUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

@Controller
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute RegisterRequest registerRequest,
                                 BindingResult bindingResult,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        // 1. 验证码校验
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(registerRequest.getCaptcha())) {
            model.addAttribute("errorMessage", "验证码错误或已过期");
            model.addAttribute("registerRequest", registerRequest);
            return "register";
        }

        // 清除已使用的验证码
        session.removeAttribute("captcha");

        // 2. 如果有字段验证错误
        if (bindingResult.hasErrors()) {
            return "register";
        }

        // 3. 密码一致性验证
        if (registerRequest.getConfirmPassword() != null &&
                !registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            model.addAttribute("errorMessage", "两次输入的密码不一致");
            model.addAttribute("registerRequest", registerRequest);
            return "register";
        }

        // 4. 注册用户
        try {
            User user = userService.register(registerRequest);
            redirectAttributes.addFlashAttribute("successMessage", "注册成功，请登录");
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("registerRequest", registerRequest);
            return "register";
        }
    }

    @GetMapping("/captcha")
    public void getCaptcha(HttpSession session, HttpServletResponse response) throws IOException {
        // 生成验证码
        CaptchaUtil.Captcha captcha = CaptchaUtil.generateCaptcha();

        // 将验证码文本存入session
        session.setAttribute("captcha", captcha.getCode());

        // 设置响应头，禁止缓存
        response.setContentType(MediaType.IMAGE_PNG_VALUE);
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 输出图片
        BufferedImage image = captcha.getImage();
        ImageIO.write(image, "png", response.getOutputStream());
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/main";
    }
}
