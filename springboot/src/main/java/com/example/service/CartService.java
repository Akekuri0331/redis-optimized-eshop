package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Cart;
import com.example.exception.CustomException;
import com.example.mapper.CartMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    @Resource
    private CartMapper cartMapper;

    /**
     * 新增
     * @CacheEvict：新增购物车记录或修改数量后，清空购物车缓存
     */
    @CacheEvict(value = "cartCache", allEntries = true)
    public void add(Cart cart) {
        Cart dbCart = cartMapper.selectByGoodsIdAndUserId(cart.getGoodsId(), cart.getUserId());
        if (dbCart != null) {
            dbCart.setNum(dbCart.getNum() + cart.getNum());
            cartMapper.updateById(dbCart);
        } else {
            cartMapper.insert(cart);
        }
    }

    /**
     * 删除
     * @CacheEvict：删除购物车记录后，清空购物车缓存
     */
    @CacheEvict(value = "cartCache", allEntries = true)
    public void deleteById(Integer id) {
        cartMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改购物车记录后，清空购物车缓存
     */
    @CacheEvict(value = "cartCache", allEntries = true)
    public void updateById(Cart cart) {
        cartMapper.updateById(cart);
    }

    /**
     * 根据ID查询
     */
    public Cart selectById(Integer id) {
        return cartMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Cart> selectAll(Cart cart) {
        return cartMapper.selectAll(cart);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。注意这里的 key 拼接了 userId，防止不同用户的购物车数据串库！
     */
    @Cacheable(value = "cartCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#cart.userId != null ? #cart.userId : 'all')")
    public PageInfo<Cart> selectPage(Cart cart, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【购物车】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Cart> list = cartMapper.selectAll(cart);
        return PageInfo.of(list);
    }

}