package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 查询所有用户
     * @Cacheable：加入缓存。key 拼接了用户的姓名查询条件
     */
    @Cacheable(value = "userCache", key = "'all_' + (#name != null ? #name : 'all')")
    public List<User> selectByAll(String name) {
        System.out.println("====== 正在从 MySQL 数据库查询【所有普通用户】数据 ======");
        return userMapper.selectAll(name);
    }

    /**
     * 分页查询用户
     * @Cacheable：加入缓存。
     */
    @Cacheable(value = "userCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#name != null ? #name : 'all')")
    public PageInfo<User> selectPage(Integer pageNum, Integer pageSize, String name){
        System.out.println("====== 正在从 MySQL 数据库查询【普通用户分页】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectAll(name);
        return PageInfo.of(list);
    }

    /**
     * 删除用户
     * @CacheEvict：删除用户后，清空用户缓存
     */
    @CacheEvict(value = "userCache", allEntries = true)
    public void deleById(Integer id) {
        userMapper.deleteById(id);
    }

    /**
     * 新增用户
     * @CacheEvict：新增用户后，清空用户缓存
     */
    @CacheEvict(value = "userCache", allEntries = true)
    public void add(User user) {
        String username = user.getUsername();
        User dbUser = userMapper.selectByUsername(username);
        if (dbUser != null) {
            throw new CustomException("新增失败！账号重复");
        }
        if (StrUtil.isBlank(user.getPassword())){
            user.setPassword("123");
        }
        if (StrUtil.isBlank(user.getName())){
            user.setName(user.getUsername());
        }
        user.setRole("普通用户");
        user.setAccount(BigDecimal.ZERO);
        userMapper.insert(user);
    }

    /**
     * 修改用户信息
     * @CacheEvict：修改用户信息后，清空用户缓存
     */
    @CacheEvict(value = "userCache", allEntries = true)
    public void update(User user) {
        userMapper.updateById(user);
    }

    /**
     * 登录
     * 安全相关接口：登录校验身份密码，不能走缓存，直接查数据库
     */
    public Account login(Account account) {
        // 根据用户名查询普通用户表
        User dbUser = userMapper.selectByUsername(account.getUsername());

        // 如果用户表里也没有，返回 null
        if (ObjectUtil.isNull(dbUser)) {
            return null;
        }

        // 如果找到了人但密码不对，抛出错误
        if (!account.getPassword().equals(dbUser.getPassword())){
            throw new CustomException("账号或密码错误");
        }
        return dbUser;
    }

    /**
     * 根据ID查询
     */
    public User selectById(Integer id) {
        return  userMapper.selectById(id);
    }

    /**
     * 修改密码
     * @CacheEvict：密码修改属于核心数据变更，必须作废全部用户缓存保证一致性
     */
    @CacheEvict(value = "userCache", allEntries = true)
    public void updatePassword(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw  new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbUser.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbUser.setPassword(account.getNewPassword());
        userMapper.updateById(dbUser);
    }
}