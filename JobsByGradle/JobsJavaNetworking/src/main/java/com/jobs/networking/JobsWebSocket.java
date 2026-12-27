package com.jobs.networking;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/** 文本会话。事件从网络线程回调，宿主决定权限申请时机与主线程切换。 */
public final class JobsWebSocket {
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .followRedirects(false)
            // The Dart relay negotiates client_max_window_bits, which OkHttp 4.12 rejects.
            .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                    .removeHeader("Sec-WebSocket-Extensions").build()))
            .build();

    public interface Listener {
        void onOpen();
        void onMessage(String text);
        void onClosed(int code, String reason);
        void onFailure(Throwable error);
    }

    public static final class Endpoint {
        public final boolean local;
        private final Request request;

        private Endpoint(Request request, boolean local) {
            this.request = request;
            this.local = local;
        }

        public JobsWebSocket connect(Listener listener) {
            return connect(listener, CLIENT);
        }

        JobsWebSocket connect(Listener listener, WebSocket.Factory factory) {
            return new JobsWebSocket(factory.newWebSocket(request, new WebSocketListener() {
                @Override public void onOpen(WebSocket socket, Response response) {
                    listener.onOpen();
                }

                @Override public void onMessage(WebSocket socket, String text) {
                    listener.onMessage(text);
                }

                @Override public void onClosing(WebSocket socket, int code, String reason) {
                    socket.close(1000, null);
                    listener.onClosed(code, reason);
                }

                @Override public void onFailure(WebSocket socket, Throwable error, Response response) {
                    listener.onFailure(error);
                }
            }));
        }
    }

    private final WebSocket socket;

    private JobsWebSocket(WebSocket socket) {
        this.socket = socket;
    }

    public boolean send(String message) {
        return socket.send(message);
    }

    public void cancel() {
        socket.cancel();
    }

    public static Endpoint parse(String address) {
        URI uri = URI.create(address);
        boolean local = isPrivateAddress(uri.getHost());
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getFragment() != null ||
                !("wss".equals(uri.getScheme()) || ("ws".equals(uri.getScheme()) && local))) {
            throw new IllegalArgumentException("Expected wss:// or a local IPv4 ws:// endpoint");
        }
        return new Endpoint(new Request.Builder().url(address).build(), local);
    }

    private static boolean isPrivateAddress(String host) {
        if (host == null || !host.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")) return false;
        String[] parts = host.split("\\.");
        for (String part : parts) {
            if (Integer.parseInt(part) > 255 || (part.length() > 1 && part.startsWith("0"))) return false;
        }
        int first = Integer.parseInt(parts[0]);
        int second = Integer.parseInt(parts[1]);
        return first == 10 || first == 127 || (first == 172 && second >= 16 && second <= 31) ||
                (first == 192 && second == 168) || (first == 169 && second == 254);
    }
}
