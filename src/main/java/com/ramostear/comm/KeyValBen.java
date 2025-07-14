package com.ramostear.comm;

import lombok.Data;

@Data
public class KeyValBen {
    private String key;
    private Object val;

    public KeyValBen(String key, Object val) {
        this.key = key;
        this.val = val;
    }
}
