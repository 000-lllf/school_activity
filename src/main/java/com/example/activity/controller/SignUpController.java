package com.example.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.activity.dto.ActivityAndStatus;
import com.example.activity.dto.UserAndActivity;
import com.example.activity.entity.Activity;
import com.example.activity.entity.SignUp;
import com.example.activity.entity.User;
import com.example.activity.mapper.SignUpMapper;
import com.example.activity.service.ActivityService;
import com.example.activity.service.SignUpService;
import com.example.activity.service.UserService;
import com.opencsv.CSVWriter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Max;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Controller
public class SignUpController {
    @Autowired
    private ActivityService activityService;
    @Autowired
    private SignUpService signUpService;
    @Autowired
    private UserService userService;
    @Autowired
    private SignUpMapper signUpMapper;

    // 获取当前用户
    private User getCurrentUser() {
        return userService.getCurrentUser();
    }



    @GetMapping("/list")
    public String list(
            @RequestParam(value = "activityName", required = false) String activityName,
            @RequestParam(value = "activityVenue", required = false) String activityVenue,
            @RequestParam(value = "startTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime,
            Model model
    ) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", currentUser);

        // 1. 获取所有审核通过的活动（带搜索条件）
        List<Activity> activities = activityService.selectReviewActivitiesWithSearch(
                activityName, activityVenue, startTime, endTime
        );

        // 2. 创建带状态的活动列表
        List<ActivityAndStatus> activityList = new ArrayList<>();

        for (Activity activity : activities) {
            ActivityAndStatus dto = new ActivityAndStatus();
            dto.setActivity(activity);

            Integer activityStatus = activity.getActivityStatus();
            String buttonStatus;
            Integer MaxNumber=activity.getMaxParticipants();
            Integer currentNumber=activity.getCurrentParticipants();
            if (currentNumber>=MaxNumber){
                log.info("已达人数上限");
                buttonStatus="已达人数上限";
                dto.setStatus(buttonStatus);
                activityList.add(dto);
                continue;

            }
            if(activityStatus == 5){
                continue;
            }


            if (activityStatus == 2) { // 报名中
                Integer signUpId = signUpService.selectSignupId(
                        //获取当前用户
                        currentUser.getStudentId(),
                        activity.getActivityId()
                );
                SignUp signUp = signUpService.getById(signUpId);
                buttonStatus = determineButtonText(signUp);
                dto.setStatus(buttonStatus);
            } else {


                buttonStatus = getActivityStatusText(activityStatus);
                dto.setStatus(buttonStatus);
            }
            activityList.add(dto);
        }

        // 3. 将搜索条件回传到前端，用于表单回显
        model.addAttribute("activityName", activityName);
        model.addAttribute("activityVenue", activityVenue);
        model.addAttribute("startTime", startTime);
        model.addAttribute("endTime", endTime);

        // 4. 传递带状态的活动列表（注意变量名改为activityList避免与Java关键字冲突）
        model.addAttribute("List", activityList);
        log.info("搜索结果数量: {}", activityList.size());

        return "scan_activity";
    }

    private String getActivityStatusText(Integer activityStatus) {
        if (activityStatus == null) {
            return "状态未知";
        }



        switch (activityStatus) {
            case 1:
                return "未开始";
            case 2:
                return "报名中"; // 这里其实不会执行，因为已经在Controller中处理了
            case 3:
                return "报名已结束";
            case 4:
                return "活动进行中";
            case 5:
                return "已结束";
            default:
                return "已取消";
        }
    }

    // 判断按钮文字的方法
    private String determineButtonText(SignUp signUp) {
        if (signUp == null) {
            return "立即报名";  // 没有报名记录
        }


        // 检查取消次数
        Integer cancelCount = signUp.getCancelCount() != null ? signUp.getCancelCount() : 0;
        if (cancelCount >= 3) {
            return "已超过报名次数";
        }
        //默认报名后会创建表的状态为已经报名，未超过三次已经报名
        if ("registered".equals(signUp.getSignupStatus())) {
            return "已报名";
            //未超过三次的取消报名之后cancel
        } else if ("cancel".equals(signUp.getSignupStatus())) {

            //取消后record_status='disabled'，所以这里不会显示"重新报名"
            // 因为record_status='disabled'时，前端当做没记录，显示"立即报名"
            if ("available".equals(signUp.getRecordStatus())) {
                //未超过三次，已取消cancel,可看available
                return "重新报名";
            } else {
                //报名不超过三次，cancel，disable不可见
                return "立即报名";  // 正常情况应该不会走到这里
            }
        }


        return "立即报名";  // 默认
    }


