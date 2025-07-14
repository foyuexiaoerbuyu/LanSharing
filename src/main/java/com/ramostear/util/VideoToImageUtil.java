package com.ramostear.util;

import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;

/**
 * <dependency>
 * <groupId>org.bytedeco</groupId>
 * <artifactId>javacv</artifactId>
 * <version>1.4.3</version>
 * </dependency>
 * <dependency>
 * <groupId>org.bytedeco.javacpp-presets</groupId>
 * <artifactId>ffmpeg-platform</artifactId>
 * <version>4.0.2-1.4.3</version>
 * </dependency>
 *
 * @author summer
 * @date 2023-10-24 15:48
 */
public class VideoToImageUtil {

    public static final Logger log = LoggerFactory.getLogger(VideoToImageUtil.class);

    /**
     * 获取视频第一帧
     *
     * @param videoPath 视频地址
     * @param imgPath   生成图片的名字(包含全路径)
     * @throws Exception
     */
    public static void getVideoPicture(String videoPath, String imgPath) throws Exception {
        File imgFile = new File(imgPath);
        //判断保存的文件的文件夹是否存在，不存在创建。
        if (!imgFile.getParentFile().exists()) {
            log.info("保存文件的文件夹不存在，创建。");
            imgFile.getParentFile().mkdirs();
        }

        File videoFile = new File(videoPath);
        if (videoFile.exists()) {
            log.info("视频存在：{}", videoFile);
            //实例化“截取视频首帧”对象
            FFmpegFrameGrabber ff = new FFmpegFrameGrabber(videoFile);
            ff.start();
            int width = ff.getImageWidth();
            int height = ff.getImageHeight();
            System.out.println("宽：" + width + "；高：" + height);

            long ftp = ff.getLengthInFrames();
            System.out.println("一共有：" + ftp + "帧");
            // 视频帧率
            double videoFrameRate = ff.getVideoFrameRate();
            System.out.println("帧率：" + videoFrameRate);
            long delayedTime = ff.getLengthInTime() / 1000000;
            System.out.println("秒数：" + delayedTime);
            int step = 5;
            System.out.println("每隔：" + step + "帧取一帧");
            long count = ftp / step;
            for (long i = 0; i < count; i++) {
                System.out.println("截图进度：" + i + "/" + count);
//                long time = (step * (i + 1)) * 1000000L;
//                ff.setTimestamp(time);
                ff.setFrameNumber((int) (step * i + 1));
                Frame f = ff.grabImage();
                //生成文件名称
                String fileName = imgPath + "/" + i + ".jpg";
                System.out.println("截图保存：" + fileName);
                File out = new File(fileName);
                ImageIO.write(frameToBufferedImage(f), "jpg", out);
            }
            ff.close();
            ff.stop();
        } else {
            log.info("视频不存在：{}", videoFile);
        }
    }


    /**
     * 帧转为流
     *
     * @param frame
     * @return
     */

    private static RenderedImage frameToBufferedImage(Frame frame) {
        //创建BufferedImage对象
        Java2DFrameConverter converter = new Java2DFrameConverter();
        BufferedImage bufferedImage = converter.getBufferedImage(frame);
        return bufferedImage;
    }

    /**
     * 获取指定时间点的视频截图
     *
     * @param videoPath     视频路径 "E:/tmp/test1/常用的表单组件button和input.mp4";
     * @param timeInSeconds 时间戳,单位(秒)
     * @throws Exception
     */
    public static void getVideoPictureAtTime(String videoPath, int timeInSeconds) throws Exception {
        getVideoPictureAtTime(videoPath, new File(videoPath).getParent() + File.separator + "coverImg.jpg", timeInSeconds);
    }

    /**
     * 获取指定时间点的视频截图
     *
     * @param videoPath     视频路径 "E:/tmp/test1/常用的表单组件button和input.mp4";
     * @param imgPath       生成图片的名字(包含全路径) "E:/tmp/coverImg.jpg";
     * @param timeInSeconds 时间戳,单位(秒)
     * @throws Exception
     */
    public static void getVideoPictureAtTime(String videoPath, String imgPath, int timeInSeconds) throws Exception {
        File imgFile = new File(imgPath);
        //判断保存的文件的文件夹是否存在，不存在创建。
        if (!imgFile.getParentFile().exists()) {
            log.info("保存文件的文件夹不存在，创建。");
            imgFile.getParentFile().mkdirs();
        }

        File videoFile = new File(videoPath);
        if (videoFile.exists()) {
            log.info("视频存在：{}", videoFile);
            //实例化“截取视频首帧”对象
            FFmpegFrameGrabber ff = new FFmpegFrameGrabber(videoFile);
            ff.start();
            int width = ff.getImageWidth();
            int height = ff.getImageHeight();
            System.out.println("宽：" + width + "；高：" + height);

            long videoFrameCount = ff.getLengthInFrames();
            System.out.println("一共有：" + videoFrameCount + "帧");
            // 视频帧率
            double videoFrameRate = ff.getVideoFrameRate();
            System.out.println("帧率：" + videoFrameRate);
            long videoDurationInSeconds = ff.getLengthInTime() / 1000000;
            System.out.println("视频时长：" + videoDurationInSeconds + "秒");
            int targetFrameNumber = (int) (timeInSeconds * videoFrameRate);
            System.out.println("目标帧数：" + targetFrameNumber);

            ff.setFrameNumber(targetFrameNumber);
            Frame f = ff.grabImage();
            //生成文件名称
            System.out.println("截图保存：" + imgFile.getName());
            ImageIO.write(frameToBufferedImage(f), "jpg", imgFile);

            ff.close();
            ff.stop();
        } else {
            log.info("视频不存在：{}", videoFile);
        }
    }


    public static void main(String[] args) {
        try {
            String path = "E:/tmp/test1/010-2.6.常用的表单组件button和input-480P 清晰-AVC.mp4";
            String imgPath = "E:/tmp/coverImg.jpg";
            getVideoPictureAtTime(path, 5);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}