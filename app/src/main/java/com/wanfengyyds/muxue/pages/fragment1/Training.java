package com.wanfengyyds.muxue.pages.fragment1;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.wanfengyyds.muxue.R;
import java.util.ArrayList;
import java.util.List;

public final class Training {
    private final SharedPreferences prefs;

    public Training(Context context) {
        prefs = context.getSharedPreferences("training", Context.MODE_PRIVATE);
    }

    boolean favorite(int i) { return prefs.getBoolean("star:" + Features.list[i], false); }
    boolean done(int i) { return prefs.getBoolean("done:" + Features.list[i], false); }

    List<String> recent() {
        List<String> result = new ArrayList<>();
        for (String key : prefs.getString("recent", "").split(",")) {
            for (String item : Features.list) if (key.equals(item)) result.add(item);
        }
        return result;
    }

    public void attach(View root, int i) {
        String key = Features.list[i];
        List<String> history = recent();
        history.remove(key);
        history.add(0, key);
        prefs.edit().putString("recent", android.text.TextUtils.join(",", history)).apply();
        CheckBox star = root.findViewById(R.id.training_star);
        CheckBox complete = root.findViewById(R.id.training_done);
        star.setChecked(favorite(i));
        complete.setChecked(done(i));
        star.setOnCheckedChangeListener((v, checked) ->
                prefs.edit().putBoolean("star:" + key, checked).apply());
        complete.setOnCheckedChangeListener((v, checked) -> {
            prefs.edit().putBoolean("done:" + key, checked).apply();
            if (checked) {
                v.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
                v.animate().scaleX(1.08f).scaleY(1.08f).setDuration(110)
                        .withEndAction(() -> v.animate().scaleX(1).scaleY(1).setDuration(130)).start();
            }
        });
    }

    public int render(View root) {
        int completed = 0, stars = 0;
        java.util.Set<Integer> groups = new java.util.HashSet<>();
        for (int i = 0; i < Features.list.length; i++) {
            if (favorite(i)) stars++;
            if (done(i)) {
                completed++;
                groups.add(Features.categories[i]);
            }
        }
        int total = Features.list.length;
        TextView summary = root.findViewById(R.id.training_summary);
        summary.setText(root.getResources().getString(R.string.training_summary, completed, total, stars));
        ProgressBar bar = root.findViewById(R.id.training_progress);
        bar.setMax(total);
        bar.setProgress(completed, true);
        boolean[] earned = {completed > 0, completed >= total / 2, groups.size() == 4, completed == total};
        int count = 0;
        for (boolean unlocked : earned) if (unlocked) count++;
        TextView badges = root.findViewById(R.id.training_badges);
        if (badges != null) {
            badges.setText(mark(earned[0]) + "初次完成　·　完成 1 项\n"
                    + mark(earned[1]) + "渐入佳境　·　完成一半\n"
                    + mark(earned[2]) + "全能选手　·　覆盖四类\n"
                    + mark(earned[3]) + "全场通关　·　全部完成");
        }
        return count;
    }

    private String mark(boolean earned) { return earned ? "★  " : "☆  "; }
}
