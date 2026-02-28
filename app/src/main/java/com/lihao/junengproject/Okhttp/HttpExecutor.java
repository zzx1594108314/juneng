package com.lihao.junengproject.Okhttp;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.Request;
import okhttp3.Response;

public class HttpExecutor
{
    private static HttpExecutor instance;
    private OkHttpManager okHttpManager;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    // 回调接口
    public interface HttpCallback {
        void onSuccess(String response);
        void onFailure(int errorCode, String errorMessage);
        void onProgress(long bytesWritten, long totalBytes);
    }

    private HttpExecutor(OkHttpManager okHttpManager) {
        this.okHttpManager = okHttpManager;
    }

    public static synchronized HttpExecutor getInstance(OkHttpManager okHttpManager) {
        if (instance == null) {
            instance = new HttpExecutor(okHttpManager);
        }
        return instance;
    }

    /**
     * 同步 GET 请求
     */
    public String getSync(String url, Map<String, String> headers) throws Exception {
        return requestSync(url, HttpRequestBuilder.Method.GET, headers, null, null, null);
    }

    /**
     * 同步 POST 表单请求
     */
    public String postFormSync(String url, Map<String, String> headers,
                               Map<String, String> params) throws Exception {
        return requestSync(url, HttpRequestBuilder.Method.POST, headers, params, null, null);
    }

    /**
     * 同步 POST JSON 请求
     */
    public String postJsonSync(String url, Map<String, String> headers,
                               String jsonBody) throws Exception {
        return requestSync(url, HttpRequestBuilder.Method.POST, headers, null, jsonBody, null);
    }

