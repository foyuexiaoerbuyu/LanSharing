package com.ramostear.application.tmp;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.Scanner;

/**
 *  ws://192.144.219.245:8885
 *
 * WebSocketClient简单版
 <dependency>
 <groupId>org.java-websocket</groupId>
 <artifactId>Java-WebSocket</artifactId>
 <version>1.5.3</version>
 </dependency>
 */
public class WebSocketClientUtils {


    private static WebSocketClientUtils instance;
    private IWebSocketCallBack iWebSocketCallBack;

    private WebSocketClientUtils() {

    }

    public static WebSocketClientUtils getInstance() {
        if (instance == null) {
            synchronized (WebSocketClientUtils.class) {
                if (instance == null) {
                    instance = new WebSocketClientUtils();
                }
            }
        }
        return instance;
    }

    public interface IWebSocketCallBack {
        /**连接成功*/
        default void onOpen(ServerHandshake handshakedata) {

        }

        ;

        /**"收到消息：" + message*/
        void onMessage(String message);

        /**连接关闭*/
        void onClose(int code, String reason, boolean remote);

        /**"连接错误：" + ex.getMessage()*/
        void onError(Exception ex);
    }

    private WebSocketClient client;

    /**
     *
     * @param serverUri "ws://192.144.219.245:8885"
     */
    public void init(String serverUri) {
        client = new WebSocketClient(URI.create(serverUri)) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
//                System.out.println("连接成功");
                if (iWebSocketCallBack != null) iWebSocketCallBack.onOpen(handshakedata);
            }

            @Override
            public void onMessage(String message) {
//                System.out.println("收到消息：" + message);
                if (iWebSocketCallBack != null) iWebSocketCallBack.onMessage(message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
//                System.out.println("连接关闭");
                if (iWebSocketCallBack != null) iWebSocketCallBack.onClose(code, reason, remote);

            }

            @Override
            public void onError(Exception ex) {
                if (iWebSocketCallBack != null) iWebSocketCallBack.onError(ex);
//                System.out.println("连接错误：" + ex.getMessage());
            }
        };
    }

    public void registCallBack(IWebSocketCallBack iWebSocketCallBack) {
        this.iWebSocketCallBack = iWebSocketCallBack;
    }

    public void unRegistCallBack() {
        iWebSocketCallBack = null;
    }

    public void sendMessage(String message) {
        if (client != null && client.isOpen()) {
            client.send(message);
        } else {
            throw new RuntimeException("WebSocket connection is not open");
        }
    }

    public void connect() {
        client.connect();
    }

    public void close() {
        client.close();
    }

    public static void main(String[] args) {
        WebSocketClientUtils.getInstance().init("192.144.219.245:8885");
        WebSocketClientUtils.getInstance().connect();
        WebSocketClientUtils.getInstance().registCallBack(new WebSocketClientUtils.IWebSocketCallBack() {

            @Override
            public void onMessage(String message) {

            }

            @Override
            public void onClose(int code, String reason, boolean remote) {

            }

            @Override
            public void onError(Exception ex) {

            }
        });
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入内容，按回车键发送。输入“退出”以结束程序。");
        while (true) {
            String input = scanner.nextLine();
            if ("退出".equals(input)) {
                System.out.println("程序已结束。");
                break;
            }
            System.out.println("您输入的内容是: " + input);
            WebSocketClientUtils.getInstance().sendMessage(input);
        }
        scanner.close();
    }
}