    @PostMapping("/out/{activityId}")
    public void exportSimple(HttpServletResponse response,@PathVariable Integer activityId) throws IOException {
            User currentUser = getCurrentUser();

            Integer organizerId = currentUser.getId();
            List<SignUp> signUpList = signUpService.getActivitySignUpList(activityId, organizerId);

            List<User> studentList = new ArrayList<>();

            for (SignUp signUp : signUpList) {
                User student = userService.UserByStudentId(signUp.getStudentId());
                if (student != null) {
                    studentList.add(student);
            }
        }

        //设置UTF-8编码和BOM头
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"activities.csv\"");

        //（解决Excel中文乱码）
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        // 2. 使用UTF-8编码的Writer
        try (CSVWriter writer = new CSVWriter(
                new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8))) {

            writer.writeAll(convertToCsv(studentList));
        }
    }



        private List<String[]> convertToCsv (List <User> list) {
            List<String[]> data = new ArrayList<>();
            // 使用中文表头
            data.add(new String[]{"学号", "姓名","学院","电话号码"});
            for (User a : list) {
                data.add(new String[]{
                            // 根据你的字段名修改
                        a.getStudentId(),
                        a.getName(),
                        a.getCollege(),
                        a.getPhone()
                });
            }
            return data;

        }





    //个人取消管理
    @PostMapping("/cancel/{activityId}")

    public String cancel(Model model, @PathVariable Integer activityId) {
        User currentUser = getCurrentUser();
        String studentId=currentUser.getStudentId();

        //根据id修改报名表的状态，设为不可见
        Integer signupId=signUpService.selectSignupId(studentId,activityId);
        log.info(String.valueOf(signupId));
        Activity activity=activityService.getById(activityId);
        Integer Number=activity.getCurrentParticipants();

        activity.setCurrentParticipants(Number-1);
        activityService.updateById(activity);


        //状态改为取消状态
        signUpService.updateSignUpRigisterStatusById(signupId);
        //不可见模式
        signUpService.updateSignUpStatusById(signupId);

        return "redirect:/my-participations";

    }


    @GetMapping("/show")
    public String statisticsPage(Model model) {
        List<Map<String, Object>> categoryCounts = activityService.getActivityCountByCategory();

        List<Object[]> chartData = new ArrayList<>();
        Map<String, Integer> categoryMap = new LinkedHashMap<>();
        categoryMap.put("Sports", 0);
        categoryMap.put("Values", 0);
        categoryMap.put("Academic", 0);
        categoryMap.put("Arts", 0);
        categoryMap.put("Volunteering", 0);

        for (Map<String, Object> item : categoryCounts) {
            String category = (String) item.get("category");
            Long count = (Long) item.get("count");
            categoryMap.put(category, count.intValue());
        }

        for (Map.Entry<String, Integer> entry : categoryMap.entrySet()) {
            chartData.add(new Object[]{entry.getKey(), entry.getValue()});
        }

        // 只传一个 data 数组
        model.addAttribute("chartData", chartData);

        return "echarts";
    }

    @GetMapping("/admin/statistics")
    public String getUserSignupStatistics(Model model) {
        // 1. 查询报名次数最多的前10个学生
        List<Map<String, Object>> userSignupStats = getTopSignupUsers(10);

        // 2. 转换为前端需要的格式
        List<Object[]> chartData = new ArrayList<>();

        // 添加表头
        chartData.add(new Object[]{"学生姓名", "报名次数"});

        // 添加数据行
        for (Map<String, Object> stat : userSignupStats) {
            String userName = (String) stat.get("name");
            Long signupCount = (Long) stat.get("signup_count");
            chartData.add(new Object[]{userName, signupCount});
        }

        // 3. 添加到 Model
        model.addAttribute("chartData", chartData);
//        model.addAttribute("pageTitle", "学生报名次数统计");
//        model.addAttribute("totalUsers", userSignupStats.size());

        return "highcharts"; // 或者你的页面名
    }

    // 查询报名次数最多的学生
    private List<Map<String, Object>> getTopSignupUsers(int limit) {
        QueryWrapper<SignUp> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("student_id", "COUNT(*) as signup_count")
                .groupBy("student_id")
                .orderByDesc("signup_count")
                .last("LIMIT " + limit);

        List<Map<String, Object>> signupStats = signUpService.listMaps(queryWrapper);

        // 获取用户姓名
        for (Map<String, Object> stat : signupStats) {
            String studentId = (String) stat.get("student_id");
            User user = userService.getUserByStudentId(studentId);
            if (user != null) {
                stat.put("name", user.getName());
            } else {
                stat.put("name", "未知用户(" + studentId + ")");
            }
        }

        return signupStats;
    }


