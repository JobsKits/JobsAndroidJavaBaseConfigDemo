package com.jobs.networking;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import static org.junit.Assert.*;

public class JobsNetworkingTest {
    private static final String URL_TEXT = "https://example.invalid/resource";
    private static final byte[] DATA = "abcd".getBytes(StandardCharsets.UTF_8);
    private FakeConnection connection;
    private final JobsNetworking client = new JobsNetworking(8000, "JobsTest", url -> {
        connection = new FakeConnection(url);
        return connection;
    });

    @Test public void postRoundTripsBytesAndClosesConnection() throws Exception {
        JobsNetworking.Reply reply = client.request(URL_TEXT, "POST", DATA, "text/plain", 4);
        assertEquals(200, reply.code);
        assertEquals("text/plain", reply.header);
        assertEquals("POST", connection.getRequestMethod());
        assertEquals("text/plain", connection.getRequestProperty("Content-Type"));
        assertFalse(connection.getInstanceFollowRedirects());
        assertArrayEquals(DATA, connection.sent.toByteArray());
        assertArrayEquals(DATA, reply.body);
        assertTrue(connection.disconnected);
    }

    @Test public void headSkipsBodyAndErrorsUseErrorStream() throws Exception {
        assertEquals(0, client.request(URL_TEXT, "HEAD", null, null, 1).body.length);
        JobsNetworking failing = new JobsNetworking(8000, null, url -> {
            FakeConnection fake = new FakeConnection(url);
            fake.status = 503;
            return fake;
        });
        JobsNetworking.Reply reply = failing.request(URL_TEXT, "GET", null, null, 4);
        assertEquals(503, reply.code);
        assertArrayEquals(new byte[]{42}, reply.body);
    }

    @Test public void previewCanTruncateButDownloadsMustBeComplete() throws Exception {
        assertArrayEquals(new byte[]{97, 98}, client.preview(URL_TEXT, "GET", null, null, 2).body);
        assertThrows(JobsNetworking.LimitExceeded.class, () -> client.request(URL_TEXT, "GET", null, null, 3));
        assertTrue(connection.disconnected);
    }

    @Test public void rejectsInvalidInputBeforeOpeningConnection() {
        assertThrows(IllegalArgumentException.class, () -> client.request("http://example.invalid", "GET", null, null, 1));
        assertThrows(IllegalArgumentException.class, () -> client.request("https://user@example.invalid", "GET", null, null, 1));
        assertThrows(IllegalArgumentException.class, () -> client.request(URL_TEXT, "CONNECT", null, null, 1));
        assertThrows(IllegalArgumentException.class, () -> client.request(URL_TEXT, "GET", null, null, 0));
        assertNull(connection);
    }

    @Test public void cancelledRequestCannotPublishResultAndClosedClientCannotReopen() {
        JobsNetworking[] holder = new JobsNetworking[1];
        holder[0] = new JobsNetworking(8000, null, url -> {
            connection = new FakeConnection(url);
            connection.onRead = holder[0]::cancelAll;
            return connection;
        });
        assertThrows(InterruptedIOException.class, () -> holder[0].request(URL_TEXT, "GET", null, null, 4));
        assertTrue(connection.disconnected);
        connection = null;
        holder[0].close();
        assertThrows(IOException.class, () -> holder[0].request(URL_TEXT, "GET", null, null, 4));
        assertNull(connection);
    }

    @Test public void acceptsSecureOrLocalEndpointsOnly() {
        assertTrue(JobsWebSocket.parse("ws://192.168.1.15:8765").local);
        assertTrue(JobsWebSocket.parse("wss://172.31.0.1").local);
        assertFalse(JobsWebSocket.parse("wss://example.invalid").local);
        String[] invalid = {"ws://example.invalid", "ws://172.32.0.1", "ws://192.168.001.2",
                "wss://user@example.invalid", "wss://example.invalid/#fragment", "https://example.invalid"};
        for (String address : invalid) {
            assertThrows(IllegalArgumentException.class, () -> JobsWebSocket.parse(address));
        }
    }

    @Test public void socketForwardsTextCloseAndCancellation() {
        FakeSocket fake = new FakeSocket();
        StringBuilder events = new StringBuilder();
        JobsWebSocket session = JobsWebSocket.parse("wss://example.invalid").connect(new JobsWebSocket.Listener() {
            @Override public void onOpen() { events.append("opened"); }
            @Override public void onMessage(String text) { events.append(text); }
            @Override public void onClosed(int code, String reason) { events.append(code); }
            @Override public void onFailure(Throwable error) { events.append(error.getMessage()); }
        }, fake);
        assertTrue(session.send("out"));
        assertEquals("out", fake.last);
        fake.listener.onMessage(fake, "in");
        fake.listener.onClosing(fake, 1000, "");
        assertEquals("in1000", events.toString());
        assertTrue(fake.closed);
        session.cancel();
        assertTrue(fake.cancelled);
    }

    private static final class FakeConnection extends HttpURLConnection {
        final ByteArrayOutputStream sent = new ByteArrayOutputStream();
        boolean disconnected;
        int status = 200;
        Runnable onRead = () -> { };

        FakeConnection(URL url) { super(url); }
        @Override public void connect() { }
        @Override public void disconnect() { disconnected = true; }
        @Override public boolean usingProxy() { return false; }
        @Override public int getResponseCode() { return status; }
        @Override public String getResponseMessage() { return "Test"; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public OutputStream getOutputStream() { return sent; }
        @Override public InputStream getInputStream() {
            onRead.run();
            return new ByteArrayInputStream(DATA);
        }
        @Override public InputStream getErrorStream() { return new ByteArrayInputStream(new byte[]{42}); }
    }

    private static final class FakeSocket implements WebSocket.Factory, WebSocket {
        Request target;
        WebSocketListener listener;
        String last;
        boolean closed;
        boolean cancelled;

        @Override public WebSocket newWebSocket(Request request, WebSocketListener listener) {
            target = request;
            this.listener = listener;
            return this;
        }

        @Override public Request request() { return target; }
        @Override public long queueSize() { return 0; }
        @Override public boolean send(String text) { last = text; return true; }
        @Override public boolean send(ByteString bytes) { return false; }
        @Override public boolean close(int code, String reason) { closed = true; return true; }
        @Override public void cancel() { cancelled = true; }
    }
}