    /**
     * 同步请求
     */
    private String requestSync(String url, HttpRequestBuilder.Method method,
                               Map<String, String> headers, Map<String, String> params,
                               String jsonBody, File uploadFile) throws Exception {

        HttpRequestBuilder builder = new HttpRequestBuilder()
                .setUrl(url)
                .setMethod(method)
                .setHeaders(headers)
                .setParams(params)
                .setJsonBody(jsonBody)
                .setUploadFile(uploadFile);

        Request request = builder.build();

        try (Response response = okHttpManager.getOkHttpClient().newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body() != null ?
                        response.body().string() : "";
                return responseBody;
            } else {
                throw new IOException("HTTP " + response.code() + ": " + response.message());
            }
        }
    }

    /**
     * 异步 GET 请求
     */
    public void getAsync(String baseUrl, Map<String, String> headers,Map<String, String> params,
                         HttpCallback callback, Object tag) {
        String url = buildUrlWithParams(baseUrl, params);
        requestAsync(url, HttpRequestBuilder.Method.GET, headers, null, null, null,
                callback, tag);
    }

    /**
     * 构建带参数的 URL
     */
    public String buildUrlWithParams(String baseUrl, Map<String, String> params) {
        if (baseUrl == null || baseUrl.isEmpty()) {
            return "";
        }

        try {
            HttpUrl.Builder urlBuilder = HttpUrl.parse(baseUrl).newBuilder();

            if (params != null && !params.isEmpty()) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
                    }
                }
            }

            return urlBuilder.build().toString();

        } catch (Exception e) {
            e.printStackTrace();
            return baseUrl;
        }
    }

    /**
     * 异步 POST 表单请求
     */
    public void postFormAsync(String url, Map<String, String> headers,
                              Map<String, String> params, HttpCallback callback, Object tag) {
        requestAsync(url, HttpRequestBuilder.Method.POST, headers, params, null, null,
                callback, tag);
    }

    /**
     * 异步 POST JSON 请求
     */
    public void postJsonAsync(String url, Map<String, String> headers,
                              String jsonBody, HttpCallback callback, Object tag) {
        requestAsync(url, HttpRequestBuilder.Method.POST, headers, null, jsonBody, null,
                callback, tag);
    }

    /**
     * 异步文件上传
     */
    public void uploadFileAsync(String url, Map<String, String> headers,
                                Map<String, String> params, File file,
                                String fieldName, HttpCallback callback, Object tag) {
        requestAsync(url, HttpRequestBuilder.Method.POST, headers, params, null, file,
                callback, tag);
    }

    /**
     * 异步请求
     */
    private void requestAsync(String url, HttpRequestBuilder.Method method,
                              Map<String, String> headers, Map<String, String> params,
                              String jsonBody, File uploadFile,
                              final HttpCallback callback, Object tag) {

        HttpRequestBuilder builder = new HttpRequestBuilder()
                .setUrl(url)
                .setMethod(method)
                .setHeaders(headers)
                .setParams(params)
                .setJsonBody(jsonBody)
                .setUploadFile(uploadFile)
                .setTag(tag);

        Request request = builder.build();

        okHttpManager.getOkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                notifyFailure(HttpError.HTTP_ERROR_NETWORK, e.getMessage(), callback);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ?
                            response.body().string() : "";
                    notifySuccess(responseBody, callback);
                } else {
                    String errorBody = response.body() != null ?
                            response.body().string() : "";
                    notifyFailure(response.code(),
                            "HTTP " + response.code() + ": " + response.message() +
                                    (TextUtils.isEmpty(errorBody) ? "" : "\n" + errorBody),
                            callback);
                }
            }
        });
    }

    /**
     * 文件下载
     */
    public void downloadFileAsync(String url, Map<String, String> headers,
                                  final File saveFile, final HttpCallback callback, Object tag) {

        HttpRequestBuilder builder = new HttpRequestBuilder()
                .setUrl(url)
                .setMethod(HttpRequestBuilder.Method.GET)
                .setHeaders(headers)
                .setTag(tag);

        Request request = builder.build();

        okHttpManager.getOkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                notifyFailure(HttpError.HTTP_ERROR_NETWORK, e.getMessage(), callback);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        saveFileFromResponse(response, saveFile, callback);
                        notifySuccess("文件下载成功", callback);
                    } catch (IOException e) {
                        notifyFailure(HttpError.HTTP_ERROR_IO, e.getMessage(), callback);
                    }
                } else {
                    notifyFailure(response.code(),
                            "下载失败: HTTP " + response.code(), callback);
                }
            }
        });
    }

    /**
     * 保存文件
     */
    private void saveFileFromResponse(Response response, File saveFile,
                                      HttpCallback callback) throws IOException {

        if (response.body() == null) {
            throw new IOException("响应体为空");
        }

        long totalBytes = response.body().contentLength();
        long bytesWritten = 0;

        try (InputStream inputStream = response.body().byteStream();
             FileOutputStream outputStream = new FileOutputStream(saveFile)) {

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                bytesWritten += bytesRead;

                // 更新进度
                if (callback != null && totalBytes > 0) {
                    final long finalBytesWritten = bytesWritten;
                    final long finalTotalBytes = totalBytes;
                    mainHandler.post(() ->
                            callback.onProgress(finalBytesWritten, finalTotalBytes));
                }
            }

            outputStream.flush();
        }
    }

    /**
     * 在主线程通知成功
     */
    private void notifySuccess(final String response, final HttpCallback callback) {
        if (callback != null) {
            mainHandler.post(() -> callback.onSuccess(response));
        }
    }

    /**
     * 在主线程通知失败
     */
    private void notifyFailure(final int errorCode, final String errorMessage,
                               final HttpCallback callback) {
        if (callback != null) {
            mainHandler.post(() -> callback.onFailure(errorCode, errorMessage));
        }
    }

    /**
     * HTTP 错误码定义
     */
    public static class HttpError {
        public static final int HTTP_ERROR_NETWORK = -1;    // 网络错误
        public static final int HTTP_ERROR_IO = -2;         // IO错误
        public static final int HTTP_ERROR_JSON = -3;       // JSON解析错误
        public static final int HTTP_ERROR_TIMEOUT = -4;    // 超时错误
    }
}
