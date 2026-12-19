package com.pulpy.visual;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Проверка подписки Pulpy Visual. Мод без действующей подписки не рисует эффекты,
 * даже если jar-файл достался человеку не от нас: ключ и ПК проверяются на сервере.
 *
 * Это не абсолютная защита (клиентский Java-мод всегда можно разобрать), но без
 * действующего ключа, привязанного к конкретному ПК, эффекты работать не будут.
 */
public final class License {
    // Поменяй на свой домен, когда он подключится: https://pulpyvisual.ru/api/license
    private static final String URL = "https://pulpy-site.nubikpenn58.workers.dev/api/license";
    private static final long CHECK_EVERY_MS = 5 * 60_000L;   // как часто спрашивать сервер
    private static final long GRACE_MS = 2 * 60 * 60_000L;    // сколько работать без интернета на последнем известном статусе

    public enum Status { UNKNOWN, CHECKING, OK_MONTH, OK_LIFETIME, NO_KEY, EXPIRED, OTHER_DEVICE, ERROR }

    private static volatile Status status = Status.UNKNOWN;
    private static volatile String message = "";
    private static volatile long lastOk = 0;
    private static volatile long lastAttempt = 0;
    private static final AtomicBoolean busy = new AtomicBoolean(false);
    private static String key = "";
    private static String hwid;

    private License() {}

    private static Path keyFile() { return FabricLoader.getInstance().getConfigDir().resolve("pulpy_license.txt"); }
    private static Path hwidFile() { return FabricLoader.getInstance().getConfigDir().resolve("pulpy_hwid.txt"); }

    public static void load() {
        try {
            if (Files.exists(keyFile())) key = Files.readString(keyFile()).trim();
        } catch (Throwable ignored) {
        }
        try {
            if (Files.exists(hwidFile())) hwid = Files.readString(hwidFile()).trim();
            if (hwid == null || hwid.isBlank()) {
                hwid = UUID.randomUUID().toString();
                Files.writeString(hwidFile(), hwid);
            }
        } catch (Throwable t) {
            hwid = UUID.randomUUID().toString(); // хотя бы на эту сессию
        }
        if (key.isBlank()) status = Status.NO_KEY;
    }

    public static String key() { return key; }

    public static void setKey(String newKey) {
        key = newKey == null ? "" : newKey.trim().toUpperCase();
        try {
            Files.writeString(keyFile(), key);
        } catch (Throwable ignored) {
        }
        lastOk = 0; // форсируем немедленную перепроверку
        check(true);
    }

    public static Status status() { return status; }

    public static String message() { return message; }

    /** Разрешены ли визуальные функции прямо сейчас. */
    public static boolean allowed() {
        if (status == Status.OK_MONTH || status == Status.OK_LIFETIME) return true;
        // офлайн-допуск: раньше было ок, интернета сейчас может не быть, даём поиграть ещё немного
        return lastOk > 0 && System.currentTimeMillis() - lastOk < GRACE_MS;
    }

    /** Вызывать раз в тик с клиента; сама решает, когда реально стучаться в сеть. */
    public static void tick() {
        if (key.isBlank()) {
            status = Status.NO_KEY;
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastAttempt < CHECK_EVERY_MS) return;
        check(false);
    }

    private static void check(boolean force) {
        if (key.isBlank() || !busy.compareAndSet(false, true)) return;
        lastAttempt = System.currentTimeMillis();
        if (status == Status.UNKNOWN || force) status = Status.CHECKING;
        Thread t = new Thread(License::doRequest, "pulpy-license-check");
        t.setDaemon(true);
        t.start();
    }

    private static void doRequest() {
        try {
            String body = "{\"key\":\"" + esc(key) + "\",\"hwid\":\"" + esc(hwid) + "\"}";
            HttpURLConnection c = (HttpURLConnection) URI.create(URL).toURL().openConnection();
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json");
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = c.getResponseCode();
            String resp = new String((code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream()).readAllBytes(), StandardCharsets.UTF_8);
            JsonObject o = JsonParser.parseString(resp).getAsJsonObject();
            boolean ok = o.has("ok") && o.get("ok").getAsBoolean();
            String err = o.has("error") ? o.get("error").getAsString() : "";
            if (ok) {
                String st = o.get("status").getAsString();
                status = "lifetime".equals(st) ? Status.OK_LIFETIME : Status.OK_MONTH;
                message = "";
                lastOk = System.currentTimeMillis();
            } else if (err.contains("устройстве")) {
                status = Status.OTHER_DEVICE;
                message = err;
            } else if (err.toLowerCase().contains("подписка")) {
                status = Status.EXPIRED;
                message = err;
            } else {
                status = Status.ERROR;
                message = err.isBlank() ? "Неверный ключ" : err;
            }
        } catch (Throwable t) {
            // нет сети/сайт недоступен — не считаем это отзывом лицензии, просто не обновляем lastOk
            if (status == Status.CHECKING) status = Status.ERROR;
            message = "Нет связи с сайтом";
        } finally {
            busy.set(false);
        }
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
