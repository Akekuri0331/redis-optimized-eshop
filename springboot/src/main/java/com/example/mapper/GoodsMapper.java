package com.example.mapper;

import com.example.entity.Goods;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 操作goods相关数据接口
*/
public interface GoodsMapper {

    /**
      * 新增
    */
    int insert(Goods goods);

    /**
      * 删除
    */
    int deleteById(Integer id);

    /**
      * 修改
    */
    int updateById(Goods goods);

    /**
      * 根据ID查询
    */
    Goods selectById(Integer id);

    /**
      * 查询所有
    */
    List<Goods> selectAll(Goods goods);

    @Select("select * from `goods` where name = #{name}")
    Goods selectByName(String name);

    @Update("update goods set store = store - #{num}, sale_count = sale_count + #{num} where id = #{goodsId} and store >= #{num}")
    int reduceStore(@Param("goodsId") Integer goodsId, @Param("num") Integer num);
}