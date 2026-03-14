package com.example.mapper;

import com.example.entity.Cart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作cart相关数据接口
*/
public interface CartMapper {

    /**
      * 新增
    */
    int insert(Cart cart);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Cart cart);

    /**
      * 根据ID查询
    */
    Cart selectById(Integer id);

    /**
      * 查询所有
    */
    List<Cart> selectAll(Cart cart);

    @Select("select * from `cart` where name = #{name}")
    Cart selectByName(String name);

    @Select("select * from cart where  goods_id = #{goodsId} and user_id = #{userId}")
    Cart selectByGoodsIdAndUserId(Integer goodsId, Integer userId);

    @Delete("delete from cart where goods_id = #{goodsId}")
    void deleteByGoodsId(Integer goodsId);
}