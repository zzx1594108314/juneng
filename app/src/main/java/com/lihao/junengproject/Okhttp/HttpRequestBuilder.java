package com.lihao.junengproject.Okhttp;


import android.text.TextUtils;

import org.json.JSONObject;

import java.io.File;
import java.util.Map;

import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;

public class HttpRequestBuilder
{
    // 请求方法
    public enum Method {
        GET, POST, PUT, DELETE, PATCH
    }

    private String url;
    private Method method = Method.GET;
    private Map<String, String> headers;
    private Map<String, String> params;
    private String jsonBody;
    private File uploadFile;
    private String fileFieldName = "file";
    private Object tag;

    public HttpRequestBuilder setUrl(String url) {
        this.url = url;
        return this;
    }

    public HttpRequestBuilder setMethod(Method method) {
        this.method = method;
        return this;
    }

    public HttpRequestBuilder setHeaders(Map<String, String> headers) {
        this.headers = headers;
        return this;
    }

    public HttpRequestBuilder setParams(Map<String, String> params) {
        this.params = params;
        return this;
    }

    public HttpRequestBuilder setJsonBody(String jsonBody) {
        this.jsonBody = jsonBody;
        return this;
    }

    public HttpRequestBuilder setJsonBody(JSONObject jsonObject) {
        this.jsonBody = jsonObject != null ? jsonObject.toString() : null;
        return this;
    }

    public HttpRequestBuilder setUploadFile(File file) {
        this.uploadFile = file;
        return this;
    }

    public HttpRequestBuilder setUploadFile(File file, String fieldName) {
        this.uploadFile = file;
        this.fileFieldName = fieldName;
        return this;
    }

    public HttpRequestBuilder setTag(Object tag) {
        this.tag = tag;
        return this;
    }

    /**
     * 构建请求
     */
    public Request build() {
        if (TextUtils.isEmpty(url)) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }

        Request.Builder builder = new Request.Builder()
                .url(url)
                .tag(tag);

        // 设置请求头
        if (headers != null && !headers.isEmpty()) {
            Headers.Builder headerBuilder = new Headers.Builder();
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                headerBuilder.add(entry.getKey(), entry.getValue());
            }
            builder.headers(headerBuilder.build());
        }

        // 设置请求体
        RequestBody requestBody = buildRequestBody();
        if (requestBody != null) {
            builder.method(method.name(), requestBody);
        } else {
            builder.method(method.name(), null);
        }

        return builder.build();
    }

    /**
     * 构建请求体
     */
    private RequestBody buildRequestBody() {
        switch (method) {
            case GET:
            case DELETE:
                return null;  // GET 和 DELETE 请求通常没有请求体

            case POST:
            case PUT:
            case PATCH:
                if (uploadFile != null) {
                    return buildMultipartBody();
                } else if (!TextUtils.isEmpty(jsonBody)) {
                    return buildJsonBody();
                } else if (params != null && !params.isEmpty()) {
                    return buildFormBody();
                } else {
                    return RequestBody.create(null, new byte[0]);
                }

            default:
                return null;
        }
    }

    /**
     * 构建表单请求体
     */
    private RequestBody buildFormBody() {
        FormBody.Builder builder = new FormBody.Builder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            builder.add(entry.getKey(), entry.getValue());
        }
        return builder.build();
    }

    /**
     * 构建 JSON 请求体
     */
    private RequestBody buildJsonBody() {
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        return RequestBody.create(jsonBody, JSON);
    }

    /**
     * 构建文件上传请求体
     */
    private RequestBody buildMultipartBody() {
        MultipartBody.Builder builder = new MultipartBody.Builder()
                .setType(MultipartBody.FORM);

        // 添加表单参数
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                builder.addFormDataPart(entry.getKey(), entry.getValue());
            }
        }

        // 添加文件
        if (uploadFile != null && uploadFile.exists()) {
            MediaType contentType = getContentType(uploadFile);
            builder.addFormDataPart(
                    fileFieldName,
                    uploadFile.getName(),
                    RequestBody.create(uploadFile, contentType)
            );
        }

        return builder.build();
    }

    /**
     * 获取文件类型
     */
    private MediaType getContentType(File file) {
        String fileName = file.getName();
        if (fileName.endsWith(".png")) {
            return MediaType.parse("image/png");
        } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            return MediaType.parse("image/jpeg");
        } else if (fileName.endsWith(".gif")) {
            return MediaType.parse("image/gif");
        } else if (fileName.endsWith(".pdf")) {
            return MediaType.parse("application/pdf");
        } else if (fileName.endsWith(".txt")) {
            return MediaType.parse("text/plain");
        } else {
            return MediaType.parse("application/octet-stream");
        }
    }
}
