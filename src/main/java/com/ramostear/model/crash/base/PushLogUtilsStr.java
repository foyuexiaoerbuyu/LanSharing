package com.ramostear.model.crash.base;

/**
 *@说明 TODO
 *@作者 Mi
 *@创建日期: 2024/3/613:13
 *@版本 1.0
 **/
public class PushLogUtilsStr {
    public static String PushLogUtils="\n" +
            "import okhttp3.*;\n" +
            "\n" +
            "import java.io.*;\n" +
            "import java.util.Objects;\n" +
            "\n" +
            "\n" +
            "/**\n" +
            " * D:/07Code/05gitWeb/LanSharing/src/main/java/com/ramostear/application/util/PushLogUtils.java\n" +
            " *\n" +
            " * <link>https://mvnrepository.com/artifact/com.squareup.okhttp3/okhttp/3.14.9</link>\n" +
            " *\n" +
            " <dependency>\n" +
            " <groupId>com.squareup.okhttp3</groupId>\n" +
            " <artifactId>okhttp</artifactId>\n" +
            " <version>3.14.9</version>\n" +
            " </dependency>\n" +
            " *\n" +
            " implementation 'com.squareup.okhttp3:okhttp:3.14.9'\n" +
            " * 网络请求\n" +
            " *\n" +
            " * @lastUpdate 20240301_222604\n" +
            " */\n" +
            "public class PushLogUtils {\n" +
            "\n" +
            "    // 定义JSON媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_JSON = MediaType.get(\"application/json; charset=utf-8\");\n" +
            "\n" +
            "    // 定义XML媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_XML = MediaType.parse(\"application/xml\");\n" +
            "\n" +
            "    // 定义流媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_STREAM = MediaType.parse(\"application/octet-stream\");\n" +
            "\n" +
            "    // 定义纯文本媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_PLAIN = MediaType.parse(\"text/plain\");\n" +
            "\n" +
            "    // 定义PNG图片媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_IMG_PNG = MediaType.parse(\"image/png\");\n" +
            "\n" +
            "    // 定义JPEG图片媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_IMG_JPEG = MediaType.parse(\"image/jpeg\");\n" +
            "\n" +
            "    // 定义MP4视频媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_VIDEO_MP4 = MediaType.parse(\"video/mp4\");\n" +
            "\n" +
            "    // 定义MPEG音频媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_AUDIO_MPEG = MediaType.parse(\"audio/mpeg\");\n" +
            "\n" +
            "    // 定义PDF文档媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_PDF = MediaType.parse(\"application/pdf\");\n" +
            "\n" +
            "    // 定义URL编码表单媒体类型\n" +
            "    private static final MediaType MEDIA_TYPE_URLENCODED = MediaType.parse(\"application/x-www-form-urlencoded\");\n" +
            "\n" +
            "    //    private static final String BASE_URL = \"http://192.144.219.245:8088\";\n" +
            "    private static final String BASE_URL = \"http://192.168.2.141:8088\";\n" +
            "    private static OkHttpClient client = new OkHttpClient();\n" +
            "\n" +
            "    public static OkHttpClient getClient() {\n" +
            "        return client;\n" +
            "    }\n" +
            "\n" +
            "    public static void pushCrashLog(String logMsg, IPushCallback IPushCallback) {\n" +
            "        RequestBody body = RequestBody.create(MEDIA_TYPE_JSON, logMsg);\n" +
            "        Request request = new Request.Builder()\n" +
            "                .url(BASE_URL + \"/crash/saveContent\")\n" +
            "                .post(body)\n" +
            "                .build();\n" +
            "        client.newCall(request).enqueue(new Callback() {\n" +
            "            @Override\n" +
            "            public void onFailure(Call call, IOException e) {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onFailure(call, e);\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "            }\n" +
            "\n" +
            "            @Override\n" +
            "            public void onResponse(Call call, Response response) throws IOException {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : \"\");\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "\n" +
            "            }\n" +
            "        });\n" +
            "    }\n" +
            "\n" +
            "    public static void shutdown() {\n" +
            "        //client.dispatcher().cancelAll(); // 取消所有请求,包括当前请求\n" +
            "        //shutdown() 方法会使得 ExecutorService 停止接受新的任务，同时等待已提交的任务（包括正在执行的和队列中等待的任务）完成，然后才关闭线程池。\n" +
            "        client.dispatcher().executorService().shutdown(); // 关闭 OkHttp 客户端\n" +
            "    }\n" +
            "\n" +
            "    public interface IPushCallback {\n" +
            "        void onSuccess(Call call, Response response, String responseBodyStr);\n" +
            "\n" +
            "        void onFailure(Call call, IOException e);\n" +
            "\n" +
            "        default void finish() {\n" +
            "\n" +
            "        }\n" +
            "    }\n" +
            "\n" +
            "    public static void pushLog(String key, String jsonMsg, IPushCallback IPushCallback) {\n" +
            "\n" +
            "        RequestBody body = RequestBody.create(MEDIA_TYPE_JSON, \"{\\\"pageNumber\\\":\\\"testMethod\\\",\\\"jsonKey\\\":\\\"\" + key + \"\\\",\\\"jsonValue\\\":\\\"\" + jsonMsg + \"\\\"}\");\n" +
            "        Request request = new Request.Builder()\n" +
            "                .url(BASE_URL + \"/testMethod/postTestJsonStr\")\n" +
            "                .post(body)\n" +
            "                .build();\n" +
            "\n" +
            "        client.newCall(request).enqueue(new Callback() {\n" +
            "            @Override\n" +
            "            public void onFailure(Call call, IOException e) {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onFailure(call, e);\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "            }\n" +
            "\n" +
            "            @Override\n" +
            "            public void onResponse(Call call, Response response) throws IOException {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : \"\");\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "\n" +
            "            }\n" +
            "        });\n" +
            "    }\n" +
            "\n" +
            "    public static void uploadCrashFile(String filePath, IPushCallback IPushCallback) {\n" +
            "        File file = new File(filePath);\n" +
            "        RequestBody requestBody = new MultipartBody.Builder()\n" +
            "                .setType(MultipartBody.FORM)\n" +
            "                .addFormDataPart(\"file\", file.getName(), RequestBody.create(MEDIA_TYPE_PLAIN, file))\n" +
            "                .build();\n" +
            "\n" +
            "        Request request = new Request.Builder()\n" +
            "                .url(BASE_URL + \"/crash/upload\")\n" +
            "                .post(requestBody)\n" +
            "                .build();\n" +
            "\n" +
            "        client.newCall(request).enqueue(new Callback() {\n" +
            "            @Override\n" +
            "            public void onFailure(Call call, IOException e) {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onFailure(call, e);\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "            }\n" +
            "\n" +
            "            @Override\n" +
            "            public void onResponse(Call call, Response response) throws IOException {\n" +
            "                shutdown();\n" +
            "                if (IPushCallback != null) {\n" +
            "                    IPushCallback.onSuccess(call, response, response.body() != null ? response.body().string() : \"\");\n" +
            "                    IPushCallback.finish();\n" +
            "                }\n" +
            "            }\n" +
            "        });\n" +
            "    }\n" +
            "\n" +
            "    public static void downloadFile(String url, String saveFilePath, ProgressListener progressListener) {\n" +
            "        Request request = new Request.Builder().url(url).build();\n" +
            "        client.newCall(request).enqueue(new Callback() {\n" +
            "            @Override\n" +
            "            public void onFailure(Call call, IOException e) {\n" +
            "                if (progressListener != null) {\n" +
            "                    progressListener.onFailure(e);\n" +
            "                }\n" +
            "            }\n" +
            "\n" +
            "            @Override\n" +
            "            public void onResponse(Call call, Response response) throws IOException {\n" +
            "                if (!response.isSuccessful()) {\n" +
            "                    if (progressListener != null) {\n" +
            "                        progressListener.onFailure(new IOException(\"Failed to download file: \" + response));\n" +
            "                    }\n" +
            "                    return;\n" +
            "                }\n" +
            "\n" +
            "                try (InputStream inputStream = Objects.requireNonNull(response.body()).byteStream();\n" +
            "                     BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);\n" +
            "                     FileOutputStream fileOutputStream = new FileOutputStream(saveFilePath)) {\n" +
            "\n" +
            "                    byte[] data = new byte[1024];\n" +
            "                    long totalLength = response.body().contentLength();\n" +
            "                    long downloaded = 0;\n" +
            "                    int count;\n" +
            "                    while ((count = bufferedInputStream.read(data)) != -1) {\n" +
            "                        downloaded += count;\n" +
            "                        fileOutputStream.write(data, 0, count);\n" +
            "\n" +
            "                        if (progressListener != null) {\n" +
            "                            progressListener.onProgress((int) (downloaded * 100 / totalLength));\n" +
            "                        }\n" +
            "                    }\n" +
            "\n" +
            "                    if (progressListener != null) {\n" +
            "                        progressListener.onComplete();\n" +
            "                    }\n" +
            "                }\n" +
            "            }\n" +
            "        });\n" +
            "    }\n" +
            "\n" +
            "    public interface ProgressListener {\n" +
            "        void onProgress(int progress);\n" +
            "\n" +
            "        void onComplete();\n" +
            "\n" +
            "        void onFailure(Exception e);\n" +
            "    }\n" +
            "}\n";
}
