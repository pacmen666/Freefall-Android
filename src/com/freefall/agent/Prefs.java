package com.freefall.agent;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

public class Prefs {
    /** name, base URL, note */
    public static final String[][] PROVIDERS = {
            {"自定义 / 本地模型", "", "任何兼容 OpenAI 接口（/chat/completions）的服务都可以，例如局域网电脑上的 Ollama：http://电脑IP:11434/v1"},
            {"OpenAI", "https://api.openai.com/v1", "模型名填一个能看图的模型。"},
            {"Anthropic Claude", "https://api.anthropic.com/v1", "走 Claude 的 OpenAI 兼容接口，模型名填 Claude 模型 ID。"},
            {"Google Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "走 Gemini 的 OpenAI 兼容接口。"},
            {"通义千问 · 阿里云百炼", "https://dashscope.aliyuncs.com/compatible-mode/v1", "选名字里带 VL（视觉）的千问模型。"},
            {"豆包 · 火山方舟", "https://ark.cn-beijing.volces.com/api/v3", "模型名填方舟控制台里的模型 ID 或接入点 ID，选支持视觉的。"},
            {"智谱 GLM", "https://open.bigmodel.cn/api/paas/v4", "选名字里带 V（视觉）的 GLM 模型。"},
            {"Kimi · 月之暗面", "https://api.moonshot.cn/v1", "选支持图片输入的 Kimi 模型；不支持就关掉“发送截图”。支持在首页查看余额。"},
            {"DeepSeek", "https://api.deepseek.com/v1", "已填入支持看图的 deepseek-flash。如果报错“does not support image”，可以改成 deepseek-v4-flash-vision-exp，或关闭“发送截图”。支持在首页查看余额。"},
            {"OpenRouter（一个 Key 用多家）", "https://openrouter.ai/api/v1", "模型名形如 厂商/模型，选支持图片输入的。支持在首页查看余额。"},
    };

    /** Default model to fill in when the provider is picked (empty = user fills it). */
    public static String defaultModel(int provider) {
        return PROVIDERS[provider][0].startsWith("DeepSeek") ? "deepseek-flash" : "";
    }

    static SharedPreferences p(Context c) {
        return c.getSharedPreferences("cfg", Context.MODE_PRIVATE);
    }

    public static int provider(Context c) { return p(c).getInt("provider", 0); }
    public static String baseUrl(Context c) { return p(c).getString("baseUrl", ""); }
    public static String apiKey(Context c) { return p(c).getString("apiKey", ""); }
    public static String model(Context c) { return p(c).getString("model", ""); }
    public static boolean sendShot(Context c) { return p(c).getBoolean("shot", true); }
    public static boolean tts(Context c) { return p(c).getBoolean("tts", false); }
    public static int maxSteps(Context c) { return p(c).getInt("maxSteps", 30); }
    public static boolean wakeEnabled(Context c) { return p(c).getBoolean("wake", false); }
    public static void setWakeEnabled(Context c, boolean on) { p(c).edit().putBoolean("wake", on).apply(); }
    /** 0 strict, 1 normal, 2 easy */
    public static int wakeSensitivity(Context c) { return p(c).getInt("wakeSens", 1); }
    public static void setWakeSensitivity(Context c, int v) { p(c).edit().putInt("wakeSens", Math.max(0, Math.min(2, v))).apply(); }
    public static boolean voiceAnswer(Context c) { return p(c).getBoolean("voiceAnswer", true); }
    public static void setVoiceAnswer(Context c, boolean on) { p(c).edit().putBoolean("voiceAnswer", on).apply(); }
    public static String userTips(Context c) { return p(c).getString("userTips", "").trim(); }
    public static void setUserTips(Context c, String t) { p(c).edit().putString("userTips", t.trim()).apply(); }

    public static void save(Context c, int provider, String baseUrl, String apiKey, String model,
                            boolean shot, boolean tts, int maxSteps) {
        p(c).edit()
                .putInt("provider", provider)
                .putString("baseUrl", baseUrl.trim())
                .putString("apiKey", apiKey.trim())
                .putString("model", model.trim())
                .putBoolean("shot", shot)
                .putBoolean("tts", tts)
                .putInt("maxSteps", Math.max(3, Math.min(100, maxSteps)))
                .apply();
    }

    public static boolean configured(Context c) {
        return baseUrl(c).trim().length() > 0 && model(c).trim().length() > 0;
    }

    public static boolean accessibilityOn(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(c.getPackageName() + "/");
    }
}
