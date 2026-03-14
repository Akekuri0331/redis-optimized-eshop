package com.example.entity;

import java.io.Serializable;

public class Category implements Serializable {

    /**主键ID */
    private Integer id;
    /**名称 */
    private String name;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
