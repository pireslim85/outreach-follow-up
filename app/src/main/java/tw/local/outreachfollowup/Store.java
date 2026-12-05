package tw.local.outreachfollowup;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.time.LocalDate;

/** Contacts are kept only on this phone, as JSON in the app's private storage. */
final class Store {
    static JSONArray load(Context c) {
        try {
            return new JSONArray(c.getSharedPreferences("data", Context.MODE_PRIVATE)
                    .getString("contacts", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    static void save(Context c, JSONArray list) {
        c.getSharedPreferences("data", Context.MODE_PRIVATE)
                .edit().putString("contacts", list.toString()).apply();
    }

    /** Dates are yyyy-MM-dd, so text order is date order. */
    static boolean isDue(JSONObject o) {
        return o.optString("date").compareTo(LocalDate.now().toString()) <= 0;
    }
}
