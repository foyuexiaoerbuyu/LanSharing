
import okhttp3.*;

import java.io.*;
import java.util.Objects;


/**
 *
 * D:/07Code/05gitWeb/LanSharing/src/main/java/com/ramostear/application/util/PushLogUtils.java
 *
 * <link>https://mvnrepository.com/artifact/com.squareup.okhttp3/okhttp/3.14.9</link>
 *
 <dependency>
 <groupId>com.squareup.okhttp3</groupId>
 <artifactId>okhttp</artifactId>
 <version>3.14.9</version>
 </dependency>
 *
 implementation 'com.squareup.okhttp3:okhttp:3.14.9'
 * 网络请求
 *
 * @lastUpdate 20240301_222604
 */
public class PushLogUtils {

    // 定义JSON媒体类型
    private static final MediaType MEDIA_TYPE_JSON = MediaType.get("application/json; charset=utf-8");

    // 定义XML媒体类型
    private static final MediaType MEDIA_TYPE_XML = MediaType.parse("application/xml");

    // 定义流媒体类型
    private static final MediaType MEDIA_TYPE_STREAM = MediaType.parse("application/octet-stream");

    // 定义纯文本媒体类型
    private static final MediaType MEDIA_TYPE_PLAIN = MediaType.parse("text/plain");

    // 定义PNG图片媒体类型
    private static final MediaType MEDIA_TYPE_IMG_PNG = MediaType.parse("image/png");

    // 定义JPEG图片媒体类型
    private static final MediaType MEDIA_TYPE_IMG_JPEG = MediaType.parse("image/jpeg");

    // 定义MP4视频媒体类型
    private static final MediaType MEDIA_TYPE_VIDEO_MP4 = MediaType.parse("video/mp4");

    // 定义MPEG音频媒体类型
    private static final MediaType MEDIA_TYPE_AUDIO_MPEG = MediaType.parse("audio/mpeg");

    // 定义PDF文档媒体类型
    private static final MediaType MEDIA_TYPE_PDF = MediaType.parse("application/pdf");

    // 定义URL编码表单媒体类型
    private static final MediaType MEDIA_TYPE_URLENCODED = MediaType.parse("application/x-www-form-urlencoded");

    //    private static final String BASE_URL = "http://192.144.219.245:8088";
    private static final String BASE_URL = "http://192.168.2.141:8088";
    private static OkHttpClient client = new OkHttpClient();

    public static OkHttpClient getClient() {
        return client;
    }

    /**异常日志_纯文字*/
    public static void pushCrashLog(String logMsg, IPushCallback IPushCallback) {
        RequestBody body = RequestBody.create(MEDIA_TYPE_JSON, logMsg);
        Request request = new Request.Builder()
                .url(BASE_URL + "/crash/saveContent")
                .post(body)
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                shutdown();
                if (IPushCallback != null) {
                    IPushCallback.onFailure(call, e);
                    IPushCallback.finish();
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                shutdown();
                if (IPushCallback != null) {
                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : "");
                    IPushCallback.finish();
                }

            }
        });
    }

    public static void shutdown() {
        //client.dispatcher().cancelAll(); // 取消所有请求,包括当前请求
        //shutdown() 方法会使得 ExecutorService 停止接受新的任务，同时等待已提交的任务（包括正在执行的和队列中等待的任务）完成，然后才关闭线程池。
        client.dispatcher().executorService().shutdown(); // 关闭 OkHttp 客户端
    }

    public interface IPushCallback {
        void onSuccess(Call call, Response response, String responseBodyStr);

        void onFailure(Call call, IOException e);

        default void finish() {

        }
    }

//    /**不要使用这个,传的位置不是crash日志*/
//    public static void pushLog(String key, String jsonMsg, IPushCallback IPushCallback) {
//
//        RequestBody body = RequestBody.create(MEDIA_TYPE_JSON, "{\"pageNumber\":\"testMethod\",\"jsonKey\":\"" + key + "\",\"jsonValue\":\"" + jsonMsg + "\"}");
//        Request request = new Request.Builder()
//                .url(BASE_URL + "/testMethod/postTestJsonStr")
//                .post(body)
//                .build();
//
//        client.newCall(request).enqueue(new Callback() {
//            @Override
//            public void onFailure(Call call, IOException e) {
//                shutdown();
//                if (IPushCallback != null) {
//                    IPushCallback.onFailure(call, e);
//                    IPushCallback.finish();
//                }
//            }
//
//            @Override
//            public void onResponse(Call call, Response response) throws IOException {
//                shutdown();
//                if (IPushCallback != null) {
//                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : "");
//                    IPushCallback.finish();
//                }
//
//            }
//        });
//    }

    public static void postCatchedException(Throwable throwable) {
        pushCrashLog(throwable.getLocalizedMessage(), null);
    }

    public static void uploadCrashFile(String filePath, IPushCallback IPushCallback) {
        File file = new File(filePath);
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(), RequestBody.create(MEDIA_TYPE_PLAIN, file))
                .build();

        Request request = new Request.Builder()
                .url(BASE_URL + "/crash/upload")
                .post(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                shutdown();
                if (IPushCallback != null) {
                    IPushCallback.onFailure(call, e);
                    IPushCallback.finish();
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                shutdown();
                if (IPushCallback != null) {
                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : "");
                    IPushCallback.finish();
                }
            }
        });
    }

    public static void downloadFile(String url, String saveFilePath, ProgressListener progressListener) {
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (progressListener != null) {
                    progressListener.onFailure(e);
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    if (progressListener != null) {
                        progressListener.onFailure(new IOException("Failed to download file: " + response));
                    }
                    return;
                }

                try (InputStream inputStream = Objects.requireNonNull(response.body()).byteStream();
                     BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
                     FileOutputStream fileOutputStream = new FileOutputStream(saveFilePath)) {

                    byte[] data = new byte[1024];
                    long totalLength = response.body().contentLength();
                    long downloaded = 0;
                    int count;
                    while ((count = bufferedInputStream.read(data)) != -1) {
                        downloaded += count;
                        fileOutputStream.write(data, 0, count);

                        if (progressListener != null) {
                            progressListener.onProgress((int) (downloaded * 100 / totalLength));
                        }
                    }

                    if (progressListener != null) {
                        progressListener.onComplete();
                    }
                }
            }
        });
    }

    public interface ProgressListener {
        void onProgress(int progress);

        void onComplete();

        void onFailure(Exception e);
    }
}
