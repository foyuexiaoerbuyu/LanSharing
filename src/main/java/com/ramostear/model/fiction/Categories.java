package com.ramostear.model.fiction;

/**
 *@说明 .
 *@作者 Mi
 *@创建日期: 2024/3/418:00
 *@版本 1.0
 **/
enum Categories {

    ONE("玄幻奇幻",0),
    TWO("都市言情",1),
    THREE("武侠仙侠",2),
    FOUR("军事历史",3),
    FIVE("网游竞技",4),
    SIX("科幻灵异 ",5),
    SEVEN("女生同人 ",6),
    EIGHT("二次元",7),
    NINE("全本小说",8);
    private String name;
    private int sort;

    Categories(String name, int sort) {
        this.name = name;
        this.sort = sort;
    }

    public String getName() {
        return name;
    }

    public int getSort() {
        return sort;
    }
}