package com.jobs.networking;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

/** 同步 HTTPS 客户端，传输应在工作线程执行。每个页面可独立持有并关闭自己的客户端。 */
public final class JobsNetworking implements Closeable {
    public static final class Reply {
        public final int code;
        public final byte[] body;
        public final String header;
        public final String message;

        private Reply(int code, byte[] body, String header, String message) {
            this.code = code;
            this.body = body;
            this.header = header == null ? "" : header;
            this.message = message == null ? "" : message;
        }
    }

    public static final class LimitExceeded extends IOException {
        private LimitExceeded(int limit) {
            super("Maximum size: " + limit + " B");
        }
    }

    interface Opener {
        HttpURLConnection open(URL url) throws IOException;
    }

    private final Set<HttpURLConnection> active = new HashSet<>();
    private final Opener opener;
    private final int timeoutMs;
    private final String userAgent;
    private boolean closed;

    public JobsNetworking() {
        this(8000, null);
    }

    public JobsNetworking(int timeoutMs, String userAgent) {
        this(timeoutMs, userAgent, url -> (HttpURLConnection) url.openConnection());
    }

    JobsNetworking(int timeoutMs, String userAgent, Opener opener) {
        if (timeoutMs <= 0) throw new IllegalArgumentException("Timeout must be positive");
        this.timeoutMs = timeoutMs;
        this.userAgent = userAgent;
        this.opener = opener;
    }

    /** 超过响应上限即失败，适用于下载等需要完整数据的场景。 */
    public Reply request(String address, String method, byte[] body, String type, int limit) throws IOException {
        return execute(address, method, body, type, limit, false);
    }

    /** 仅返回前 limit 字节，适用于展示响应摘要。 */
    public Reply preview(String address, String method, byte[] body, String type, int limit) throws IOException {
        return execute(address, method, body, type, limit, true);
    }

    private Reply execute(String address, String method, byte[] body, String type, int limit,
                          boolean truncate) throws IOException {
        if (limit <= 0) throw new IllegalArgumentException("Limit must be positive");
        switch (method) {
            case "GET", "POST", "PUT", "DELETE", "PATCH", "HEAD", "OPTIONS", "TRACE" -> { }
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
        URL url = new URL(address);
        if (!"https".equalsIgnoreCase(url.getProtocol()) || url.getUserInfo() != null || url.getHost().trim().isEmpty()) {
            throw new IllegalArgumentException("Use an HTTPS URL");
        }
        HttpURLConnection connection;
        synchronized (active) {
            if (closed) throw new IOException("Client closed");
            checkInterrupted();
            connection = opener.open(url);
            active.add(connection);
        }
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setRequestMethod(method);
            if (userAgent != null) connection.setRequestProperty("User-Agent", userAgent);
            if (body != null) {
                connection.setDoOutput(true);
                if (type != null) connection.setRequestProperty("Content-Type", type);
                connection.setFixedLengthStreamingMode(body.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body);
                }
            }
            int code = connection.getResponseCode();
            byte[] bytes = new byte[0];
            if (!"HEAD".equals(method)) {
                try (InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream()) {
                    if (stream != null) bytes = read(stream, limit, truncate);
                }
            }
            String header = connection.getContentType();
            String message = connection.getResponseMessage();
            synchronized (active) {
                if (!active.contains(connection)) throw new InterruptedIOException("Request cancelled");
            }
            checkInterrupted();
            return new Reply(code, bytes, header, message);
        } finally {
            synchronized (active) {
                active.remove(connection);
            }
            connection.disconnect();
        }
    }

    private static void checkInterrupted() throws InterruptedIOException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException("Request cancelled");
    }

    private static byte[] read(InputStream input, int limit, boolean truncate) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        while (output.size() < limit) {
            checkInterrupted();
            int count = input.read(buffer, 0, Math.min(buffer.length, limit - output.size()));
            if (count == -1) return output.toByteArray();
            output.write(buffer, 0, count);
        }
        if (!truncate && input.read() != -1) throw new LimitExceeded(limit);
        return output.toByteArray();
    }

    public void cancelAll() {
        HttpURLConnection[] connections;
        synchronized (active) {
            connections = active.toArray(new HttpURLConnection[0]);
            active.clear();
        }
        for (HttpURLConnection connection : connections) connection.disconnect();
    }

    @Override public void close() {
        synchronized (active) {
            closed = true;
        }
        cancelAll();
    }
}
