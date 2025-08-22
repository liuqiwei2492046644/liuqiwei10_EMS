package com.lqw.demo_2.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lqw.demo_2.entity.User;
import com.lqw.demo_2.mapper.UserMapper;
import com.lqw.demo_2.util.JwtUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.regex.Pattern;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    public String login(String username, String password) {
        String md5Password = DigestUtils.md5Hex(password);

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username)
                .eq("password", md5Password);

        User user = userMapper.selectOne(queryWrapper);

        if (user != null) {
            // 使用JWT生成token
            return jwtUtil.generateToken(user.getId(), user.getUsername());
        }
        return null;
    }

    public User checkToken(String token) {
        if (token == null || !jwtUtil.validateToken(token) || jwtUtil.isTokenExpired(token)) {
            return null;
        }

        // 从token中解析用户信息
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);

        // 根据用户ID查询用户信息
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }


    public void logout(String token) {
        // JWT是无状态的，不需要做任何事情
        // 如果需要实现黑名单机制，可以将token加入Redis黑名单
    }

    public boolean register(String username, String password, String email) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User existingUser = userMapper.selectOne(queryWrapper);

        if (existingUser != null) {
            return false;
        }

        String md5Password = DigestUtils.md5Hex(password);
        User user = new User(username, md5Password, email);

        return userMapper.insert(user) > 0;
    }

    public boolean isEmailValid(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    public Page<User> getUserList(int page, int size, String username) {
        Page<User> userPage = new Page<>(page, size);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(userPage, queryWrapper);
    }
    public boolean deleteUser(Long id) {
        return userMapper.deleteById(id) > 0;
    }
}
