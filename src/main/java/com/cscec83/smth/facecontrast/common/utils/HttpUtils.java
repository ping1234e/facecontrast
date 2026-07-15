package com.cscec83.smth.facecontrast.common.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.validation.constraints.NotNull;
import java.io.*;
import java.net.URLEncoder;
import java.security.KeyManagementException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @description:
 * @author: yy
 * @create: 2021-12-06 09:16
 **/
@Slf4j
public class HttpUtils {
    /**
     * 使用Digest认证获取图片流（返回字节数组）
     *
     * @param url      完整的图片URL
     * @param username 用户名
     * @param password 密码
     * @return 图片字节数组
     * @throws IOException 网络异常
     */
    public static byte[] downloadImageWithDigestAuth(String url, String username, String password)
            throws IOException {
        HttpClient httpClient = wrapClient(url);

        // 第一步：发起无认证请求，获取401响应和认证参数
        HttpGet initialGet = new HttpGet(url);
        HttpResponse initialResponse = httpClient.execute(initialGet);

        // 如果直接成功（无需认证），返回图片数据
        if (initialResponse.getStatusLine().getStatusCode() == 200) {
            return EntityUtils.toByteArray(initialResponse.getEntity());
        }

        // 检查是否是401需要认证
        if (initialResponse.getStatusLine().getStatusCode() != 401) {
            throw new IOException("Unexpected response code: " +
                    initialResponse.getStatusLine().getStatusCode());
        }

        // 获取WWW-Authenticate头
        org.apache.http.Header authHeader = initialResponse.getFirstHeader("WWW-Authenticate");
        if (authHeader == null || !authHeader.getValue().startsWith("Digest")) {
            throw new IOException("Not Digest authentication");
        }

        // 解析Digest认证参数
        DigestAuthParams params = parseDigestParams(authHeader.getValue());

        // 生成Digest认证信息
        String authorization = buildDigestAuthorization(url, username, password, params, "GET");

        // 第二步：携带认证信息重新请求
        HttpGet authGet = new HttpGet(url);
        authGet.setHeader("Authorization", authorization);

        HttpResponse authResponse = httpClient.execute(authGet);

        if (authResponse.getStatusLine().getStatusCode() != 200) {
            throw new IOException("Authentication failed: " +
                    authResponse.getStatusLine().getStatusCode());
        }

        return EntityUtils.toByteArray(authResponse.getEntity());
    }

    /**
     * 使用Digest认证获取图片流（返回InputStream，调用者负责关闭）
     *
     * @param url      完整的图片URL
     * @param username 用户名
     * @param password 密码
     * @return 图片输入流
     * @throws IOException 网络异常
     */
    public static InputStream downloadImageStreamWithDigestAuth(String url, String username, String password)
            throws IOException {
        HttpClient httpClient = wrapClient(url);

        // 第一步：发起无认证请求
        HttpGet initialGet = new HttpGet(url);
        HttpResponse initialResponse = httpClient.execute(initialGet);

        if (initialResponse.getStatusLine().getStatusCode() == 200) {
            return initialResponse.getEntity().getContent();
        }

        if (initialResponse.getStatusLine().getStatusCode() != 401) {
            throw new IOException("Unexpected response code: " +
                    initialResponse.getStatusLine().getStatusCode());
        }

        org.apache.http.Header authHeader = initialResponse.getFirstHeader("WWW-Authenticate");
        if (authHeader == null || !authHeader.getValue().startsWith("Digest")) {
            throw new IOException("Not Digest authentication");
        }

        DigestAuthParams params = parseDigestParams(authHeader.getValue());
        String authorization = buildDigestAuthorization(url, username, password, params, "GET");

        HttpGet authGet = new HttpGet(url);
        authGet.setHeader("Authorization", authorization);

        HttpResponse authResponse = httpClient.execute(authGet);

        if (authResponse.getStatusLine().getStatusCode() != 200) {
            throw new IOException("Authentication failed: " +
                    authResponse.getStatusLine().getStatusCode());
        }

        return authResponse.getEntity().getContent();
    }

