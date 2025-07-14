package com.ramostear.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileUtil {

    public final static String ENCODING_GBK = "GBK";
    public final static String ENCODING_UTF_8 = "UTF-8";
    public final static String FILE_SUFFIX_SEPARATOR = ".";


    public static void createDir(String pathname) {
        try {
            createDirEx(pathname);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 创建指定路径的目录。
     * 如果目录已经存在，则不会执行任何操作。
     * 如果创建失败，则会抛出IOException。
     *
     * @param filePath 要创建的目录的完整路径。
     * @throws IOException 如果目录创建失败。
     */
    public static void createDirEx(String filePath) throws IOException {
        // 参数合法性检查
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("目录路径不能为空");
        }
        File directories = new File(filePath);
        // 尝试创建目录
        if (!directories.exists() && !directories.mkdirs()) {
            // 提供更具体的错误信息
            throw new IOException("无法在路径 '" + filePath + "' 创建目录，请检查路径权限或磁盘空间。");
        }
    }

    // 读取文本文件
    public static String readFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                Files.newInputStream(Paths.get(filePath)), StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            content.append(line).append("\n");
        }
        reader.close();
        return content.toString();
    }

    // 写入文本文件
    public static void writeFile(String filePath, String content) throws IOException {
        writeFile(filePath, content, false);
    }

    // 写入文本文件
    public static void writeFile(String filePath, String content, boolean append) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(filePath, append), StandardCharsets.UTF_8));
        writer.write(content);
        writer.close();
    }

    /**
     * @param filePath    文件路径
     * @param newFileName 新名字(不带路径)
     */
    public static void renameFile(String filePath, String newFileName) {
        File originalFile = new File(filePath);
        renameFile(originalFile, newFileName);
    }

    /**
     * @param originalFile 源文件
     * @param newFileName  新名字(不带路径)
     */
    public static void renameFile(File originalFile, String newFileName) {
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

    /*写文件到指定目录*/
    public static void writeFileEx(String filePathDir, MultipartFile file) throws IOException {
        File convertFile = new File(filePathDir + file.getOriginalFilename());
        if (convertFile.exists()) {
            throw new IOException("文件已经存在");
        }
        FileOutputStream fileOutputStream = new FileOutputStream(convertFile);
        fileOutputStream.write(file.getBytes());
        fileOutputStream.close();
    }

    /**
     * 文件是否存在
     *
     * @param filePath 文件路径
     * @return 文件是否存在
     */
    public static boolean exists(String filePath) {
        File file = new File(filePath);
        return file.exists();
    }

    /**
     * Delete file or folder
     */
    public static boolean deleteFile(String path) {
        return deleteFile(new File(path));
    }

    /**
     * Delete file or folder
     */
    public static boolean deleteFile(File file) {
        if (!file.exists()) {
            return true;
        }
        if (file.isFile()) {
            return file.delete();
        }
        if (!file.isDirectory()) {
            return false;
        }
        if (file.isDirectory()) {
            File[] childFile = file.listFiles();
            if (childFile == null || childFile.length == 0) {
                return file.delete();
            }
            for (File f : childFile) {
                deleteFile(f);
            }
        }
        return file.delete();
    }


    /*写文件到指定目录*/
    public static void writeFile(String filePathDir, MultipartFile file) {
        try {
            File convertFile = new File(filePathDir + file.getOriginalFilename());
            if (convertFile.exists()) {
                throw new IOException("文件已经存在");
            }
            FileOutputStream fileOutputStream = new FileOutputStream(convertFile);
            fileOutputStream.write(file.getBytes());
            fileOutputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * txt小说按章节分割打印
     * 读取文本文件并使用回调方式处理章节标题和内容
     *
     * @param encode 编码  StandardCharsets.UTF_8  FileUtils.ENCODING_GBK FileUtils.ENCODING_UTF_8
     */
    public static void readNovelTextFile(String filePath, String encode, ChapterCallback callback) {

        try {
            readNovelTextFileEx(filePath, encode, callback);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * txt小说按章节分割打印
     * 读取文本文件并使用回调方式处理章节标题和内容
     *
     * @param encode 编码  StandardCharsets.UTF_8  FileUtils.ENCODING_GBK FileUtils.ENCODING_UTF_8
     */
    public static void readNovelTextFileEx(String filePath, String encode, ChapterCallback callback) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(Paths.get(filePath)), encode));
        String line;
        StringBuilder chapterContent = new StringBuilder();
        String currentTitle = null;

        while ((line = reader.readLine()) != null) {
            if (isChapterTitle(line.trim())) {
                // 如果遇到新的章节标题，则调用回调方法处理上一章节的标题和内容  chapterContent.length()=>防止内容为空
                if (currentTitle != null && chapterContent.length() > 0) {
                    callback.onChapterFound(currentTitle, chapterContent.toString().replace("<p></p>", ""));
                    chapterContent.setLength(0); // 清空 chapterContent
                }
                currentTitle = line; // 保存新的章节标题
            } else {
                // 将行内容添加到章节内容中
                chapterContent.append("<p>").append(line.trim().replace("　　", "")).append("</p>");
            }
        }

        // 处理最后一个章节的内容
        if (currentTitle != null) {
            callback.onChapterFound(currentTitle, chapterContent.toString());
        } else if (chapterContent.length() > 0) {
            //短篇不带章节标题
            callback.onChapterFound(null, chapterContent.toString());
        }
        reader.close();
    }

    /**
     * txt小说按章节分割打印
     * 读取文本文件并使用回调方式处理章节标题和内容
     */
    public static void readNovelTextFile(String filePath, ChapterCallback callback) {
        readNovelTextFile(filePath, ENCODING_UTF_8, callback);
    }

    // 定义回调接口
    public interface ChapterCallback {
        void onChapterFound(String title, String content);
    }

    // 判断是否为章节标题
    public static boolean isChapterTitle(String line) {
//        Pattern pattern = Pattern.compile("第\\d+[章节回]");
//        Pattern pattern = Pattern.compile("第.{1,8}[章节回][\\s\\n]");
//        Pattern pattern = Pattern.compile("第[一二三四五六七八九十百千万零]+[章节回]");
        Pattern pattern = Pattern.compile("第[一二三四五六七八九十百千万零\\d]+[章节回]");
        Matcher matcher = pattern.matcher(line);
        return matcher.find();
    }


    /**
     * windows下文件名中不能含有：\ / : * ? " < > | 英文的这些字符 ，这里使用"."、"'"进行替换。
     * 解决:保存文件文件名不正确问题
     * 解决:文件名、目录名或卷标语法不正确。
     * <p>
     * \/:?| 用.替换
     * <p>
     * "<> 用'替换
     */
    public static String clearFileName(String dirPath) {
        return clearFileName(dirPath, false);
    }

    /**
     * windows下文件名中不能含有：\ / : * ? " < > | 英文的这些字符 ，这里使用"."、"'"进行替换。
     * 解决:保存文件文件名不正确问题
     * 解决:文件名、目录名或卷标语法不正确。
     * <p>
     * \/:?| 用.替换
     * <p>
     * "<> 用'替换
     */
    public static String clearFileName(String dirPath, boolean replHttp) {
        dirPath = dirPath.replace("\n", "");
        if (replHttp && dirPath.contains("(http")) {
            dirPath = dirPath.substring(0, dirPath.indexOf("(http")) + dirPath.substring(dirPath.indexOf(")") + 1);
        }
        dirPath = dirPath.replaceAll("[/\\\\:*?|]", " ");
        dirPath = dirPath.replaceAll("[\"<>]", " ");
        return dirPath;
    }


    /**
     * 移动文件到目标路径
     *
     * @param sourceFilePath 源文件路径
     * @param targetDirPath  目标文件夹路径
     * @return true 如果移动成功，false 如果移动失败或目标文件夹不存在
     */
    public static boolean moveFile(String sourceFilePath, String targetDirPath) {
        File sourceFile = new File(sourceFilePath);
        File targetDir = new File(targetDirPath);

        // 检查源文件是否存在
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("源文件不存在或不是一个普通文件");
            return false;
        }

        // 检查目标文件夹是否存在
        if (!targetDir.exists() || !targetDir.isDirectory()) {
            System.out.println("目标文件夹不存在");
            return false;
        }

        // 构造目标文件的路径
        String targetFilePath = targetDirPath + File.separator + sourceFile.getName();
        File targetFile = new File(targetFilePath);

        // 尝试重命名文件来移动
        if (sourceFile.renameTo(targetFile)) {
            System.out.println("文件移动成功");
            return true;
        } else {
            System.out.println("文件移动失败");
            return false;
        }
    }

    /**
     * 移动并重命名文件到目标路径
     *
     * @param sourceFilePath 源文件路径
     * @param targetDirPath  目标文件夹路径
     * @param newFileName    新文件名
     * @return true 如果移动成功，false 如果移动失败或目标文件夹不存在
     */
    public static boolean moveAndRenameFile(String sourceFilePath, String targetDirPath, String newFileName) {
        File sourceFile = new File(sourceFilePath);
        File targetDir = new File(targetDirPath);

        // 检查源文件是否存在
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("源文件不存在或不是一个普通文件");
            return false;
        }

        // 检查目标文件夹是否存在
        if (!targetDir.exists() || !targetDir.isDirectory()) {
            System.out.println("目标文件夹不存在");
            return false;
        }

        // 构造目标文件的路径
        String targetFilePath = targetDirPath + File.separator + newFileName;
        File targetFile = new File(targetFilePath);

        // 尝试重命名文件来移动
        if (sourceFile.renameTo(targetFile)) {
            System.out.println("文件移动成功");
            return true;
        } else {
            System.out.println("文件移动失败");
            return false;
        }
    }

    /**
     * 递归读取文件路径
     */
    public static void readDirFilesExc(String path, ReadFileNames readLines) throws Exception {
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            readLines.onReadLine(file.getPath(), file);
        } else if (file.exists() && file.isDirectory()) {
            File[] files = file.listFiles();
            for (int i = 0; i < files.length; i++) {
                readDirFilesExc(files[i].getPath(), readLines);
            }
        }
    }

    public interface ReadFileNames {

        void onReadLine(String filePath, File file) throws Exception;
    }

    /**
     * 获取文件后缀
     *
     * @param filePath 文件路径
     * @return 文件后缀(不包含 " . ")
     */
    public static String getSuffix(String filePath) {
        String extension = "";
        if (filePath == null || filePath.isEmpty()) {
            return extension;
        }
        int suffixIndex = filePath.lastIndexOf('.');
        int separatorIndex = filePath.lastIndexOf(File.separator);
        if (suffixIndex == -1 || suffixIndex < separatorIndex) {
            return extension;
        }
        return filePath.substring(suffixIndex + 1);
    }

