package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Category;
import com.example.exception.CustomException;
import com.example.mapper.CategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    @Resource
    private CategoryMapper categoryMapper;

    /**
     * 新增
     * @CacheEvict：新增分类后，清空分类缓存
     */
    @CacheEvict(value = "categoryCache", allEntries = true)
    public void add(Category category) {
        Category dbCategory = categoryMapper.selectByName(category.getName());
        if (ObjectUtil.isNotNull(dbCategory)) {
            throw new CustomException("分类已存在");
        }
        categoryMapper.insert(category);
    }

    /**
     * 删除
     * @CacheEvict：删除分类后，清空分类缓存
     */
    @CacheEvict(value = "categoryCache", allEntries = true)
    public void deleteById(Integer id) {
        categoryMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改分类后，清空分类缓存
     */
    @CacheEvict(value = "categoryCache", allEntries = true)
    public void updateById(Category category) {
        categoryMapper.updateById(category);
    }

    /**
     * 根据ID查询
     */
    public Category selectById(Integer id) {
        return categoryMapper.selectById(id);
    }

    /**
     * 查询所有 (下拉框经常用到，强烈建议加缓存)
     * @Cacheable：将全部查询结果存入缓存
     */
    @Cacheable(value = "categoryCache", key = "'all_' + (#category.name != null ? #category.name : 'all')")
    public List<Category> selectAll(Category category) {
        System.out.println("====== 正在从 MySQL 数据库查询【所有分类(不分页)】数据 ======");
        return categoryMapper.selectAll(category);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。key 拼接了分类名称查询条件
     */
    @Cacheable(value = "categoryCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#category.name != null ? #category.name : 'all')")
    public PageInfo<Category> selectPage(Category category, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【分类分页】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.selectAll(category);
        return PageInfo.of(list);
    }

}