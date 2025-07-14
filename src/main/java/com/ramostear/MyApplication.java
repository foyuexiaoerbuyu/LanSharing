package com.ramostear;

import com.ramostear.util.SpringBootUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.util.Set;

@SpringBootApplication
@MapperScan("com.ramostear.model.**.mapper")
public class MyApplication {
    private static final Logger logger = LoggerFactory.getLogger(MyApplication.class);
    private static ConfigurableApplicationContext context;

    public static void main(String[] args) {
        context = SpringApplication.run(MyApplication.class, args);
        StringBuilder sb = new StringBuilder("\n");
        String hostAddress = "127.0.0.1";
        try {
//          System.out.println("Local HostAddress: "+addr.getHostAddress()+"    = =   "+getLocalPort());
            hostAddress = InetAddress.getLocalHost().getHostAddress();
//            Runtime.getRuntime().exec("cmd   /c   start   http://" + hostAddress + ":8088/shareFile/index");//可以指定自己的路径
//            String firefox = "C:\\Program Files\\Mozilla Firefox\\firefox.exe";
//            Map<String, String> map = System.getenv();
//            for (String s : map.keySet()) {
//                String value = map.get(s);
//                if (value.contains("firefox.exe")) {
//                    System.out.println("value = " + value);
//                    firefox = value;
//                    break;
//                }
//            }
//            Runtime.getRuntime().exec(new String[] { firefox, "www.baidu.com" });
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        System.out.println("=======================================================================================");
        sb.append("Swagger2 : http://").append(hostAddress).append(":8088/doc.html\n");
        sb.append("分享/收藏 : http://").append(hostAddress).append(":8088/share/index\n");
        sb.append("临时记事本: http://").append(hostAddress).append(":8088/tmpNotepad/index?pageNumber=khc4Zu\n");
        sb.append("websocket: http://").append(hostAddress).append(":8088/socket\n");
        sb.append("webSocket : http://").append(hostAddress).append(":8088/socket/index/100\n");
        sb.append("分享文件: http://").append(hostAddress).append(":8088/shareFile/index\n");
        sb.append("便   签: http://").append(hostAddress).append(":8088/note/index\n");
        sb.append("小   说: http://").append(hostAddress).append(":8088/fiction/index\n");
        sb.append("crash日志: http://").append(hostAddress).append(":8088/crash/index\n");
        sb.append("wsLog日志: http://").append(hostAddress).append(":8088/crash/wsLog\n");
        sb.append("图床图片 : http://").append(hostAddress).append(":8088/imgBed/index\n");
        sb.append("musics : http://").append(hostAddress).append(":8088/musics\n");
        sb.append("测试接口方法 : http://").append(hostAddress).append(":8088/testMethod\n");
        sb.append("知乎 : http://").append(hostAddress).append(":8088/zhiHu/index\n");
        sb.append("短链 : http://").append(hostAddress).append(":8088/shorturl/index\n");
        sb.append("上传文件 : http://").append(hostAddress).append(":8088/api/files\n");
        sb.append("管理远程文件 : http://").append(hostAddress).append(":8088/RmFiles/open\n");
        sb.append("多媒体文件 : http://").append(hostAddress).append(":8088/media/index\n");
        sb.append("二维码 : http://").append(hostAddress).append(":8088/api/qrcode/index\n");
//        XLog.print(sb.toString());
        logger.info(sb.toString());
        SpringBootUtils.open("http://" + hostAddress + ":8088/shareFile/index");
//        SpringBootUtils.open("http://192.168.1.9:8088/media/index");
    }

    /**
     * 获取当前机器端口号
     *
     */
    public static String getLocalPort() throws Exception {
        MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
        Set<ObjectName> objectNames = mBeanServer.queryNames(new ObjectName("*:type=Connector,*"), null);
        if (objectNames == null || objectNames.size() <= 0) {
            throw new IllegalStateException("Cannot get the names of MBeans controlled by the MBean server.");
        }
        for (ObjectName objectName : objectNames) {
            String protocol = String.valueOf(mBeanServer.getAttribute(objectName, "protocol"));
            String port = String.valueOf(mBeanServer.getAttribute(objectName, "port"));
            // windows下属性名称为HTTP/1.1, linux下为org.apache.coyote.http11.Http11NioProtocol
            if (protocol.equals("HTTP/1.1") || protocol.equals("org.apache.coyote.http11.Http11NioProtocol")) {
                return port;
            }
        }
        throw new IllegalStateException("Failed to get the HTTP port of the current server");
    }

    /**
     * 获取当前机器的IP
     *
     */
    public static String getLocalIP() throws Exception {
        InetAddress addr = InetAddress.getLocalHost();
        byte[] ipAddr = addr.getAddress();
        String ipAddrStr = "";
        for (int i = 0; i < ipAddr.length; i++) {
            if (i > 0) {
                ipAddrStr += ".";
            }
            ipAddrStr += ipAddr[i] & 0xFF;
        }
        return ipAddrStr;
    }


    public static void stopApplication() {
        context.close();
//        int exit = SpringApplication.exit(context, () -> 0);
//        System.exit(exit);
    }
}
