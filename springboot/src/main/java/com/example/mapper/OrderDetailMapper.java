package com.example.mapper;

import com.example.entity.OrderDetail;
import com.example.entity.OrderDetail;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作ordersDetail相关数据接口
*/
public interface OrderDetailMapper {

    /**
      * 新增
    */
    int insert(OrderDetail ordersDetail);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(OrderDetail ordersDetail);

    /**
      * 根据ID查询
    */
    OrderDetail selectById(Integer id);

    /**
      * 查询所有
    */
    List<OrderDetail> selectAll(OrderDetail ordersDetail);

    @Select("select * from `ordersDetail` where name = #{name}")
    OrderDetail selectByName(String name);

    @Delete("delete from `order_detail` where order_id = #{orderId}")
    void deleteByOrderId(Integer orderId);
}