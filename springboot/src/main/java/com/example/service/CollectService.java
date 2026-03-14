package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Collect;
import com.example.exception.CustomException;
import com.example.mapper.CollectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectService {

    @Resource
    private CollectMapper collectMapper;

    /**
     * 新增
     * @CacheEvict：新增收藏后，清空现有的收藏缓存
     */
    @CacheEvict(value = "collectCache", allEntries = true)
    public void add(Collect collect) {
        collect.setTime(DateUtil.now());
        collectMapper.insert(collect);
    }

    /**
     * 删除
     * @CacheEvict：取消/删除收藏后，清空现有的收藏缓存
     */
    @CacheEvict(value = "collectCache", allEntries = true)
    public void deleteById(Integer id) {
        collectMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改收藏记录后，清空现有的收藏缓存
     */
    @CacheEvict(value = "collectCache", allEntries = true)
    public void updateById(Collect collect) {
        collectMapper.updateById(collect);
    }

    /**
     * 根据ID查询
     */
    public Collect selectById(Integer id) {
        return collectMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Collect> selectAll(Collect collect) {
        return collectMapper.selectAll(collect);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。注意这里的 key 拼接了 userId（如果有的话），防止不同用户的收藏夹串库！
     * 如果你的 Collect 实体类里没有 userId 这个字段，请把 `#collect.userId` 相关的拼接删掉。
     */
    @Cacheable(value = "collectCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#collect.userId != null ? #collect.userId : 'all')")
    public PageInfo<Collect> selectPage(Collect collect, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【收藏夹】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Collect> list = collectMapper.selectAll(collect);
        return PageInfo.of(list);
    }

}