//    public static String getSuffix(String fileName) {
//        String extension = "";
//        if (fileName == null || fileName.isEmpty()) {
//            return extension;
//        }
//        int i = fileName.lastIndexOf('.');
//        if (i > 0) {
//            extension = fileName.substring(i + 1);
//        }
//        return extension;
//    }


    /**
     * 获取文件名（带后缀）
     *
     * @param filePath 文件路径
     * @return 文件名（带后缀），如果路径为空或无效，则返回null
     */
    public static String getFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return null;
        }
        File file = new File(filePath);
        return file.getName();
    }

    /**
     * 获取文件名（不带后缀）
     *
     * @param filePath 文件路径
     * @return 文件名（不带后缀），如果路径为空或无效，则返回null
     */
    public static String getFileNameNoSuffix(String filePath) {
        String fileName = getFileName(filePath);
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1) {
            return fileName; // 无后缀名，直接返回文件名
        }
        return fileName.substring(0, dotIndex);
    }


    /**
     * 读取文件的前n行
     *
     * @param numberOfLines 要读取的行数
     * @return 包含前n行内容的列表
     * @throws IOException 如果发生I/O错误
     */
    public static String readFirstNLines(String filePath, int numberOfLines, boolean isEnter) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new FileReader(filePath));
        StringBuilder sb = new StringBuilder();
        String line;
        int count = 0;

        while ((line = bufferedReader.readLine()) != null && count < numberOfLines) {
            sb.append(line);
            if (isEnter) {
                sb.append("\n");
            }
            count++;
        }

        return sb.toString();
    }

    public static String getMD5Checksum(File file) throws IOException, NoSuchAlgorithmException {
        try (InputStream is = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }
    }

    public static String getContentType(String fileName) {
        if (fileName.endsWith(".txt")) {
            return "text/plain";
        } else if (fileName.endsWith(".mp4")) {
            return "video/mp4";
        } else if (fileName.endsWith(".mp3") || fileName.endsWith(".m4a")) {
            return "audio/mpeg";
        } else if (fileName.endsWith(".wav")) {
            return "audio/wav";
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (fileName.endsWith(".png")) {
            return "image/png";
        } else if (fileName.endsWith(".gif")) {
            return "image/gif";
        } else if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else if (fileName.endsWith(".ppt") || fileName.endsWith(".pptx")) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        } else if (fileName.endsWith(".zip")) {
            return "application/zip";
        } else if (fileName.endsWith(".rar")) {
            return "application/x-rar-compressed";
        }

        // 添加其他类型的处理
        return null;
    }



    // 定义文件大小单位枚举
    public enum SizeUnit {
        KB(1024),
        MB(1024 * 1024),
        GB(1024 * 1024 * 1024);

        private final long bytes;

        SizeUnit(long bytes) {
            this.bytes = bytes;
        }

        public long getBytes() {
            return bytes;
        }
    }

    /**
     * 获取文件大小并根据指定单位返回格式化的字符串。
     *
     * @param file 文件对象
     * @param unit  文件大小单位（KB, MB, GB）
     * @return 格式化的文件大小字符串
     */
    public static String getFileSize(File file, SizeUnit unit) {
        if (file == null || !file.exists()) {
            return "0 " + unit.name();
        }

        long fileSizeInBytes = file.length();
        double size = (double) fileSizeInBytes / unit.getBytes();

        return String.format("%.2f %s", size, unit.name());
    }

    /**
     * 统计指定目录下的文件个数
     * @param directoryPath 要统计的目录路径
     * @param recursive 是否递归统计子目录
     * @return 文件的总数量，如果目录不存在或不是有效目录则返回0
     */
    public static int countFiles(String directoryPath, boolean recursive) {
        File directory = new File(directoryPath);

        // 检查目录是否存在且是有效目录
        if (!directory.exists() || !directory.isDirectory()) {
            System.out.println("指定的路径不存在或不是一个目录: " + directoryPath);
            return 0;
        }

        int count = 0;
        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    count++;
                } else if (recursive && file.isDirectory()) {
                    // 递归统计子目录中的文件
                    count += countFiles(file.getAbsolutePath(), true);
                }
            }
        }

        return count;
    }


}
