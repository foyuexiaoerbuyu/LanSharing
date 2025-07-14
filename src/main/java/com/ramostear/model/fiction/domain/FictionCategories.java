package com.ramostear.model.fiction.domain;

import java.io.Serializable;
import lombok.Data;

/**
 * @TableName fiction_categories
 */
@Data
public class FictionCategories implements Serializable {
    private Integer id;

    private String name;

    private Integer sort;

    private static final long serialVersionUID = 1L;
}