//        @GetMapping("/my-participations")
//        public String personlist(Model model) {
//
//        User currentUser = getCurrentUser();
//        if (currentUser == null) {
//            return "redirect:/login";
//        }
//
//        model.addAttribute("user", currentUser);
//
//        //根据个人id查看报名表有效（未取消）的报名信息
//
//        List<Activity> activities = activityService.getAvailableActivities(currentUser.getStudentId());
//        List<UserAndActivity> userAndActivityList = new ArrayList<>();
//
//        for (Activity activity : activities) {
//
//            // 创建DTO对象
//            UserAndActivity dto = new UserAndActivity();
//
//            // 获取用户studentId
//            dto.setStudentId(currentUser.getStudentId());
//            //获取用户名
//            dto.setName(currentUser.getName());
//            dto.setActivityId(activity.getActivityId());
//
//            // 设置活动信息
//            dto.setActivityCode(activity.getActivityCode());
//            //获取活动名
//            dto.setActivityName(activity.getActivityName());
//            //获取活动编码
//            dto.setActivityCode(activity.getActivityCode());
//            //获取活动地点
//            dto.setActivityVenue(activity.getActivityVenue());
//
//            //获取活动开始时间
//            dto.setActivityStartTime((activity.getActivityStartTime()));
//            //获取活动结束时间
//            dto.setActivityEndTime((activity.getActivityEndTime()));
//            //获取活动报名开始时间
//            dto.setRegistrationStartTime((activity.getRegistrationStartTime()));
//
//            //获取活动报名结束时间
//            dto.setRegistrationEndTime((activity.getRegistrationEndTime()));
//
//            userAndActivityList.add(dto);
//
//        }
//        log.info(userAndActivityList.toString());
//        model.addAttribute("userAndActivityList", userAndActivityList);
//        return "person";
//    }
    @GetMapping("/my-participations")
        public String personlist(
            Model model,
            @RequestParam(value = "activityName", required = false) String activityName,
            @RequestParam(value = "activityVenue", required = false) String activityVenue,
            @RequestParam(value = "startTime", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", currentUser);

    // 根据个人id查看报名表有效（未取消）的报名信息
    // 添加条件筛选
        List<Activity> activities = activityService.getAvailableActivities(
            currentUser.getStudentId(),
            activityName,
            activityVenue,
            startTime,
            endTime
        );

        List<UserAndActivity> userAndActivityList = new ArrayList<>();

        for (Activity activity : activities) {
        // 创建DTO对象
            UserAndActivity dto = new UserAndActivity();

        // 获取用户信息
            dto.setStudentId(currentUser.getStudentId());
            dto.setName(currentUser.getName());
            dto.setActivityId(activity.getActivityId());

        // 设置活动信息
            dto.setActivityCode(activity.getActivityCode());
            dto.setActivityName(activity.getActivityName());
            dto.setActivityCode(activity.getActivityCode());
            dto.setActivityVenue(activity.getActivityVenue());
            dto.setActivityStartTime(activity.getActivityStartTime());
            dto.setActivityEndTime(activity.getActivityEndTime());
            dto.setRegistrationStartTime(activity.getRegistrationStartTime());
            dto.setRegistrationEndTime(activity.getRegistrationEndTime());

            userAndActivityList.add(dto);
        }

    // 将搜索条件也传到前端，用于回显
        model.addAttribute("searchActivityName", activityName);
        model.addAttribute("searchActivityVenue", activityVenue);
        model.addAttribute("searchStartTime", startTime);
        model.addAttribute("searchEndTime", endTime);

        log.info("搜索条件: activityName={}, activityVenue={}, startTime={}, endTime={}",
                activityName, activityVenue, startTime, endTime);
        log.info("查询结果: {}", userAndActivityList.size());

        model.addAttribute("userAndActivityList", userAndActivityList);
        return "person";
    }


        @PostMapping("/signup/{activityId}")
        public String saveSeats(@PathVariable Integer activityId) {
            log.info("报名活动ID: {}", activityId);

            User currentUser = getCurrentUser();
            String studentId = currentUser.getStudentId();

            Activity activity = activityService.getById(activityId);
            if (activity == null || activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                return "redirect:/list";
            }

            // 查询报名记录
            Integer signUpId = signUpService.selectSignupId(studentId, activityId);
            SignUp signUp;

            if (signUpId == null) {
                // 新建记录
                signUp = new SignUp();
                signUp.setActivityId(activityId);
                signUp.setStudentId(studentId);
                signUp.setSignupStatus("registered");
                signUp.setRecordStatus("available");
                signUp.setCancelCount(1); // 第一次报名，设为1
                signUpService.save(signUp);
                log.info("新建报名记录，报名次数: 1");
            } else {
                // 更新现有记录
                signUp = signUpService.getById(signUpId);
                if (signUp == null) {
                    return "redirect:/list";
                }

                // 获取当前报名次数
                Integer currentCount = signUp.getCancelCount() != null ? signUp.getCancelCount() : 0;

                // 检查是否超过3次
                if (currentCount >= 3) {
                    log.warn("用户 {} 已超过报名次数限制: {}", studentId, currentCount);
                    return "redirect:/list";
                }

                // 报名次数加1
                signUp.setCancelCount(currentCount + 1);
                signUp.setSignupStatus("registered");
                signUp.setRecordStatus("available");
                signUpService.updateById(signUp);

                log.info("更新报名记录，报名次数: {}", currentCount + 1);
            }

            // 更新活动人数
            activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
            activityService.updateById(activity);

            return "redirect:/list";
        }

    /**
     * 发起者查看活动报名名单
     */
    @GetMapping("/signup/list/{activityId}")
    public String getActivitySignUpList(
            @PathVariable Integer activityId,
            Model model) {

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            Integer organizerId = currentUser.getId();

            // 2. 调用服务获取报名名单
            List<SignUp> signUpList = signUpService.getActivitySignUpList(activityId,organizerId);

            // 3. 获取活动详情
            Activity activity = activityService.getById(activityId);

            // 4. 将数据传递给模板
            model.addAttribute("activity", activity);
            model.addAttribute("signUpList", signUpList);
            model.addAttribute("user", currentUser);

            // 5. 获取学生详细信息
            List<User> studentList = new ArrayList<>();
            for (SignUp signUp : signUpList) {
                User student = userService.UserByStudentId(signUp.getStudentId());
                if (student != null) {
                    studentList.add(student);
                }
            }
            model.addAttribute("studentList", studentList);

            log.info("发起者 {} 查看活动 {} 的报名名单，共 {} 条记录",
                    currentUser.getName(), activityId, signUpList.size());

            return "organizer_signup_list";  // 返回模板名称

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            log.error("查看报名名单失败: {}", e.getMessage());
            return "redirect:/login";
        }
    }
    @GetMapping("/combined-charts")
    public String showCombinedCharts(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", currentUser);

        // 1. 获取学生报名数据（左侧气泡图）
        // 使用你原来的逻辑获取报名次数最多的学生
        QueryWrapper<SignUp> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("student_id", "COUNT(*) as signup_count")
                .groupBy("student_id")
                .orderByDesc("signup_count")
                .last("LIMIT 10");

        List<Map<String, Object>> signupStats = signUpService.listMaps(queryWrapper);

        List<Object[]> userSignupData = new ArrayList<>();
        for (Map<String, Object> stat : signupStats) {
            String studentId = (String) stat.get("student_id");
            User user = userService.getUserByStudentId(studentId);
            String userName = user != null ? user.getName() : "未知用户(" + studentId + ")";
            Long signupCount = (Long) stat.get("signup_count");
            userSignupData.add(new Object[]{userName, signupCount});
        }

        // 2. 获取活动类型数据（右侧饼图）
        List<Map<String, Object>> categoryCounts = activityService.getActivityCountByCategory();
        List<Object[]> activityCategoryData = new ArrayList<>();

        // 使用 LinkedHashMap 保持顺序
        Map<String, Integer> categoryMap = new LinkedHashMap<>();
        categoryMap.put("Sports", 0);
        categoryMap.put("Values", 0);
        categoryMap.put("Academic", 0);
        categoryMap.put("Arts", 0);
        categoryMap.put("Volunteering", 0);

        // 填充实际数据
        for (Map<String, Object> item : categoryCounts) {
            String category = (String) item.get("category");
            Long count = (Long) item.get("count");
            categoryMap.put(category, count.intValue());
        }

        // 转换为数组格式
        for (Map.Entry<String, Integer> entry : categoryMap.entrySet()) {
            activityCategoryData.add(new Object[]{entry.getKey(), entry.getValue()});
        }

        // 3. 传递数据
        model.addAttribute("userSignupData", userSignupData);        // 左侧气泡图：学生报名次数
        model.addAttribute("activityCategoryData", activityCategoryData); // 右侧饼图：活动类型分布

        return "charts";
    }


}

    //展示用户个人信息的列表