    /**
     * 使用Digest认证获取图片并保存为文件（字节数组方式）
     *
     * @param url        完整的图片URL
     * @param username   用户名
     * @param password   密码
     * @param outputPath 输出文件路径
     * @return 是否成功
     */
    public static boolean downloadImageWithDigestAuthToFile(String url, String username, String password,
                                                            String outputPath) {
        try {
            byte[] imageData = downloadImageWithDigestAuth(url, username, password);
            java.nio.file.Files.write(java.nio.file.Paths.get(outputPath), imageData);
            log.info("图片下载成功，保存至: {}, 大小: {} bytes", outputPath, imageData.length);
            return true;
        } catch (Exception e) {
            log.error("下载图片失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 解析Digest认证参数
     */
    private static DigestAuthParams parseDigestParams(String authHeader) {
        DigestAuthParams params = new DigestAuthParams();

        // 匹配 key="value" 或 key=value 格式
        Pattern pattern = Pattern.compile("(\\w+)=\"([^\"]+)\"|(\\w+)=([^,\\s]+)");
        Matcher matcher = pattern.matcher(authHeader);

        while (matcher.find()) {
            String key = matcher.group(1) != null ? matcher.group(1) : matcher.group(3);
            String value = matcher.group(2) != null ? matcher.group(2) : matcher.group(4);

            if (key == null || value == null) {
                continue;
            }

            switch (key) {
                case "realm":
                    params.realm = value;
                    break;
                case "nonce":
                    params.nonce = value;
                    break;
                case "qop":
                    params.qop = value;
                    break;
                case "algorithm":
                    params.algorithm = value;
                    break;
                case "opaque":
                    params.opaque = value;
                    break;
                case "domain":
                    params.domain = value;
                    break;
            }
        }

        // 默认值
        if (params.algorithm == null) {
            params.algorithm = "MD5";
        }
        if (params.qop == null) {
            params.qop = "auth";
        }

        return params;
    }

    /**
     * 构建Digest认证头
     */
    private static String buildDigestAuthorization(String uri, String username, String password,
                                                   DigestAuthParams params, String method) {
        try {
            // 计算HA1: MD5(username:realm:password)
            String ha1 = md5Hex(username + ":" + params.realm + ":" + password);

            // 计算HA2: MD5(method:uri)
            String ha2 = md5Hex(method + ":" + uri);

            // 生成cnonce (客户端随机数)
            String cnonce = generateCnonce();

            // 计算response
            String response;
            if ("auth".equals(params.qop) || "auth-int".equals(params.qop)) {
                String nc = "00000001";
                response = md5Hex(ha1 + ":" + params.nonce + ":" + nc + ":" + cnonce + ":" + params.qop + ":" + ha2);
            } else {
                response = md5Hex(ha1 + ":" + params.nonce + ":" + ha2);
            }

            // 构建Authorization头
            StringBuilder auth = new StringBuilder("Digest ");
            auth.append("username=\"").append(username).append("\", ");
            auth.append("realm=\"").append(params.realm).append("\", ");
            auth.append("nonce=\"").append(params.nonce).append("\", ");
            auth.append("uri=\"").append(uri).append("\", ");
            auth.append("response=\"").append(response).append("\"");

            if (StringUtils.isNotBlank(params.opaque)) {
                auth.append(", opaque=\"").append(params.opaque).append("\"");
            }

            if (StringUtils.isNotBlank(params.qop)) {
                auth.append(", qop=\"").append(params.qop).append("\"");
                auth.append(", nc=00000001");
                auth.append(", cnonce=\"").append(cnonce).append("\"");
            }

            return auth.toString();

        } catch (NoSuchAlgorithmException e) {
            log.error("MD5 algorithm not found", e);
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    /**
     * MD5哈希
     */
    private static String md5Hex(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(input.getBytes());
        return Hex.encodeHexString(digest);
    }

    /**
     * 生成客户端随机数
     */
    private static String generateCnonce() {
        return Long.toHexString(System.currentTimeMillis()) +
                Long.toHexString(System.nanoTime());
    }

    /**
     * Digest认证参数实体
     */
    private static class DigestAuthParams {
        String realm;
        String nonce;
        String qop;
        String algorithm;
        String opaque;
        String domain;
    }

    /**
     * get
     *
     * @param host
     * @param path
     * @param headers
     * @param querys
     * @return
     * @throws Exception
     */
    public static String get(String host, String path, Map<String, String> headers, Map<String, String> querys)
            throws Exception {
        HttpClient httpClient = wrapClient(host);
        HttpGet request = new HttpGet(buildUrl(host, path, querys));
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                log.info("request url:{},head:{},value:{}", host + path, e.getKey(), e.getValue());
                request.addHeader(e.getKey(), e.getValue());
            }
        }
        return execute(httpClient, request);
    }

    /**
     * get
     *
     * @param host
     * @param path
     * @param headers
     * @param querys
     * @return
     * @throws Exception
     */
    public static HttpResponse getResponse(String host, String path, Map<String, String> headers,
                                           Map<String, String> querys) throws Exception {
        HttpClient httpClient = wrapClient(host);
        HttpGet request = new HttpGet(buildUrl(host, path, querys));
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                log.info("request url:{},head:{},value:{}", host + path, e.getKey(), e.getValue());
                request.addHeader(e.getKey(), e.getValue());
            }
        }
        return httpClient.execute(request);
    }

    @NotNull
    private static String execute(HttpClient httpClient, HttpRequestBase request) throws IOException {
        HttpResponse response = httpClient.execute(request);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(response.getEntity().getContent()))) {
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            // in.close();
            return content.toString();
        }
    }

    /**
     * post form
     *
     * @param host
     * @param path
     * @param headers
     * @param querys
     * @param bodys
     * @return
     * @throws Exception
     */
    public static String post(String host, String path, Map<String, String> headers, Map<String, String> querys,
                              Map<String, Object> bodys) throws Exception {
        HttpClient httpClient = wrapClient(host);
        HttpPost request = new HttpPost(buildUrl(host, path, querys));
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                log.info("request url:{},head:{},value:{}", host + path, e.getKey(), e.getValue());
                request.addHeader(e.getKey(), e.getValue());
            }
        }

        if (bodys != null) {
            StringEntity entity = new StringEntity(JSONObject.toJSONString(bodys), "utf-8");
            request.setEntity(entity);
        }

        return execute(httpClient, request);
    }

    private static String buildUrl(String host, String path, Map<String, String> querys)
            throws UnsupportedEncodingException {
        StringBuilder sbUrl = new StringBuilder();
        sbUrl.append(host);
        if (!StringUtils.isBlank(path)) {
            sbUrl.append(path);
        }
        if (null != querys) {
            StringBuilder sbQuery = new StringBuilder();
            for (Map.Entry<String, String> query : querys.entrySet()) {
                if (0 < sbQuery.length()) {
                    sbQuery.append("&");
                }
                if (StringUtils.isBlank(query.getKey()) && !StringUtils.isBlank(query.getValue())) {
                    sbQuery.append(query.getValue());
                }
                if (!StringUtils.isBlank(query.getKey())) {
                    sbQuery.append(query.getKey());
                    if (!StringUtils.isBlank(query.getValue())) {
                        sbQuery.append("=");
                        sbQuery.append(URLEncoder.encode(query.getValue(), "utf-8"));
                    }
                }
            }
            if (0 < sbQuery.length()) {
                sbUrl.append("?").append(sbQuery);
            }
        }

        return sbUrl.toString();
    }

    private static HttpClient wrapClient(String host) {
        if (host.startsWith("https://")) {
            return sslClient();
        }
        return HttpClients.createDefault();
    }

    private static HttpClient sslClient() {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) {
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }}, new SecureRandom());

            SSLConnectionSocketFactory factory =
                    new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

            return HttpClients.custom().setSSLSocketFactory(factory).build();
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new RuntimeException(e);
        }
    }
}
