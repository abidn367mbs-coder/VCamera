package virtual.camera.camera;

import android.content.Context;
import android.content.SharedPreferences;

import virtual.camera.app.app.App;

/**
 * Small compatibility implementation for the preference API used by VCamera.
 */
public final class MultiPreferences {
    private static final String PREFS_NAME = "vcamera_preferences";
    private static volatile MultiPreferences instance;
    private final SharedPreferences preferences;

    private MultiPreferences() {
        Context context = App.getContext().getApplicationContext();
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static MultiPreferences getInstance() {
        if (instance == null) {
            synchronized (MultiPreferences.class) {
                if (instance == null) {
                    instance = new MultiPreferences();
                }
            }
        }
        return instance;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }

    public String getString(String key, String defaultValue) {
        return preferences.getString(key, defaultValue);
    }

    public void setBoolean(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    public void setInt(String key, int value) {
        preferences.edit().putInt(key, value).apply();
    }

    public void setString(String key, String value) {
        preferences.edit().putString(key, value).apply();
    }
}
