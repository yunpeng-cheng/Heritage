package com.example.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import com.example.entity.*;
import com.example.common.Result;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.service.*;
import com.example.utils.PhoneAuthUtil;
import com.example.utils.TokenUtils;
import com.example.utils.ValidationUtil;
import cn.hutool.core.util.ObjectUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
public class WebController {

    @Resource
    private AdminService adminService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private HeritageService heritageService;
    @Resource
    private UserService userService;
    @Resource
    private ActivityService activityService;
    @Resource
    private EnrollService enrollService;
    @Resource
    private CategoryService categoryService;

    /**
     * 默认请求接口
     */
    @GetMapping("/")
    public Result hello() {
        return Result.success();
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        // 验证密码格式
        if (!ValidationUtil.validatePassword(account.getPassword())) {
            throw new CustomException(ResultCodeEnum.PASSWORD_ERROR);
        }
        Account loginAccount = null;
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            loginAccount = adminService.login(account);
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            User dbuser = userMapper.selectByUsername(account.getUsername());
            if (ObjectUtil.isNull(dbuser)) {
                throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
            }
            if (!dbuser.getPassword().equals(account.getPassword())) {
                throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
            }
            // 生成token
            String token = TokenUtils.createToken(dbuser.getId() + "-" + dbuser.getRole(), dbuser.getPassword());
            dbuser.setToken(token);
            loginAccount = dbuser;
        }
        return Result.success(loginAccount);
    }

    /**
     * 注册（手机号短信验证）
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user, @RequestParam String code) {

        // 验证密码格式
        if (!ValidationUtil.validatePassword(user.getPassword())) {
            throw new CustomException(ResultCodeEnum.PASSWORD_ERROR);
        }

        // 验证姓名格式
        if (!ValidationUtil.validateName(user.getName())) {
            throw new CustomException("400", "姓名格式错误，2-20位中文、英文或数字");
        }

        // 使用模拟短信验证服务验证验证码
        boolean verifyResult = PhoneAuthUtil.verifyCode(user.getPhone(), code);
        if (!verifyResult) {
            throw new CustomException("500", "验证码错误");
        }

        // 检查用户是否存在
        User dbuser = userMapper.selectByPhone(user.getPhone());
        if (ObjectUtil.isNotNull(dbuser)) {
            throw new CustomException("400", "手机号码已注册");
        }

        // 设置用户名和角色
        user.setUsername(user.getPhone());
        user.setRole(RoleEnum.USER.name());
        userMapper.insert(user);
        return Result.success(user);
    }

    /**
     * 发送验证码公共方法
     */
    private void sendVerifyCode(String phone) {
        // 验证手机号码格式
        if (!ValidationUtil.validatePhone(phone)) {
            throw new CustomException("400", "手机号码格式不正确");
        }

        // 使用模拟短信验证服务发送验证码
        PhoneAuthUtil.sendVerifyCode(phone);
        System.out.println("验证码已发送到手机：" + phone);
    }

    /**
     * 发送手机验证码（注册用）
     */
    @PostMapping("/sendCode")
    public Result sendRegisterCode(@RequestParam String phone) {
        sendVerifyCode(phone);
        return Result.success();
    }

    /**
     * 修改密码（旧密码验证）
     */
    @PutMapping("/updatePassword")
    public Result updatePassword(@RequestBody Account account) {
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            adminService.updatePassword(account);
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            User dbuser = userMapper.selectByUsername(account.getUsername());
            if (ObjectUtil.isNull(dbuser)) {
                throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
            }
            if (!account.getPassword().equals(dbuser.getPassword())) {
                throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
            }
            dbuser.setPassword(account.getNewPassword());
            userMapper.updateById(dbuser);
        }
        return Result.success();
    }

    /**
     * 修改密码（手机号验证码验证）
     */
    @PutMapping("/resetPassword")
    public Result resetPassword(@RequestParam String phone, @RequestParam String code,
            @RequestParam String newPassword) {
        // 验证密码格式
        if (!ValidationUtil.validatePassword(newPassword)) {
            throw new CustomException("400", "新密码格式错误，8-16位，包含字母和数字");
        }

        // 使用模拟短信验证服务验证验证码
        boolean verifyResult = PhoneAuthUtil.verifyCode(phone, code);
        if (!verifyResult) {
            throw new CustomException("500", "验证码错误");
        }

        // 检查用户是否存在
        User dbuser = userMapper.selectByPhone(phone);
        if (ObjectUtil.isNull(dbuser)) {
            throw new CustomException("400", "手机号码未注册");
        }

        // 更新密码
        dbuser.setPassword(newPassword);
        userMapper.updateById(dbuser);
        return Result.success();
    }

    @GetMapping("/dataCount")
    public Result dataCount() {
        List<Heritage> heritageList = heritageService.selectAll(null);
        List<User> userList = userService.selectAll(null);
        List<Activity> activityList = activityService.selectAll(null);
        long count = enrollService.selectAll(null).stream().filter(e -> e.getStatus().equals("审核通过")).count();

        Dict dict = Dict.create()
                .set("heritage", heritageList.size())
                .set("user", userList.size())
                .set("activity", activityList.size())
                .set("enroll", count);
        return Result.success(dict);
    }

    @GetMapping("/selectLine")
    public Result selectLine() {
        Date date = new Date();
        // 获取7天之前的日期
        DateTime start = DateUtil.offsetDay(date, -7);
        // ["2025-10-18", "2025-10-19", ... , "2025-10-22"]
        List<String> dateList = DateUtil.rangeToList(start, date, DateField.DAY_OF_YEAR).stream()
                .map(DateUtil::formatDate).sorted()
                .map(d -> d = d.substring(5)).toList();
        // ["10-18", "10-19", ... , "10-22"]
        List<Long> countList = new ArrayList<>();
        List<Enroll> enrollList = enrollService.selectAll(null).stream()
                .filter(e -> e.getStatus().equals("审核通过") || e.getStatus().equals("待审核")).toList();
        for (String day : dateList) {
            long count = enrollList.stream().filter(e -> {
                // 将LocalDateTime转换为字符串，格式为MM-dd
                String timeStr = DateUtil.format(e.getTime(), "MM-dd");
                return timeStr.contains(day);
            }).count();
            countList.add(count);
        }
        Dict dict = Dict.create().set("date", dateList).set("count", countList);
        return Result.success(dict);
    }

    @GetMapping("/selectPie")
    public Result selectPie() {
        List<Category> categoryList = categoryService.selectAll(null);
        List<Heritage> heritageList = heritageService.selectAll(null);
        List<Dict> dictList = new ArrayList<>();
        for (Category category : categoryList) {
            long count = heritageList.stream().filter(h -> h.getCategoryId().equals(category.getId())).count();
            Dict dict = Dict.create().set("name", category.getName()).set("value", count);
            dictList.add(dict);
        }
        return Result.success(dictList);
    }

}
