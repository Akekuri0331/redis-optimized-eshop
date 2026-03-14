package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Carousel;
import com.example.exception.CustomException;
import com.example.mapper.CarouselMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarouselService {

    @Resource
    private CarouselMapper carouselMapper;

    /**
     * 新增
     * @CacheEvict：新增轮播图后，清空现有的缓存
     */
    @CacheEvict(value = "carouselCache", allEntries = true)
    public void add(Carousel carousel) {
        carouselMapper.insert(carousel);
    }

    /**
     * 删除
     * @CacheEvict：删除轮播图后，清空现有的缓存
     */
    @CacheEvict(value = "carouselCache", allEntries = true)
    public void deleteById(Integer id) {
        carouselMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改轮播图后，清空现有的缓存
     */
    @CacheEvict(value = "carouselCache", allEntries = true)
    public void updateById(Carousel carousel) {
        carouselMapper.updateById(carousel);
    }

    /**
     * 根据ID查询
     */
    public Carousel selectById(Integer id) {
        return carouselMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Carousel> selectAll(Carousel carousel) {
        return carouselMapper.selectAll(carousel);
    }

    /**
     * 分页查询
     * @Cacheable：第一次查 MySQL 并存入 Redis；之后从 Redis 取。
     */
    @Cacheable(value = "carouselCache", key = "'page_' + #pageNum + '_' + #pageSize")
    public PageInfo<Carousel> selectPage(Carousel carousel, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【轮播图】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Carousel> list = carouselMapper.selectAll(carousel);
        return PageInfo.of(list);
    }

}