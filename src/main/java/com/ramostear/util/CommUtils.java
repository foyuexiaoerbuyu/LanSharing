package com.ramostear.util;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 操作消息提醒
 *
 * @author ruoyi
 */
public class CommUtils {
    public static String getPublicIp() {
        String ip = "";
//        OkHttpClient okHttpClient = new OkHttpClient();
//        Request request = new Request.Builder()
//                .url("https://ipinfo.io/ip")
//                .build();
//        try {
//            Response response = okHttpClient.newCall(request).execute();
//            if (response.isSuccessful()) {
//                if (response.body() != null) {
//                    String requestBody = response.body().string();
//                    Log.i("MainActivity", "requestBody length is " + requestBody.length());
//                    ip = requestBody;
//                    return ip;
//                }
//            }
//        } catch (Exception e) {
//            Log.e("MainActivity", "ipAddress is null exception is " + e);
//        }
        try {
            // 创建URL对象
            URL url = new URL("https://ipinfo.io/ip");
            // 打开连接
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置请求方法为GET（这是默认的，但明确设置更好）
            connection.setRequestMethod("GET");
            // 设置一些请求头，可选，但对于一些服务端可能需要合理设置
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            // 获取响应状态码
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                // 读取响应内容
                BufferedReader in = new BufferedReader(new InputStreamReader(
                        connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                // 输出返回的字符串（这里就是IP地址相关内容）
                System.out.println(ip = response.toString());
            } else {
                System.out.println("请求失败，状态码: " + responseCode);
            }
            // 关闭连接
            connection.disconnect();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return ip;
    }
}
