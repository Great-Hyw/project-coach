package cn.projectcoach;

import com.intellij.ide.util.PropertiesComponent;

/** Only non-secret preferences are persisted; API keys remain request-local. */
public final class CoachPreferences {
    private static final String PREFIX = "cn.projectcoach.";
    private CoachPreferences() {}
    public static String endpoint() { return get("endpoint", "https://api.openai.com/v1/chat/completions"); }
    public static String model() { return get("model", "gpt-4o-mini"); }
    public static String get(String key, String fallback) {
        return PropertiesComponent.getInstance().getValue(PREFIX + key, fallback);
    }
    public static void set(String key, String value) {
        if (!java.util.Set.of("endpoint", "model", "stack", "difficulty").contains(key))
            throw new IllegalArgumentException("Unsupported preference");
        if (value != null) PropertiesComponent.getInstance().setValue(PREFIX + key, value);
    }
    public static void rememberAi(String endpoint, String model) {
        java.net.URI uri = java.net.URI.create(endpoint);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null)
            throw new IllegalArgumentException("Use an HTTPS endpoint without credentials or query parameters");
        if (model.isBlank() || model.length() > 200) throw new IllegalArgumentException("Invalid model");
        set("endpoint", endpoint);
        set("model", model);
    }
}
