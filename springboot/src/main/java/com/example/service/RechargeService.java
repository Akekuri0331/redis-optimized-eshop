package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Recharge;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.RechargeMapper;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.cache.annotation.Caching;   // 👈 引入多重缓存操作的注解
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RechargeService {

    @Resource
    private RechargeMapper rechargeMapper;
    @Resource
    UserMapper userMapper;

    /**
     * 新增
     * @Caching：充值不仅新增了充值记录，还修改了 User 表里的用户余额。
     * 所以这里使用复合注解，同时清空 rechargeCache（充值记录缓存）和 userCache（用户信息缓存）！
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "rechargeCache", allEntries = true),
            @CacheEvict(value = "userCache", allEntries = true)
    })
    public void add(Recharge recharge) {
        Integer userId = recharge.getUserId();
        User user = userMapper.selectById(userId);
        user.setAccount(user.getAccount().add(recharge.getMoney()));
        userMapper.updateById(user);
        recharge.setTime(DateUtil.now());
        rechargeMapper.insert(recharge);
    }

    /**
     * 删除
     * @CacheEvict：删除充值记录后，清空现有的充值缓存
     */
    @CacheEvict(value = "rechargeCache", allEntries = true)
    public void deleteById(Integer id) {
        rechargeMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改充值记录后，清空现有的充值缓存
     */
    @CacheEvict(value = "rechargeCache", allEntries = true)
    public void updateById(Recharge recharge) {
        rechargeMapper.updateById(recharge);
    }

    /**
     * 根据ID查询
     */
    public Recharge selectById(Integer id) {
        return rechargeMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Recharge> selectAll(Recharge recharge) {
        return rechargeMapper.selectAll(recharge);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。因为充值记录通常和特定用户绑定，所以 key 里拼接了 userId，防止不同用户数据串库。
     */
    @Cacheable(value = "rechargeCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#recharge.userId != null ? #recharge.userId : 'all')")
    public PageInfo<Recharge> selectPage(Recharge recharge, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【充值记录】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Recharge> list = rechargeMapper.selectAll(recharge);
        return PageInfo.of(list);
    }

}