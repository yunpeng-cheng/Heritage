package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.utils.ValidationUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 业务层方法
 */
@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    public void add(User user) {
        // 验证参数
        if (ObjectUtil.isNull(user)) {
            throw new CustomException(ResultCodeEnum.PARAM_ERROR);
        }
        if (ObjectUtil.isEmpty(user.getUsername())) {
            throw new CustomException(ResultCodeEnum.PARAM_LOST_ERROR);
        }
        if (ObjectUtil.isEmpty(user.getPassword())) {
            user.setPassword(Constants.USER_DEFAULT_PASSWORD);
        }
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUsername());
        }
        
        // 验证用户名格式
        if (!ValidationUtil.validateUsername(user.getUsername())) {
            throw new CustomException("400", "用户名格式错误，4-20位字母、数字、下划线，不能以数字开头");
        }
        
        // 验证密码格式
        if (!ValidationUtil.validatePassword(user.getPassword())) {
            throw new CustomException("400", "密码格式错误，8-16位，包含字母和数字");
        }
        
        // 验证姓名格式
        if (!ValidationUtil.validateName(user.getName())) {
            throw new CustomException("400", "姓名格式错误，2-20位中文、英文或数字");
        }
        
        // 检查用户是否存在
        User dbuser = userMapper.selectByUsername(user.getUsername());
        if (ObjectUtil.isNotNull(dbuser)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        
        user.setRole(RoleEnum.USER.name());
        userMapper.insert(user);
    }

    public void updateById(User user) {
        userMapper.updateById(user);
    }

    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            userMapper.deleteById(id);
        }
    }

    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    public PageInfo<User> selectPage(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectAll(user);
        return PageInfo.of(list);
    }

}
