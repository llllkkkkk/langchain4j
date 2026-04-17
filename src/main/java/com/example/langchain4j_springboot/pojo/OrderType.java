package com.example.langchain4j_springboot.pojo;

public enum OrderType {
    // 定义枚举常量：代码值、描述文本
    WAIT_PAY(1, "待支付"),
    PAID(2, "已支付"),
    CANCEL(3, "已取消");
    private final int code;
    private final String text;

    OrderType(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public int getCode() {
        return code;
    }

    public String getText() {
        return text;
    }

    public static OrderType getByCode(int code) {
        for (OrderType e : values()) {
            if (e.code == code) return e;
        }
        return null;
    }
}
