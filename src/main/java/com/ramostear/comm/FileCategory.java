package com.ramostear.comm;

import lombok.Getter;

@Getter
public enum FileCategory {
    FICTION("小说"),
    SHARE("分享"),
    SHARE2("分2222享"),
    SHAREFILE("分享文件");

    private String name;

    FileCategory(String name) {
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
