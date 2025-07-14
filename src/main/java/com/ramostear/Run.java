package com.ramostear;


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 移动打包后的文件
 */
public class Run {

    public static void main(String[] args) {
        if (true) {
            String path = "D:/01系统相关/下载/02424_测试用户1.jpg";
            return;
        }
        File[] files = new File("./target/").listFiles();
        for (File file : files) {
            if (file.getName().endsWith(".jar")) {
                String backRenameFileName = "./资料/最新打包/LanSharing-0.0.1-SNAPSHOT_" + formatCurrentTime() + ".jar";
                String targetFilePath = "./资料/最新打包/LanSharing-0.0.1-SNAPSHOT.jar";
                renameFile(targetFilePath, backRenameFileName);
                copyFile(file.getPath(), targetFilePath, false);
                return;
            }
        }
    }

    /**
     * @param filePath    文件路径
     * @param newFileName 新名字(不带路径)
     */
    public static void renameFile(String filePath, String newFileName) {
        File originalFile = new File(filePath);
        File newFile = new File(newFileName);

        if (originalFile.exists()) {
            boolean success = originalFile.renameTo(newFile);
            if (success) {
                System.out.println("文件重命名成功");
            } else {
                System.out.println("文件重命名失败");
            }
        } else {
            System.out.println("原始文件不存在");
        }
    }

    public static void copyFile(String oldPath, String newPath, boolean delOldFile) {
        File sourceFile = new File(oldPath);
        File destinationFile = new File(newPath);

        try {
            Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("文件复制成功");
            if (delOldFile) {
                boolean delete = sourceFile.delete();
                System.out.println("删除原文件: " + (delete ? "成功" : "失败"));
            }
        } catch (IOException e) {
            System.out.println("文件复制失败: " + e.getMessage());
        }
    }

    public static String formatCurrentTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
        return dateFormat.format(new Date());
    }

}
