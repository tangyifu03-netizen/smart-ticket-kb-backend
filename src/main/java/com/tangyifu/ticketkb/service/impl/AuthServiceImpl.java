package com.tangyifu.ticketkb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.dto.CaptchaResponse;
import com.tangyifu.ticketkb.dto.LoginRequest;
import com.tangyifu.ticketkb.dto.LoginResponse;
import com.tangyifu.ticketkb.dto.RegisterRequest;
import com.tangyifu.ticketkb.entity.Role;
import com.tangyifu.ticketkb.entity.User;
import com.tangyifu.ticketkb.entity.UserRole;
import com.tangyifu.ticketkb.mapper.RoleMapper;
import com.tangyifu.ticketkb.mapper.UserMapper;
import com.tangyifu.ticketkb.mapper.UserRoleMapper;
import com.tangyifu.ticketkb.service.AuthService;
import com.tangyifu.ticketkb.util.JwtUtil;
import com.tangyifu.ticketkb.util.PasswordUtil;
import com.tangyifu.ticketkb.util.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;

    public AuthServiceImpl(UserMapper userMapper, RoleMapper roleMapper, UserRoleMapper userRoleMapper, JwtUtil jwtUtil, StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public CaptchaResponse captcha() {
        String key = UUID.randomUUID().toString();
        String code = String.valueOf(1000 + new Random().nextInt(9000));
        redisTemplate.opsForValue().set(RedisKeys.captcha(key), code, Duration.ofMinutes(3));
        return new CaptchaResponse(key, code, 180);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (StringUtils.hasText(request.captchaKey())) {
            String cached = redisTemplate.opsForValue().get(RedisKeys.captcha(request.captchaKey()));
            if (!request.captchaCode().equals(cached)) {
                throw new BusinessException("验证码错误或已过期");
            }
            redisTemplate.delete(RedisKeys.captcha(request.captchaKey()));
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
        if (user == null || !user.getPassword().equals(PasswordUtil.sha256(request.password()))) {
            throw new BusinessException("用户名或密码错误");
        }
        List<String> roles = findRoleCodes(user.getId());
        return new LoginResponse(jwtUtil.generate(user.getId(), user.getUsername(), roles), user.getId(), user.getUsername(), user.getRealName(), roles);
    }

    @Override
    public Long register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(PasswordUtil.sha256(request.password()));
        user.setRealName(request.realName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        userMapper.insert(user);

        Role userRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, "USER"));
        UserRole relation = new UserRole();
        relation.setUserId(user.getId());
        relation.setRoleId(userRole.getId());
        userRoleMapper.insert(relation);
        return user.getId();
    }

    private List<String> findRoleCodes(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId))
                .stream().map(UserRole::getRoleId).toList();
        if (roleIds.isEmpty()) {
            return List.of("USER");
        }
        return roleMapper.selectBatchIds(roleIds).stream().map(Role::getCode).toList();
    }
}
