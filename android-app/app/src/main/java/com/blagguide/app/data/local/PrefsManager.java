package com.blagguide.app.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

public class PrefsManager {

    private static final String PREFS_NAME = "blag_guide_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LANGUAGE = "app_language";
    private static final String KEY_USER_HASH_PREFIX = "local_user_hash_";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        ensureDefaultUser();
    }

    private void ensureDefaultUser() {
        String key = KEY_USER_HASH_PREFIX + "Dmitrid";
        if (!prefs.contains(key)) {
            prefs.edit().putString(key, sha256("123456")).apply();
        }
    }

    public boolean registerLocal(String username, String password) {
        String key = KEY_USER_HASH_PREFIX + username;
        if (prefs.contains(key)) {
            return false;
        }
        prefs.edit().putString(key, sha256(password)).apply();
        saveAuth("local-token-" + username, username);
        return true;
    }

    public boolean loginLocal(String username, String password) {
        String key = KEY_USER_HASH_PREFIX + username;
        String storedHash = prefs.getString(key, null);
        if (storedHash == null || !storedHash.equals(sha256(password))) {
            return false;
        }
        saveAuth("local-token-" + username, username);
        return true;
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            return input;
        }
    }

    public void saveAuth(String token, String username) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_USERNAME, username)
                .apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public void logout() {
        prefs.edit()
                .remove(KEY_TOKEN)
                .remove(KEY_USERNAME)
                .apply();
    }

    public void saveLanguage(String lang) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public String getLanguage() {
        return prefs.getString(KEY_LANGUAGE, "ru");
    }

    public boolean isFavorite(long placeId) {
        return getIdSet("favorite_place_ids").contains(String.valueOf(placeId));
    }

    public boolean toggleFavorite(long placeId) {
        Set<String> set = new HashSet<>(getIdSet("favorite_place_ids"));
        String key = String.valueOf(placeId);
        boolean added;
        if (set.contains(key)) {
            set.remove(key);
            added = false;
        } else {
            set.add(key);
            added = true;
        }
        prefs.edit().putStringSet("favorite_place_ids", set).apply();
        return added;
    }

    public boolean isVisited(long placeId) {
        return getIdSet("visited_place_ids").contains(String.valueOf(placeId));
    }

    public boolean toggleVisited(long placeId) {
        Set<String> set = new HashSet<>(getIdSet("visited_place_ids"));
        String key = String.valueOf(placeId);
        boolean added;
        if (set.contains(key)) {
            set.remove(key);
            added = false;
        } else {
            set.add(key);
            added = true;
        }
        prefs.edit().putStringSet("visited_place_ids", set).apply();
        return added;
    }

    private Set<String> getIdSet(String prefKey) {
        Set<String> saved = prefs.getStringSet(prefKey, null);
        return saved != null ? saved : new HashSet<>();
    }
}