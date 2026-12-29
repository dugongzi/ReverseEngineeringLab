package com.wanfengyyds.muxue.pages.fragment1;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.Fragment1Binding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Fragment1 extends Fragment {
    private Runnable refresh;

    @Override public void onResume() {
        super.onResume();
        if (refresh != null) refresh.run();
    }

    @Override public void onDestroyView() {
        refresh = null;
        super.onDestroyView();
    }

    public Fragment1() {
        super(R.layout.fragment_1);
    }

    public static Fragment1 home() {
        Fragment1 page = new Fragment1();
        Bundle args = new Bundle();
        args.putBoolean("home", true);
        page.setArguments(args);
        return page;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle state) {
        Fragment1Binding ui = Fragment1Binding.bind(view);
        boolean home = getArguments() != null && getArguments().getBoolean("home");
        GridLayoutManager grid = new GridLayoutManager(requireContext(), 5);
        grid.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override public int getSpanSize(int position) {
                if (home && position == 0) return 5;
                int index = home ? position - 1 : position;
                if (index == ui.recyclerView.getAdapter().getItemCount() - 1 - (home ? 1 : 0)
                        && index % 2 == 0) return 5;
                return index % 4 == 0 || index % 4 == 3 ? 3 : 2;
            }
        });
        ui.recyclerView.setLayoutManager(grid);
        List<String> visible = new ArrayList<>();
        RecyclerGridAdapter adapter = new RecyclerGridAdapter(visible, view, home);
        ui.recyclerView.setAdapter(adapter);
        Training training = new Training(requireContext());
        if (home) {
            refresh = () -> {
                visible.clear();
                visible.addAll(training.recent());
                for (int index : new int[]{0, 1, 10, 5, 11, 2}) {
                    if (visible.size() >= 6) break;
                    if (!visible.contains(Features.list[index])) visible.add(Features.list[index]);
                }
                adapter.notifyDataSetChanged();
            };
            refresh.run();
            return;
        }

        ui.search.setVisibility(View.VISIBLE);
        ui.filters.setVisibility(View.VISIBLE);
        int unit = Math.round(12 * getResources().getDisplayMetrics().density);
        for (String group : Features.groups) {
            RadioButton chip = new RadioButton(requireContext());
            chip.setId(View.generateViewId());
            chip.setButtonDrawable(null);
            chip.setBackgroundResource(R.drawable.neo_filter);
            chip.setText(group);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(unit * 4);
            chip.setPadding(unit, 0, unit, 0);
            ui.categories.addView(chip);
        }
        Runnable filter = () -> {
            String query = ui.search.getText().toString().trim().toLowerCase(Locale.ROOT);
            int group = ui.categories.indexOfChild(ui.categories.findViewById(ui.categories.getCheckedRadioButtonId()));
            visible.clear();
            for (int i = 0; i < Features.list.length; i++) {
                String key = Features.list[i] + Features.titles[i] + Features.groups[Features.categories[i]];
                boolean matches = group <= 0 || Features.categories[i] == group
                        || (group == 5 && training.favorite(i)) || (group == 6 && training.done(i));
                if (matches && key.toLowerCase(Locale.ROOT).contains(query)) {
                    visible.add(Features.list[i]);
                }
            }
            adapter.notifyDataSetChanged();
            ui.empty.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        };
        refresh = filter;
        ui.categories.setOnCheckedChangeListener((group, id) -> filter.run());
        ui.categories.check(ui.categories.getChildAt(0).getId());
        ui.search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) { filter.run(); }
        });
    }
}
