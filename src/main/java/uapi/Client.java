package uapi;

import okhttp3.*;
import com.google.gson.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Client {
    private final String baseUrl;
    private final String token;
    private final OkHttpClient http = new OkHttpClient();
    private final boolean disableCacheDefault;
    private volatile UapiException.ResponseMeta lastResponseMeta;

    public static class ClientOptions {
        private boolean disableCache;

        public ClientOptions disableCache(boolean disableCache) {
            this.disableCache = disableCache;
            return this;
        }
    }

    public Client(String baseUrl, String token) { this(baseUrl, token, null); }

    public Client(String baseUrl, String token, ClientOptions options) {
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.token = token;
        this.disableCacheDefault = options != null && options.disableCache;
    }

    public UapiException.ResponseMeta getLastResponseMeta() { return lastResponseMeta; }

    private static String normalizeBaseUrl(String baseUrl) {
        var normalized = baseUrl.replaceAll("/+$", "");
        return normalized.endsWith("/api/v1") ? normalized.substring(0, normalized.length() - "/api/v1".length()) : normalized;
    }

    private static Boolean coerceBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean boolValue) {
            return boolValue;
        }
        if (value instanceof Number numberValue) {
            return numberValue.doubleValue() != 0;
        }
        if (value instanceof String textValue) {
            var normalized = textValue.trim().toLowerCase();
            if ("1".equals(normalized) || "true".equals(normalized) || "yes".equals(normalized) || "on".equals(normalized)) {
                return true;
            }
            if ("0".equals(normalized) || "false".equals(normalized) || "no".equals(normalized) || "off".equals(normalized)) {
                return false;
            }
        }
        return null;
    }

    private static Boolean readDisableCache(Map<String, Object> args) {
        if (args == null) {
            return null;
        }
        if (args.containsKey("disableCache")) {
            return coerceBoolean(args.get("disableCache"));
        }
        if (args.containsKey("disable_cache")) {
            return coerceBoolean(args.get("disable_cache"));
        }
        return null;
    }

    private Map<String, Object> applyCacheControl(String method, Map<String, Object> params, Boolean disableCache) {
        if (!"GET".equalsIgnoreCase(method)) {
            return params;
        }
        if (params != null && params.containsKey("_t") && params.get("_t") != null) {
            return params;
        }
        var effectiveDisableCache = disableCache != null ? disableCache : disableCacheDefault;
        if (!effectiveDisableCache) {
            return params;
        }
        var query = params == null ? new HashMap<String, Object>() : new HashMap<>(params);
        query.put("_t", System.currentTimeMillis());
        return query;
    }

    private static String stringifyFormValue(Object value) {
        if (value instanceof Boolean boolValue) {
            return boolValue ? "true" : "false";
        }
        return String.valueOf(value);
    }

    private static void addMultipartFilePart(MultipartBody.Builder builder, String name, Object value) throws IOException {
        if (value instanceof String textValue) {
            Path path = Path.of(textValue);
            if (!Files.isRegularFile(path)) {
                throw new IOException("File not found: " + textValue);
            }
            builder.addFormDataPart(name, path.getFileName().toString(), RequestBody.create(Files.readAllBytes(path)));
            return;
        }
        if (value instanceof Path pathValue) {
            if (!Files.isRegularFile(pathValue)) {
                throw new IOException("File not found: " + pathValue);
            }
            builder.addFormDataPart(name, pathValue.getFileName().toString(), RequestBody.create(Files.readAllBytes(pathValue)));
            return;
        }
        if (value instanceof File fileValue) {
            addMultipartFilePart(builder, name, fileValue.toPath());
            return;
        }
        if (value instanceof byte[] bytesValue) {
            builder.addFormDataPart(name, "upload.bin", RequestBody.create(bytesValue));
            return;
        }
        throw new IllegalArgumentException("Unsupported multipart file value for " + name + ": " + value.getClass().getName());
    }

    private static MultipartBody buildMultipartBody(Map<String, Object> body, List<String> fileFields) throws IOException {
        MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM);
        Set<String> fileFieldSet = new HashSet<>(fileFields);
        for (var entry : body.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            if (fileFieldSet.contains(entry.getKey())) {
                addMultipartFilePart(builder, entry.getKey(), entry.getValue());
            } else {
                builder.addFormDataPart(entry.getKey(), stringifyFormValue(entry.getValue()));
            }
        }
        return builder.build();
    }

    private Object request(String method, String path, Map<String, Object> params, Object body, Boolean disableCache, boolean multipart, List<String> fileFields, String responseKind) throws UapiException, IOException {
        params = applyCacheControl(method, params, disableCache);
        HttpUrl.Builder url = HttpUrl.parse(baseUrl + path).newBuilder();
        if (params != null) for (var e: params.entrySet()) url.addQueryParameter(e.getKey(), String.valueOf(e.getValue()));
        RequestBody reqBody = null;
        if (multipart) {
            reqBody = buildMultipartBody(body instanceof Map<?, ?> bodyMap ? (Map<String, Object>) bodyMap : new HashMap<>(), fileFields);
        } else if (body != null) {
            reqBody = RequestBody.create(MediaType.parse("application/json"), new Gson().toJson(body));
        }
        Request.Builder req = new Request.Builder().url(url.build());
        req.method(method, reqBody);
        if (token != null && !token.isEmpty()) req.addHeader("Authorization", "Bearer " + token);
        Response resp = http.newCall(req.build()).execute();
        String ct = resp.header("content-type", "");
        byte[] raw = resp.body() == null ? new byte[0] : resp.body().bytes();
        String text = new String(raw, StandardCharsets.UTF_8);
        lastResponseMeta = UapiException.extractMeta(resp.headers());
        if (!resp.isSuccessful()) throw UapiException.map(resp.code(), text, resp.headers());
        if (ct.contains("application/json")) return new Gson().fromJson(text, Object.class);
        if ("arrayBuffer".equals(responseKind)) return raw;
        return text;
    }
    public AiAndModelsApi aiAndModels() { return new AiAndModelsApi(); }
    public class AiAndModelsApi {
        public Object getAiModels(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("q")) q.put("q", args.get("q"));
            if ("query".equals("query") && args != null && args.containsKey("provider")) q.put("provider", args.get("provider"));
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if ("query".equals("query") && args != null && args.containsKey("modality")) q.put("modality", args.get("modality"));
            if ("query".equals("query") && args != null && args.containsKey("capability")) q.put("capability", args.get("capability"));
            if ("query".equals("query") && args != null && args.containsKey("sort")) q.put("sort", args.get("sort"));
            if ("query".equals("query") && args != null && args.containsKey("order")) q.put("order", args.get("order"));
            if ("query".equals("query") && args != null && args.containsKey("page")) q.put("page", args.get("page"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/ai/models";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public BillingApi billing() { return new BillingApi(); }
    public class BillingApi {
        public Object getBillingBalance(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/billing/balance";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public ClipzyZaiXianJianTieBanApi clipzyZaiXianJianTieBan() { return new ClipzyZaiXianJianTieBanApi(); }
    public class ClipzyZaiXianJianTieBanApi {
        public Object getClipzyGet(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("id")) q.put("id", args.get("id"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/api/get";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getClipzyRaw(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("path".equals("query") && args != null && args.containsKey("id")) q.put("id", args.get("id"));
            if ("query".equals("query") && args != null && args.containsKey("key")) q.put("key", args.get("key"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/api/raw/{id}";
            if (args != null && args.containsKey("id")) path = path.replace("{" + "id" + "}", String.valueOf(args.get("id")));
            String responseKind = "text";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postClipzyStore(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("compressedData")) body.put("compressedData", args.get("compressedData"));
            if (args != null && args.containsKey("ttl")) body.put("ttl", args.get("ttl"));
            String path = "/api/v1/api/store";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public ConvertApi convert() { return new ConvertApi(); }
    public class ConvertApi {
        public Object getConvertUnixtime(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("time")) q.put("time", args.get("time"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/convert/unixtime";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postConvertJson(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("content")) body.put("content", args.get("content"));
            String path = "/api/v1/convert/json";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public DailyApi daily() { return new DailyApi(); }
    public class DailyApi {
        public Object getDailyNewsImage(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/daily/news-image";
            String responseKind = "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getDailyWord(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("lang")) q.put("lang", args.get("lang"));
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("count")) q.put("count", args.get("count"));
            if ("query".equals("query") && args != null && args.containsKey("date")) q.put("date", args.get("date"));
            if ("query".equals("query") && args != null && args.containsKey("seed")) q.put("seed", args.get("seed"));
            if ("query".equals("query") && args != null && args.containsKey("example")) q.put("example", args.get("example"));
            if ("query".equals("query") && args != null && args.containsKey("phonetic")) q.put("phonetic", args.get("phonetic"));
            if ("query".equals("query") && args != null && args.containsKey("define")) q.put("define", args.get("define"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/daily/word";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public DictionaryApi dictionary() { return new DictionaryApi(); }
    public class DictionaryApi {
        public Object getDictionaryAudio(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("word")) q.put("word", args.get("word"));
            if ("query".equals("query") && args != null && args.containsKey("accent")) q.put("accent", args.get("accent"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/dictionary/audio";
            String responseKind = "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getDictionaryLookup(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("word")) q.put("word", args.get("word"));
            if ("query".equals("query") && args != null && args.containsKey("lang")) q.put("lang", args.get("lang"));
            if ("query".equals("query") && args != null && args.containsKey("engine")) q.put("engine", args.get("engine"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/dictionary/lookup";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getDictionarySuggest(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("q")) q.put("q", args.get("q"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/dictionary/suggest";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public FoodApi food() { return new FoodApi(); }
    public class FoodApi {
        public Object getFoodIngredient(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("keyword")) q.put("keyword", args.get("keyword"));
            if ("query".equals("query") && args != null && args.containsKey("page")) q.put("page", args.get("page"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/food/ingredient";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getFoodIngredientDetail(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("name")) q.put("name", args.get("name"));
            if ("query".equals("query") && args != null && args.containsKey("code")) q.put("code", args.get("code"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/food/ingredient/detail";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getFoodRecipe(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("keyword")) q.put("keyword", args.get("keyword"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/food/recipe";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getFoodRecipeDetail(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("id")) q.put("id", args.get("id"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/food/recipe/detail";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public GameApi game() { return new GameApi(); }
    public class GameApi {
        public Object getGameEpicFree(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/epic-free";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftBedrockstatus(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("server")) q.put("server", args.get("server"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/bedrockstatus";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftHistoryid(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("name")) q.put("name", args.get("name"));
            if ("query".equals("query") && args != null && args.containsKey("uuid")) q.put("uuid", args.get("uuid"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/historyid";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftMods(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("query")) q.put("query", args.get("query"));
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if ("query".equals("query") && args != null && args.containsKey("enrich")) q.put("enrich", args.get("enrich"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/mods";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftServerstatus(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("server")) q.put("server", args.get("server"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/serverstatus";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftUserinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("username")) q.put("username", args.get("username"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/userinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameMinecraftVersion(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/minecraft/version";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameSteamServers(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("appid")) q.put("appid", args.get("appid"));
            if ("query".equals("query") && args != null && args.containsKey("name")) q.put("name", args.get("name"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/steam/servers";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGameSteamSummary(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("steamid")) q.put("steamid", args.get("steamid"));
            if ("query".equals("query") && args != null && args.containsKey("id")) q.put("id", args.get("id"));
            if ("query".equals("query") && args != null && args.containsKey("id3")) q.put("id3", args.get("id3"));
            if ("query".equals("query") && args != null && args.containsKey("key")) q.put("key", args.get("key"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/game/steam/summary";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public ImageApi image() { return new ImageApi(); }
    public class ImageApi {
        public Object getAvatarGravatar(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("email")) q.put("email", args.get("email"));
            if ("query".equals("query") && args != null && args.containsKey("hash")) q.put("hash", args.get("hash"));
            if ("query".equals("query") && args != null && args.containsKey("s")) q.put("s", args.get("s"));
            if ("query".equals("query") && args != null && args.containsKey("d")) q.put("d", args.get("d"));
            if ("query".equals("query") && args != null && args.containsKey("r")) q.put("r", args.get("r"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/avatar/gravatar";
            String responseKind = "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getImageBingDaily(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("date")) q.put("date", args.get("date"));
            if ("query".equals("query") && args != null && args.containsKey("random")) q.put("random", args.get("random"));
            if ("query".equals("query") && args != null && args.containsKey("resolution")) q.put("resolution", args.get("resolution"));
            if ("query".equals("query") && args != null && args.containsKey("market")) q.put("market", args.get("market"));
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/image/bing-daily";
            String responseKind = args != null && "json".equals(String.valueOf(args.get("format"))) ? "json" : "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getImageBingDailyHistory(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("date")) q.put("date", args.get("date"));
            if ("query".equals("query") && args != null && args.containsKey("resolution")) q.put("resolution", args.get("resolution"));
            if ("query".equals("query") && args != null && args.containsKey("page")) q.put("page", args.get("page"));
            if ("query".equals("query") && args != null && args.containsKey("page_size")) q.put("page_size", args.get("page_size"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/image/bing-daily/history";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getImageMotou(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("qq")) q.put("qq", args.get("qq"));
            if ("query".equals("query") && args != null && args.containsKey("bg_color")) q.put("bg_color", args.get("bg_color"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/image/motou";
            String responseKind = "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getImageQrcode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("text")) q.put("text", args.get("text"));
            if ("query".equals("query") && args != null && args.containsKey("size")) q.put("size", args.get("size"));
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if ("query".equals("query") && args != null && args.containsKey("transparent")) q.put("transparent", args.get("transparent"));
            if ("query".equals("query") && args != null && args.containsKey("fgcolor")) q.put("fgcolor", args.get("fgcolor"));
            if ("query".equals("query") && args != null && args.containsKey("bgcolor")) q.put("bgcolor", args.get("bgcolor"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/image/qrcode";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getImageTobase64(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("url")) q.put("url", args.get("url"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/image/tobase64";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postImageCompress(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("level")) q.put("level", args.get("level"));
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            String path = "/api/v1/image/compress";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageDecode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("width")) q.put("width", args.get("width"));
            if ("query".equals("query") && args != null && args.containsKey("height")) q.put("height", args.get("height"));
            if ("query".equals("query") && args != null && args.containsKey("max_width")) q.put("max_width", args.get("max_width"));
            if ("query".equals("query") && args != null && args.containsKey("max_height")) q.put("max_height", args.get("max_height"));
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if ("query".equals("query") && args != null && args.containsKey("color_mode")) q.put("color_mode", args.get("color_mode"));
            if ("query".equals("query") && args != null && args.containsKey("fit")) q.put("fit", args.get("fit"));
            if ("query".equals("query") && args != null && args.containsKey("background")) q.put("background", args.get("background"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/image/decode";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageFrombase64(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("imageData")) body.put("imageData", args.get("imageData"));
            String path = "/api/v1/image/frombase64";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postImageMatting(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("background_color")) body.put("background_color", args.get("background_color"));
            if (args != null && args.containsKey("feather_px")) body.put("feather_px", args.get("feather_px"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_base64")) body.put("image_base64", args.get("image_base64"));
            if (args != null && args.containsKey("image_name")) body.put("image_name", args.get("image_name"));
            if (args != null && args.containsKey("jpeg_quality")) body.put("jpeg_quality", args.get("jpeg_quality"));
            if (args != null && args.containsKey("model")) body.put("model", args.get("model"));
            if (args != null && args.containsKey("out_format")) body.put("out_format", args.get("out_format"));
            if (args != null && args.containsKey("output")) body.put("output", args.get("output"));
            if (args != null && args.containsKey("threshold")) body.put("threshold", args.get("threshold"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/image/matting";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageMotou(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("bg_color")) body.put("bg_color", args.get("bg_color"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_url")) body.put("image_url", args.get("image_url"));
            String path = "/api/v1/image/motou";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageNsfw(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/image/nsfw";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageOcr(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("enable_cls")) body.put("enable_cls", args.get("enable_cls"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_base64")) body.put("image_base64", args.get("image_base64"));
            if (args != null && args.containsKey("image_name")) body.put("image_name", args.get("image_name"));
            if (args != null && args.containsKey("need_location")) body.put("need_location", args.get("need_location"));
            if (args != null && args.containsKey("return_markdown")) body.put("return_markdown", args.get("return_markdown"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/image/ocr";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postImageSpeechless(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("bottom_text")) body.put("bottom_text", args.get("bottom_text"));
            if (args != null && args.containsKey("top_text")) body.put("top_text", args.get("top_text"));
            String path = "/api/v1/image/speechless";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postImageSvg(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if ("query".equals("query") && args != null && args.containsKey("width")) q.put("width", args.get("width"));
            if ("query".equals("query") && args != null && args.containsKey("height")) q.put("height", args.get("height"));
            if ("query".equals("query") && args != null && args.containsKey("quality")) q.put("quality", args.get("quality"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            String path = "/api/v1/image/svg";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
    }
    public MiscApi misc() { return new MiscApi(); }
    public class MiscApi {
        public Object getHistoryProgrammer(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("month")) q.put("month", args.get("month"));
            if ("query".equals("query") && args != null && args.containsKey("day")) q.put("day", args.get("day"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/history/programmer";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getHistoryProgrammerToday(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/history/programmer/today";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscDistrict(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("keywords")) q.put("keywords", args.get("keywords"));
            if ("query".equals("query") && args != null && args.containsKey("adcode")) q.put("adcode", args.get("adcode"));
            if ("query".equals("query") && args != null && args.containsKey("lat")) q.put("lat", args.get("lat"));
            if ("query".equals("query") && args != null && args.containsKey("lng")) q.put("lng", args.get("lng"));
            if ("query".equals("query") && args != null && args.containsKey("level")) q.put("level", args.get("level"));
            if ("query".equals("query") && args != null && args.containsKey("country")) q.put("country", args.get("country"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/district";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscHolidayCalendar(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("date")) q.put("date", args.get("date"));
            if ("query".equals("query") && args != null && args.containsKey("month")) q.put("month", args.get("month"));
            if ("query".equals("query") && args != null && args.containsKey("year")) q.put("year", args.get("year"));
            if ("query".equals("query") && args != null && args.containsKey("timezone")) q.put("timezone", args.get("timezone"));
            if ("query".equals("query") && args != null && args.containsKey("holiday_type")) q.put("holiday_type", args.get("holiday_type"));
            if ("query".equals("query") && args != null && args.containsKey("region")) q.put("region", args.get("region"));
            if ("query".equals("query") && args != null && args.containsKey("include_nearby")) q.put("include_nearby", args.get("include_nearby"));
            if ("query".equals("query") && args != null && args.containsKey("nearby_limit")) q.put("nearby_limit", args.get("nearby_limit"));
            if ("query".equals("query") && args != null && args.containsKey("exclude_past")) q.put("exclude_past", args.get("exclude_past"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/holiday-calendar";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscHotboard(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if ("query".equals("query") && args != null && args.containsKey("time")) q.put("time", args.get("time"));
            if ("query".equals("query") && args != null && args.containsKey("keyword")) q.put("keyword", args.get("keyword"));
            if ("query".equals("query") && args != null && args.containsKey("time_start")) q.put("time_start", args.get("time_start"));
            if ("query".equals("query") && args != null && args.containsKey("time_end")) q.put("time_end", args.get("time_end"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/hotboard";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscLunartime(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("ts")) q.put("ts", args.get("ts"));
            if ("query".equals("query") && args != null && args.containsKey("timezone")) q.put("timezone", args.get("timezone"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/lunartime";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscMovieBoxOffice(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/movie-box-office";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscMovieRatingRank(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("channel")) q.put("channel", args.get("channel"));
            if ("query".equals("query") && args != null && args.containsKey("platform")) q.put("platform", args.get("platform"));
            if ("query".equals("query") && args != null && args.containsKey("limit")) q.put("limit", args.get("limit"));
            if ("query".equals("query") && args != null && args.containsKey("period")) q.put("period", args.get("period"));
            if ("query".equals("query") && args != null && args.containsKey("date")) q.put("date", args.get("date"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/movie-rating-rank";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscPhoneinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("phone")) q.put("phone", args.get("phone"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/phoneinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscRandomnumber(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("min")) q.put("min", args.get("min"));
            if ("query".equals("query") && args != null && args.containsKey("max")) q.put("max", args.get("max"));
            if ("query".equals("query") && args != null && args.containsKey("count")) q.put("count", args.get("count"));
            if ("query".equals("query") && args != null && args.containsKey("allow_repeat")) q.put("allow_repeat", args.get("allow_repeat"));
            if ("query".equals("query") && args != null && args.containsKey("allow_decimal")) q.put("allow_decimal", args.get("allow_decimal"));
            if ("query".equals("query") && args != null && args.containsKey("decimal_places")) q.put("decimal_places", args.get("decimal_places"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/randomnumber";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscTimestamp(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("ts")) q.put("ts", args.get("ts"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/timestamp";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscTrackingCarriers(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/tracking/carriers";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscTrackingDetect(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("tracking_number")) q.put("tracking_number", args.get("tracking_number"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/tracking/detect";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscTrackingQuery(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("tracking_number")) q.put("tracking_number", args.get("tracking_number"));
            if ("query".equals("query") && args != null && args.containsKey("carrier_code")) q.put("carrier_code", args.get("carrier_code"));
            if ("query".equals("query") && args != null && args.containsKey("phone")) q.put("phone", args.get("phone"));
            if ("query".equals("query") && args != null && args.containsKey("refresh")) q.put("refresh", args.get("refresh"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/tracking/query";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscWeather(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("city")) q.put("city", args.get("city"));
            if ("query".equals("query") && args != null && args.containsKey("adcode")) q.put("adcode", args.get("adcode"));
            if ("query".equals("query") && args != null && args.containsKey("extended")) q.put("extended", args.get("extended"));
            if ("query".equals("query") && args != null && args.containsKey("forecast")) q.put("forecast", args.get("forecast"));
            if ("query".equals("query") && args != null && args.containsKey("hourly")) q.put("hourly", args.get("hourly"));
            if ("query".equals("query") && args != null && args.containsKey("minutely")) q.put("minutely", args.get("minutely"));
            if ("query".equals("query") && args != null && args.containsKey("indices")) q.put("indices", args.get("indices"));
            if ("query".equals("query") && args != null && args.containsKey("lang")) q.put("lang", args.get("lang"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/weather";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscWeatherHistory(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("city")) q.put("city", args.get("city"));
            if ("query".equals("query") && args != null && args.containsKey("adcode")) q.put("adcode", args.get("adcode"));
            if ("query".equals("query") && args != null && args.containsKey("start_date")) q.put("start_date", args.get("start_date"));
            if ("query".equals("query") && args != null && args.containsKey("end_date")) q.put("end_date", args.get("end_date"));
            if ("query".equals("query") && args != null && args.containsKey("days")) q.put("days", args.get("days"));
            if ("query".equals("query") && args != null && args.containsKey("lang")) q.put("lang", args.get("lang"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/weather/history";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getMiscWorldtime(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("city")) q.put("city", args.get("city"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/misc/worldtime";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postMiscDateDiff(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("end_date")) body.put("end_date", args.get("end_date"));
            if (args != null && args.containsKey("format")) body.put("format", args.get("format"));
            if (args != null && args.containsKey("start_date")) body.put("start_date", args.get("start_date"));
            String path = "/api/v1/misc/date-diff";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public NetworkApi network() { return new NetworkApi(); }
    public class NetworkApi {
        public Object getNetworkDns(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("domain")) q.put("domain", args.get("domain"));
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/dns";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkIcp(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("domain")) q.put("domain", args.get("domain"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/icp";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkIpinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("ip")) q.put("ip", args.get("ip"));
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/ipinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkMyip(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/myip";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkPing(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("host")) q.put("host", args.get("host"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/ping";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkPingmyip(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/pingmyip";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkPortscan(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("host")) q.put("host", args.get("host"));
            if ("query".equals("query") && args != null && args.containsKey("port")) q.put("port", args.get("port"));
            if ("query".equals("query") && args != null && args.containsKey("protocol")) q.put("protocol", args.get("protocol"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/portscan";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkUrlstatus(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("url")) q.put("url", args.get("url"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/urlstatus";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkWhois(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("domain")) q.put("domain", args.get("domain"));
            if ("query".equals("query") && args != null && args.containsKey("format")) q.put("format", args.get("format"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/whois";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getNetworkWxdomain(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("domain")) q.put("domain", args.get("domain"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/network/wxdomain";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public PoemApi poem() { return new PoemApi(); }
    public class PoemApi {
        public Object getSaying(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSayingDaily(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("tag")) q.put("tag", args.get("tag"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying/daily";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSayingList(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying/list";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSayingMoment(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("tag")) q.put("tag", args.get("tag"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying/moment";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSayingRandom(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("mode")) q.put("mode", args.get("mode"));
            if ("query".equals("query") && args != null && args.containsKey("scene")) q.put("scene", args.get("scene"));
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("tag")) q.put("tag", args.get("tag"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying/random";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSayingRecommend(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("scene")) q.put("scene", args.get("scene"));
            if ("query".equals("query") && args != null && args.containsKey("source")) q.put("source", args.get("source"));
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("tag")) q.put("tag", args.get("tag"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/saying/recommend";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postSayingMatch(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("category")) body.put("category", args.get("category"));
            if (args != null && args.containsKey("limit")) body.put("limit", args.get("limit"));
            if (args != null && args.containsKey("source")) body.put("source", args.get("source"));
            if (args != null && args.containsKey("tag")) body.put("tag", args.get("tag"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/saying/match";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public RandomApi random() { return new RandomApi(); }
    public class RandomApi {
        public Object getAnswerbookAsk(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("question")) q.put("question", args.get("question"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/answerbook/ask";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getRandomImage(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("category")) q.put("category", args.get("category"));
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/random/image";
            String responseKind = "arrayBuffer";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getRandomString(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("length")) q.put("length", args.get("length"));
            if ("query".equals("query") && args != null && args.containsKey("type")) q.put("type", args.get("type"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/random/string";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postAnswerbookAsk(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("question")) body.put("question", args.get("question"));
            String path = "/api/v1/answerbook/ask";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public SocialApi social() { return new SocialApi(); }
    public class SocialApi {
        public Object getGithubRepo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("repo")) q.put("repo", args.get("repo"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/github/repo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getGithubUser(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("user")) q.put("user", args.get("user"));
            if ("query".equals("query") && args != null && args.containsKey("activity")) q.put("activity", args.get("activity"));
            if ("query".equals("query") && args != null && args.containsKey("activity_scope")) q.put("activity_scope", args.get("activity_scope"));
            if ("query".equals("query") && args != null && args.containsKey("org")) q.put("org", args.get("org"));
            if ("query".equals("query") && args != null && args.containsKey("pinned")) q.put("pinned", args.get("pinned"));
            if ("query".equals("query") && args != null && args.containsKey("repos")) q.put("repos", args.get("repos"));
            if ("query".equals("query") && args != null && args.containsKey("repos_limit")) q.put("repos_limit", args.get("repos_limit"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/github/user";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialBilibiliArchives(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("mid")) q.put("mid", args.get("mid"));
            if ("query".equals("query") && args != null && args.containsKey("keywords")) q.put("keywords", args.get("keywords"));
            if ("query".equals("query") && args != null && args.containsKey("orderby")) q.put("orderby", args.get("orderby"));
            if ("query".equals("query") && args != null && args.containsKey("ps")) q.put("ps", args.get("ps"));
            if ("query".equals("query") && args != null && args.containsKey("pn")) q.put("pn", args.get("pn"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/bilibili/archives";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialBilibiliLiveroom(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("mid")) q.put("mid", args.get("mid"));
            if ("query".equals("query") && args != null && args.containsKey("room_id")) q.put("room_id", args.get("room_id"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/bilibili/liveroom";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialBilibiliReplies(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("oid")) q.put("oid", args.get("oid"));
            if ("query".equals("query") && args != null && args.containsKey("sort")) q.put("sort", args.get("sort"));
            if ("query".equals("query") && args != null && args.containsKey("ps")) q.put("ps", args.get("ps"));
            if ("query".equals("query") && args != null && args.containsKey("pn")) q.put("pn", args.get("pn"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/bilibili/replies";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialBilibiliUserinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("uid")) q.put("uid", args.get("uid"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/bilibili/userinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialBilibiliVideoinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("aid")) q.put("aid", args.get("aid"));
            if ("query".equals("query") && args != null && args.containsKey("bvid")) q.put("bvid", args.get("bvid"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/bilibili/videoinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialQqGroupinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("group_id")) q.put("group_id", args.get("group_id"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/qq/groupinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getSocialQqUserinfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("qq")) q.put("qq", args.get("qq"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/social/qq/userinfo";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public StatusApi status() { return new StatusApi(); }
    public class StatusApi {
        public Object getStatusInfo(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/status/info";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getStatusOverview(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("days")) q.put("days", args.get("days"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/status/overview";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getStatusRatelimit(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("header".equals("query") && args != null && args.containsKey("Authorization")) q.put("Authorization", args.get("Authorization"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/status/ratelimit";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getStatusUsage(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("path")) q.put("path", args.get("path"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/status/usage";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public TextApi text() { return new TextApi(); }
    public class TextApi {
        public Object getTextMd5(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("text")) q.put("text", args.get("text"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/text/md5";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextAesDecrypt(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("key")) body.put("key", args.get("key"));
            if (args != null && args.containsKey("nonce")) body.put("nonce", args.get("nonce"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/aes/decrypt";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextAesDecryptAdvanced(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("iv")) body.put("iv", args.get("iv"));
            if (args != null && args.containsKey("key")) body.put("key", args.get("key"));
            if (args != null && args.containsKey("mode")) body.put("mode", args.get("mode"));
            if (args != null && args.containsKey("padding")) body.put("padding", args.get("padding"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/aes/decrypt-advanced";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextAesEncrypt(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("key")) body.put("key", args.get("key"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/aes/encrypt";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextAesEncryptAdvanced(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("iv")) body.put("iv", args.get("iv"));
            if (args != null && args.containsKey("key")) body.put("key", args.get("key"));
            if (args != null && args.containsKey("mode")) body.put("mode", args.get("mode"));
            if (args != null && args.containsKey("output_format")) body.put("output_format", args.get("output_format"));
            if (args != null && args.containsKey("padding")) body.put("padding", args.get("padding"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/aes/encrypt-advanced";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextAnalyze(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/analyze";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextBase64Decode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/base64/decode";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextBase64Encode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/base64/encode";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextConvert(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("from")) body.put("from", args.get("from"));
            if (args != null && args.containsKey("options")) body.put("options", args.get("options"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            if (args != null && args.containsKey("to")) body.put("to", args.get("to"));
            String path = "/api/v1/text/convert";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextMarkdownToHtml(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("format")) body.put("format", args.get("format"));
            if (args != null && args.containsKey("sanitize")) body.put("sanitize", args.get("sanitize"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/markdown-to-html";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextMarkdownToPdf(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("paper_size")) body.put("paper_size", args.get("paper_size"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            if (args != null && args.containsKey("theme")) body.put("theme", args.get("theme"));
            String path = "/api/v1/text/markdown-to-pdf";
            String responseKind = "arrayBuffer";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextMd5(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/md5";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTextMd5Verify(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("hash")) body.put("hash", args.get("hash"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/md5/verify";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public TranslateApi translate() { return new TranslateApi(); }
    public class TranslateApi {
        public Object getAiTranslateLanguages(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/ai/translate/languages";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postAiTranslate(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("target_lang")) q.put("target_lang", args.get("target_lang"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("context")) body.put("context", args.get("context"));
            if (args != null && args.containsKey("preserve_format")) body.put("preserve_format", args.get("preserve_format"));
            if (args != null && args.containsKey("source_lang")) body.put("source_lang", args.get("source_lang"));
            if (args != null && args.containsKey("style")) body.put("style", args.get("style"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/ai/translate";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTranslateStream(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("from_lang")) body.put("from_lang", args.get("from_lang"));
            if (args != null && args.containsKey("query")) body.put("query", args.get("query"));
            if (args != null && args.containsKey("to_lang")) body.put("to_lang", args.get("to_lang"));
            if (args != null && args.containsKey("tone")) body.put("tone", args.get("tone"));
            String path = "/api/v1/translate/stream";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postTranslateText(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("to_lang")) q.put("to_lang", args.get("to_lang"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/translate/text";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public WebparseApi webparse() { return new WebparseApi(); }
    public class WebparseApi {
        public Object getWebTomarkdownAsyncStatus(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("path".equals("query") && args != null && args.containsKey("task_id")) q.put("task_id", args.get("task_id"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/web/tomarkdown/async/{task_id}";
            if (args != null && args.containsKey("task_id")) path = path.replace("{" + "task_id" + "}", String.valueOf(args.get("task_id")));
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getWebparseExtractimages(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("url")) q.put("url", args.get("url"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/webparse/extractimages";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object getWebparseMetadata(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("url")) q.put("url", args.get("url"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/webparse/metadata";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postWebTomarkdownAsync(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("url")) q.put("url", args.get("url"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/web/tomarkdown/async";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public DaiMaZhiXingApi daiMaZhiXing() { return new DaiMaZhiXingApi(); }
    public class DaiMaZhiXingApi {
        public Object postExecutionRun(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("code")) body.put("code", args.get("code"));
            if (args != null && args.containsKey("language")) body.put("language", args.get("language"));
            if (args != null && args.containsKey("network")) body.put("network", args.get("network"));
            if (args != null && args.containsKey("packs")) body.put("packs", args.get("packs"));
            if (args != null && args.containsKey("stdin")) body.put("stdin", args.get("stdin"));
            if (args != null && args.containsKey("timeout_ms")) body.put("timeout_ms", args.get("timeout_ms"));
            String path = "/api/v1/execution/run";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public MinGanCiShiBieApi minGanCiShiBie() { return new MinGanCiShiBieApi(); }
    public class MinGanCiShiBieApi {
        public Object getSensitiveWordAnalyzeQuery(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if ("query".equals("query") && args != null && args.containsKey("keyword")) q.put("keyword", args.get("keyword"));
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/sensitive-word/analyze-query";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postSensitiveWordAnalyze(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("keyword")) body.put("keyword", args.get("keyword"));
            if (args != null && args.containsKey("keywords")) body.put("keywords", args.get("keywords"));
            String path = "/api/v1/sensitive-word/analyze";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postSensitiveWordQuickCheck(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("text")) body.put("text", args.get("text"));
            String path = "/api/v1/text/profanitycheck";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public ZhiNengSouSuoApi zhiNengSouSuo() { return new ZhiNengSouSuoApi(); }
    public class ZhiNengSouSuoApi {
        public Object getSearchEngines(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            String path = "/api/v1/search/engines";
            String responseKind = "json";
            return request("GET", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
        public Object postSearchAggregate(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("fetch_full")) body.put("fetch_full", args.get("fetch_full"));
            if (args != null && args.containsKey("filetype")) body.put("filetype", args.get("filetype"));
            if (args != null && args.containsKey("query")) body.put("query", args.get("query"));
            if (args != null && args.containsKey("site")) body.put("site", args.get("site"));
            if (args != null && args.containsKey("sort")) body.put("sort", args.get("sort"));
            if (args != null && args.containsKey("time_range")) body.put("time_range", args.get("time_range"));
            String path = "/api/v1/search/aggregate";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
    public ShuiYinYuAigcBiaoShiApi shuiYinYuAigcBiaoShi() { return new ShuiYinYuAigcBiaoShiApi(); }
    public class ShuiYinYuAigcBiaoShiApi {
        public Object postWatermarkDecode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("ecc")) body.put("ecc", args.get("ecc"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_base64")) body.put("image_base64", args.get("image_base64"));
            if (args != null && args.containsKey("model_type")) body.put("model_type", args.get("model_type"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/watermark/decode";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postWatermarkEmbed(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("ecc")) body.put("ecc", args.get("ecc"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_base64")) body.put("image_base64", args.get("image_base64"));
            if (args != null && args.containsKey("jpeg_quality")) body.put("jpeg_quality", args.get("jpeg_quality"));
            if (args != null && args.containsKey("model_type")) body.put("model_type", args.get("model_type"));
            if (args != null && args.containsKey("out_format")) body.put("out_format", args.get("out_format"));
            if (args != null && args.containsKey("payload")) body.put("payload", args.get("payload"));
            if (args != null && args.containsKey("strength")) body.put("strength", args.get("strength"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            String path = "/api/v1/watermark/embed";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postWatermarkLabel(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("content_producer")) body.put("content_producer", args.get("content_producer"));
            if (args != null && args.containsKey("content_propagator")) body.put("content_propagator", args.get("content_propagator"));
            if (args != null && args.containsKey("embed_watermark")) body.put("embed_watermark", args.get("embed_watermark"));
            if (args != null && args.containsKey("explicit_height_ratio")) body.put("explicit_height_ratio", args.get("explicit_height_ratio"));
            if (args != null && args.containsKey("explicit_label")) body.put("explicit_label", args.get("explicit_label"));
            if (args != null && args.containsKey("explicit_position")) body.put("explicit_position", args.get("explicit_position"));
            if (args != null && args.containsKey("explicit_text")) body.put("explicit_text", args.get("explicit_text"));
            if (args != null && args.containsKey("file")) body.put("file", args.get("file"));
            if (args != null && args.containsKey("image_base64")) body.put("image_base64", args.get("image_base64"));
            if (args != null && args.containsKey("jpeg_quality")) body.put("jpeg_quality", args.get("jpeg_quality"));
            if (args != null && args.containsKey("label")) body.put("label", args.get("label"));
            if (args != null && args.containsKey("out_format")) body.put("out_format", args.get("out_format"));
            if (args != null && args.containsKey("produce_id")) body.put("produce_id", args.get("produce_id"));
            if (args != null && args.containsKey("propagate_id")) body.put("propagate_id", args.get("propagate_id"));
            if (args != null && args.containsKey("skip_metadata")) body.put("skip_metadata", args.get("skip_metadata"));
            if (args != null && args.containsKey("url")) body.put("url", args.get("url"));
            if (args != null && args.containsKey("watermark_payload")) body.put("watermark_payload", args.get("watermark_payload"));
            String path = "/api/v1/watermark/label";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, true, Arrays.asList("file"), responseKind);
        }
        public Object postWatermarkProducerCode(Map<String, Object> args) throws Exception {
            Map<String, Object> q = new HashMap<>();
            Map<String, Object> body = new HashMap<>();
            Boolean disableCache = readDisableCache(args);
            if (args != null && args.containsKey("_t")) q.put("_t", args.get("_t"));
            if (args != null && args.containsKey("binding")) body.put("binding", args.get("binding"));
            if (args != null && args.containsKey("code")) body.put("code", args.get("code"));
            if (args != null && args.containsKey("identifier")) body.put("identifier", args.get("identifier"));
            if (args != null && args.containsKey("model_code")) body.put("model_code", args.get("model_code"));
            if (args != null && args.containsKey("service_type")) body.put("service_type", args.get("service_type"));
            if (args != null && args.containsKey("subject_type")) body.put("subject_type", args.get("subject_type"));
            String path = "/api/v1/watermark/producer-code";
            String responseKind = "json";
            return request("POST", path, q, body.isEmpty() ? null : body, disableCache, false, Arrays.asList(), responseKind);
        }
    }
}
