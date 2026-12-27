package com.theyogeshji.boli;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;

public class GroqTest {
    static String lastBody = "", lastType = "";
    static int status = 200;
    static String reply = "";

    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
        System.out.println("ok  " + what);
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                InputStream in = x.getRequestBody();
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                for (int c; (c = in.read()) >= 0; ) o.write(c);
                lastBody = o.toString("UTF-8");
                lastType = x.getRequestHeaders().getFirst("Content-Type");
                byte[] out = reply.getBytes("UTF-8");
                x.sendResponseHeaders(status, out.length);
                x.getResponseBody().write(out);
                x.close();
            }
        });
        server.start();
        Groq.base = "http://127.0.0.1:" + server.getAddress().getPort() + "/";

        byte[] wav = Groq.wav(new byte[320]);
        check(wav.length == 364 && wav[0] == 'R' && wav[24] == (byte) 0x80 && wav[25] == 0x3E, "WAV header");
        check(Groq.silent(new byte[320]) && !Groq.silent(new byte[] { 0, 64 }), "silence detection");

        reply = " namaste \n";
        check(Groq.transcribe("k", wav, Groq.HINGLISH, "CapCut").equals("namaste"), "transcript trimmed");
        check(lastType.startsWith("multipart/form-data") && lastBody.contains("filename=\"speech.wav\"")
                && lastBody.contains("name=\"language\"") && lastBody.contains("CapCut"), "Hinglish upload fields");
        Groq.transcribe("k", wav, Groq.ENGLISH, "");
        check(!lastBody.contains("name=\"language\"") && !lastBody.contains("name=\"prompt\""), "English upload fields");

        reply = "{\"choices\":[{\"message\":{\"content\":\"<dictation>Clean.</dictation>\"}}]}";
        check(Groq.polish("k", "umm clean", Groq.HINDI, Groq.CLEAN, "").equals("Clean."), "edit reply parsed");
        check(lastBody.contains("openai\\/gpt-oss-120b") || lastBody.contains("openai/gpt-oss-120b"), "edit model sent");
        check(!Groq.needsEditing(Groq.HINDI, Groq.OFF) && Groq.needsEditing(Groq.HINGLISH, Groq.OFF), "Off style rule");

        for (int code : new int[] { 401, 429, 400 }) {
            status = code;
            reply = "{\"error\":{\"message\":\"bad file\"}}";
            try { Groq.transcribe("k", wav, Groq.ENGLISH, ""); check(false, "error " + code); }
            catch (IOException e) { check(e.getMessage().length() > 0, code + " -> " + e.getMessage()); }
        }
        server.stop(0);
    }
}
