package com.example.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Goods;
import com.example.exception.CustomException;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入了清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入了添加缓存的注解
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class GoodsService {

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    CartMapper cartMapper;

    /**
     * 新增
     * 加上 @CacheEvict：新增商品后，清空现有的商品缓存，防止前端查不到新商品
     */
    @CacheEvict(value = "goodsCache", allEntries = true)
    public void add(Goods goods) {
        goods.setViews(0);
        goods.setSaleCount(0);
        String now = DateUtil.now();
        goods.setTime(now);
        goodsMapper.insert(goods);
    }

    /**
     * 根据ID查询
     */
    public Goods selectById(Integer id) {
        return goodsMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Goods> selectAll(Goods goods) {
        return goodsMapper.selectAll(goods);
    }

    /**
     * 分页查询 (加入 Redis 缓存的核心逻辑)
     * @Cacheable：第一次查 MySQL 并存入 Redis；之后只要参数（页码、搜索词）一样，就直接从 Redis 秒取。
     */
    @Cacheable(value = "goodsCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#goods.name != null ? #goods.name : 'all') + '_' + (#goods.categoryId != null ? #goods.categoryId : 'all')")
    public PageInfo<Goods> selectPage(Goods goods, Integer pageNum, Integer pageSize) {
        // 这行打印语句只有在 Redis 里没找到数据、去查 MySQL 时才会在控制台显示！
        System.out.println("====== 正在从 MySQL 数据库查询数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.selectAll(goods);
        return PageInfo.of(list);
    }

    /**
     * 删除
     * 加上 @CacheEvict：删除商品后，清空现有的商品缓存，防止前端还能查到死数据
     */
    @Transactional
    @CacheEvict(value = "goodsCache", allEntries = true)
    public void deleteById(Integer id) {
        goodsMapper.deleteById(id);
        // 删除购物车的对应的商品
        cartMapper.deleteByGoodsId(id);
    }

    /**
     * 修改
     * 加上 @CacheEvict：修改商品后，清空现有的商品缓存，保证前端看到的是最新价格和状态
     */
    @CacheEvict(value = "goodsCache", allEntries = true)
    public void updateById(Goods goods) {
        goodsMapper.updateById(goods);
        if (goods.getStatus().equals("下架")) {
            // 删除购物车的对应的商品
            cartMapper.deleteByGoodsId(goods.getId());
        }
    }

}