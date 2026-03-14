package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.cache.annotation.Caching;   // 👈 引入多重缓存操作的注解
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 业务处理
 **/
@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    GoodsMapper goodsMapper;
    @Resource
    UserMapper userMapper;
    @Resource
    OrderDetailMapper orderDetailMapper;
    @Resource
    CartMapper cartMapper;

    /**
     * 购物车批量和单个商品 通用的下单接口
     * @Caching：因为下单不仅生成了订单，还扣减了库存、清空了购物车。
     * 所以这里我们用 @Caching 组合多个 @CacheEvict，同时清空这三个模块的旧缓存！(高级操作)
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "ordersCache", allEntries = true),
            @CacheEvict(value = "goodsCache", allEntries = true),
            @CacheEvict(value = "cartCache", allEntries = true)
    })
    public void add(Orders orders) {
        orders.setStatus("待配送");
        orders.setTime(DateUtil.now());
        // 随机的订单编号  20251202
        String orderNo = DateUtil.format(new Date(), "yyyyMMdd") + System.currentTimeMillis() + RandomUtil.randomNumbers(4);
        orders.setOrderNo(orderNo);
        ordersMapper.insert(orders);
        Integer orderId = orders.getId();
        List<Cart> cartList = orders.getCartList();
        User user = userMapper.selectById(orders.getUserId());
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            Integer goodsId = cart.getGoodsId();
            Goods goods = goodsMapper.selectById(goodsId);

            // 【核心改造：使用 MySQL 乐观锁扣减库存，彻底解决超卖问题】
            // 只要返回值是 0，说明 SQL 里的 store >= num 条件没满足，直接拦截！
            int updateRows = goodsMapper.reduceStore(goodsId, cart.getNum());
            if (updateRows == 0) {
                throw new CustomException(goods.getName() + " 商品已经被抢光啦，库存不足！");
            }

            // 新增订单详情
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setNum(cart.getNum());
            orderDetail.setGoodsId(goodsId);
            orderDetail.setGoodsImg(goods.getImg());
            orderDetail.setGoodsName(goods.getName());
            orderDetail.setGoodsPrice(goods.getPrice());
            orderDetail.setOrderId(orderId);
            orderDetailMapper.insert(orderDetail);

            // 删除下单的商品所对应的购物车记录
            if (cart.getId() != null) {
                cartMapper.deleteById(cart.getId());
            }

            totalPrice = totalPrice.add(goods.getPrice().multiply(BigDecimal.valueOf(cart.getNum())));
        }
        if (user.getAccount().compareTo(totalPrice) < 0) {  // 用户的余额小于订单的总价格
            throw new CustomException("对不起，您的账户余额不足，请充值！");
        }
        user.setAccount(user.getAccount().subtract(totalPrice));
        userMapper.updateById(user);  // 更新余额
        orders.setTotal(totalPrice);
        ordersMapper.updateById(orders);  // 更新订单总额
    }

    /**
     * 删除
     */
    @Transactional
    @CacheEvict(value = "ordersCache", allEntries = true)
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
        orderDetailMapper.deleteByOrderId(id);
    }

    /**
     * 修改
     * 同理，取消订单会把商品库存加回去，所以不仅要清空订单缓存，也要清空商品缓存。
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "ordersCache", allEntries = true),
            @CacheEvict(value = "goodsCache", allEntries = true)
    })
    public void updateById(Orders orders) {
        if ("已取消".equals(orders.getStatus())) {
            Integer userId = orders.getUserId();
            User user = userMapper.selectById(userId);
            user.setAccount(user.getAccount().add(orders.getTotal()));
            userMapper.updateById(user);
            // 商品库存 加回去   商品的销量 减去
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orders.getId());
            List<OrderDetail> orderDetailList = orderDetailMapper.selectAll(orderDetail);
            for (OrderDetail detail : orderDetailList) {
                Integer goodsId = detail.getGoodsId();
                Goods goods = goodsMapper.selectById(goodsId);
                if (goods != null) {
                    goods.setStore(goods.getStore() + detail.getNum());
                    goods.setSaleCount(goods.getSaleCount() - detail.getNum());
                    goodsMapper.updateById(goods);
                }
            }
        }
        ordersMapper.updateById(orders);
    }

    /**
     * 根据ID查询
     */
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。
     * key 中拼接了 userId(防止张三看到李四的订单)、status(按状态查)和 orderNo(按单号查)
     */
    @Cacheable(value = "ordersCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#orders.userId != null ? #orders.userId : 'all') + '_' + (#orders.status != null ? #orders.status : 'all') + '_' + (#orders.orderNo != null ? #orders.orderNo : 'all')")
    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【订单及详情】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);

        // 这一步是非常耗时的（经典的 N+1 数据库查询问题）
        // 但是有了外层的 @Cacheable，这段 for 循环以后只用执行一次！极大地提升了系统性能！
        for (Orders o : list) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(o.getId());
            List<OrderDetail> orderDetailList = orderDetailMapper.selectAll(orderDetail);
            o.setOrderDetailList(orderDetailList);
        }
        return PageInfo.of(list);
    }

}