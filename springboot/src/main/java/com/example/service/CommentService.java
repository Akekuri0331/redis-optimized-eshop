package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Comment;
import com.example.exception.CustomException;
import com.example.mapper.CommentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Select;
import org.springframework.cache.annotation.CacheEvict;  // 👈 引入清除缓存的注解
import org.springframework.cache.annotation.Cacheable; // 👈 引入添加缓存的注解
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Resource
    private CommentMapper commentMapper;

    /**
     * 新增
     * @CacheEvict：有人发表了新评论，立刻清空评论缓存，保证大家能看到最新评论
     */
    @CacheEvict(value = "commentCache", allEntries = true)
    public void add(Comment comment) {
        comment.setTime(DateUtil.now());
        commentMapper.insert(comment);
    }

    /**
     * 删除
     * @CacheEvict：删除了违规评论，清空缓存
     */
    @CacheEvict(value = "commentCache", allEntries = true)
    public void deleteById(Integer id) {
        commentMapper.deleteById(id);
    }

    /**
     * 修改
     * @CacheEvict：修改了评论内容（或审核状态），清空缓存
     */
    @CacheEvict(value = "commentCache", allEntries = true)
    public void updateById(Comment comment) {
        commentMapper.updateById(comment);
    }

    /**
     * 根据ID查询
     */
    public Comment selectById(Integer id) {
        return commentMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Comment> selectAll(Comment comment) {
        return commentMapper.selectAll(comment);
    }

    /**
     * 分页查询
     * @Cacheable：加入缓存。
     * 这里的 key 假设你的 Comment 实体类里有 goodsId(关联的商品) 和 userId(评论人)，
     * 这样可以防止张三和李四看到一样的评论，或者不同商品下出现一样的评论。
     * (如果你的实体类没有这两个字段，可以把括号里带 ? 的那段三目运算删掉)
     */
    @Cacheable(value = "commentCache", key = "'page_' + #pageNum + '_' + #pageSize + '_' + (#comment.goodsId != null ? #comment.goodsId : 'all') + '_' + (#comment.userId != null ? #comment.userId : 'all')")
    public PageInfo<Comment> selectPage(Comment comment, Integer pageNum, Integer pageSize) {
        System.out.println("====== 正在从 MySQL 数据库查询【评论】数据 ======");
        PageHelper.startPage(pageNum, pageSize);
        List<Comment> list = commentMapper.selectAll(comment);
        return PageInfo.of(list);
    }

}