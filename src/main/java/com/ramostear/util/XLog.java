package com.ramostear.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

public class XLog {
    private static String logDir = "C:/work/log/";
    private static String logPath = logDir + "log.txt";

//    @Value("${file.upload.root.dir.log-path}")
//    String logPath;

    public static void print(String msg) {
        System.out.println(msg);
        try {
            File file = new File(logDir);
            if (!file.exists()) {
                file.mkdirs();
                File logFile = new File(logPath);
                if (!logFile.exists()) {
                    logFile.createNewFile();
                }
            }
            writeFile(logPath, msg + "\n", true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // 写入文本文件
    public static void writeFile(String filePath, String content, boolean append) throws IOException {
        String format = new SimpleDateFormat("yyyy年MM月dd日  HH时mm分ss秒").format(new Date());
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath, append), StandardCharsets.UTF_8));
        writer.write(format + "\n" + content);
        writer.close();
    }

    public static void showLogInfo(String tag, Object msg) {
        System.out.println("调用位置: " + new Throwable().getStackTrace()[1] + "\n详情:   " + tag + ": " + msg);
    }
}
