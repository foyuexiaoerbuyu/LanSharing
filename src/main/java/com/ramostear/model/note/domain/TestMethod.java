package com.ramostear.model.note.domain;

import lombok.Data;

@Data
public class TestMethod {
    /**文件名 默认:testMethod */
    String pageNumber;
    /**第一个输入框的内容,也就是key*/
    String jsonKey;
    /**第二个输入框的内容,也就是Vale*/
    String jsonValue;
    /**0:文字 1:文件*/
    String type;

    public TestMethod() {
    }

    public TestMethod(String jsonKey, String jsonValue) {
        this.jsonKey = jsonKey;
        this.jsonValue = jsonValue;
    }
}