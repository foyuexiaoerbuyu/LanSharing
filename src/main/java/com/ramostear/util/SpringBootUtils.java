package com.ramostear.util;//package com.utils;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

public class SpringBootUtils {

    /**
     * 控制台打印浏览器访问地址
     */
    public static void printServiceUrl(ConfigurableApplicationContext application) {
        System.out.println(
                "  ____  __  __    ___    ___     __    ____    ____  \n" +
                        " /',__\\/\\ \\/\\ \\  /'___\\ /'___\\ /'__`\\ /',__\\  /',__\\ \n" +
                        "/\\__, `\\ \\ \\_\\ \\/\\ \\__//\\ \\__//\\  __//\\__, `\\/\\__, `\\\n" +
                        "\\/\\____/\\ \\____/\\ \\____\\ \\____\\ \\____\\/\\____/\\/\\____/\n" +
                        " \\/___/  \\/___/  \\/____/\\/____/\\/____/\\/___/  \\/___/ \n");
        Environment env = application.getEnvironment();
        String ip = null;
        try {
            ip = InetAddress.getLocalHost().getHostAddress();
            String port = env.getProperty("server.port");
            String path = env.getProperty("server.servlet.context-path");
            if (StringUtils.isEmpty(path)) {
                path = "";
            }
            System.out.println("\n----------------------------------------------------------\n\t" +
                    "Application  is running! Access URLs:\n\t" +
                    "Local访问网址: \t\thttp://localhost:" + port + path + "\n\t" +
                    "External访问网址: \thttp://" + ip + ":" + port + path + "\n\t" +
                    "----------------------------------------------------------");
            String jvmName = ManagementFactory.getRuntimeMXBean().getName();
            System.out.println("当前项目进程号：" + jvmName.split("@")[0]);
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
    }

    /**
     * 停止服务
     */
    public static void shutdown(ConfigurableApplicationContext application) {
        SpringApplication.exit(application, () -> 0);
    }

    /**
     * 打开浏览器
     */
    public static void open(String url) throws RuntimeException {
//        try {
//            Desktop desktop = Desktop.getDesktop();
//            if (Desktop.isDesktopSupported() && desktop.isSupported(Desktop.Action.BROWSE))
//                desktop.browse(new URI(url));
//        } catch (Exception e) {
//            e.printStackTrace();
        try {
            Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
        } catch (Exception ioException) {
            ioException.printStackTrace();
            try {
                Runtime.getRuntime().exec("cmd /c start " + url);
            } catch (Exception ex) {
                ex.printStackTrace();
                throw new RuntimeException("打开浏览器失败");
            }
        }
//        }
    }

    /**
     * @param browsePath "C:\\Program Files\\Mozilla Firefox\\firefox.exe"
     */
    public static void openUrl(String browsePath, String url) {
        String firefox = "C:\\Program Files\\Mozilla Firefox\\firefox.exe";
        Map<String, String> map = System.getenv();
        for (String s : map.keySet()) {
            String value = map.get(s);
            if (value.contains("firefox.exe")) {
                firefox = value;
                break;
            }
        }
        try {
            Runtime.getRuntime().exec(new String[]{firefox, url});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @return 本机ip
     * @Autowired private HttpServletRequest request;
     * 建议使用 String finalIp = "http://" + request.getServerName() + ":" + request.getServerPort() + imgBedPrefix;
     */
    @Deprecated
    public static String getIP() {

        try {
            return InetAddress.getLocalHost().getHostAddress();
//            Runtime.getRuntime().exec("cmd   /c   start   http://" + hostAddress + ":8088/files");//可以指定自己的路径
        } catch (Exception ex) {
            ex.printStackTrace();
            return "127.0.0.1";
        }
    }


    public static boolean isBrowserRequest(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        // 根据 User-Agent 头部信息来判断是否为浏览器请求
        return userAgent != null && userAgent.toLowerCase().contains("mozilla") && userAgent.toLowerCase().contains("gecko");
    }
}
