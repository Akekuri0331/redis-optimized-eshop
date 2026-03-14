package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务处理
 **/
@Service
public class AdminService {

    @Resource
    private AdminMapper adminMapper;

    /**
     * 新增
     * @CacheEvict：新增管理员后，清空现有的管理员缓存
     */
    @CacheEvict(value = "adminCache", allEntries = true)
    public void add(Admin admin) {
        Admin dbAdmin = adminMapper.selectByUsername(admin.getUsername());
        if (ObjectUtil.isNotNull(dbAdmin)) {
            throw new CustomException("用户已存在");
        }
        if (ObjectUtil.isEmpty(admin.getPassword())) {
            admin.setPassword("admin");
        }
        if (ObjectUtil.isEmpty(admin.getName())) {
            admin.setName(admin.getUsername());
        }
        admin.setRole("管理员");
        adminMapper.insert(admin);
    }

    /**
     * 删除
     * @CacheEvict：删除管理员后，清空现有的管理员缓存
     */
    @CacheEvict(value = "adminCache", allEntries = true)
    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改管理员信息后，清空现有的管理员缓存
     */
    @CacheEvict(value = "adminCache", allEntries = true)
    public void updateById(Admin admin) {
        adminMapper.updateById(admin);
    }

    /**
     * 根据ID查询
     */
    public Admin selectById(Integer id) {
        return adminMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Admin> selectAll(Admin admin) {
        return adminMapper.selectAll(admin);
    }

    /**
     * 分页查询
     * @Cacheable：第一次查 MySQL 并存入 Redis；之后从 Redis 秒取。
     * 这里的 key 拼接了 username 和 name，确保按条件搜索时也能精准命中缓存
     */
    @Cacheable(value = "adminCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#admin.username != null ? #admin.username : 'all') + '_' + (#admin.name != null ? #admin.name : 'all')")
    public PageInfo<Admin> selectPage(Admin admin, Integer pageNum, Integer pageSize) {
        // 只有没命中缓存、走数据库查询时，才会在控制台打印这句话
        System.out.println("====== 正在从 MySQL 数据库查询【管理员】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    /**
     * 登录
     * 注意：登录接口涉及身份强校验，通常不加缓存，保持每次都去数据库查最准确的密码状态
     */
    public Account login(Account account) {
        // 根据用户名查询管理员表
        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());

        // 如果管理员表里没有这个人，直接返回 null，让 Controller 去查普通用户表
        if (ObjectUtil.isNull(dbAdmin)) {
            return null;
        }

        // 如果找到了人，但密码不对，这说明身份确认了但是凭据不对，抛出错误
        if (!account.getPassword().equals(dbAdmin.getPassword())) {
            throw new CustomException("账号或密码错误");
        }
        return dbAdmin;
    }

    /**
     * 修改密码
     * @CacheEvict：修改密码后，必须清空缓存，否则其他用到缓存的地方可能会出安全问题
     */
    @CacheEvict(value = "adminCache", allEntries = true)
    public void updatePassword(Account account) {
        Admin dbAdmin = adminMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbAdmin)) {
            throw new CustomException("用户不存在");
        }
        if (!account.getPassword().equals(dbAdmin.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbAdmin.setPassword(account.getNewPassword());
        adminMapper.updateById(dbAdmin);
    }

}