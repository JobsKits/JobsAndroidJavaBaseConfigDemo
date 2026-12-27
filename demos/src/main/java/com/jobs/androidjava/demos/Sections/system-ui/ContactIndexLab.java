package com.jobs.androidjava.demos;

import android.graphics.Color;
import android.graphics.Typeface;
import android.icu.text.BreakIterator;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

final class ContactIndexLab {
    static final String ID = "JobsContactIndexDemoVC";
    private static final String INDEX = "ABCDEFGHIJKLMNOPQRSTUVWXYZ#";
    private static final int[] PALETTE = {
            0xffa33549, 0xffa45225, 0xff8b6416, 0xff397348, 0xff216f6d,
            0xff236b9b, 0xff4859a4, 0xff6a4b94, 0xff8d4779, 0xff546580
    };
    private static final List<String> CONTACTS = Arrays.asList(
            "Alice Lin", "Amelia Zheng", "Benjamin Wu", "Beatrice Lou", "Caroline Zhao", "Christopher Lau",
            "Daisy Young", "Dylan Xu", "Eleanor Han", "Ethan Sun", "Faye Wang", "Felix Chen",
            "Grace Fang", "George Ho", "Hannah Lee", "Henry Du", "Iris Yu", "Isaac Zhou",
            "Julia Song", "Jonah Wei", "Katherine Yuan", "Kevin Cao", "Lena Hu", "Lucas Bai",
            "Mia Gu", "Miles Li", "Nina Luo", "Noah Qiu", "Olivia Ma", "Owen Pan",
            "Penny Wu", "Peter Huang", "Quinn Tian", "Quentin Jin", "Rita Mu", "Ryan Mo",
            "Sarah Gao", "Samuel Wen", "Tina Shi", "Theo Yun", "Uma Tong", "Uriah Zhu",
            "Vera Fang", "Victor Cai", "Wendy Pan", "William Lu", "Xavier Chen", "Xenia Xu",
            "Yara Zou", "Yvonne Du", "Zoe Liu", "Zion Lam", "王小明", "陈小雨", "李梅", "张悦",
            "123 Studio", "👩🏽‍💻 Studio"
    );
    private record Row(String section, String name) { }

    static void render(DemoPanel panel) {
        List<Row> rows = new ArrayList<>();
        Map<String, Integer> headings = new LinkedHashMap<>();
        List<String> contacts = new ArrayList<>(CONTACTS);
        Collator order = Collator.getInstance(Locale.ENGLISH);
        contacts.sort((first, second) -> order.compare(latin(first), latin(second)));
        for (int index = 0; index < INDEX.length(); index++) {
            String section = INDEX.substring(index, index + 1);
            headings.put(section, rows.size());
            rows.add(new Row(section, null));
            for (String name : contacts) {
                if (section.equals(sectionForName(name))) {
                    rows.add(new Row(section, panel.locale.startsWith("zh") ? name : latin(name)));
                }
            }
        }

        FrameLayout screen = new FrameLayout(panel.activity);
        screen.setBackgroundColor(panel.ui.surface);
        ListView list = new ListView(panel.activity);
        list.setAdapter(new ContactAdapter(panel, rows));
        list.setDivider(null);
        list.setVerticalScrollBarEnabled(false);

        TextView indicator = panel.ui.text("", 28, panel.ui.onAccent);
        indicator.setGravity(Gravity.CENTER);
        indicator.setBackground(panel.ui.shape(panel.ui.accent, 0, 14));
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        indicator.setVisibility(View.INVISIBLE);
        LetterRail rail = new LetterRail(panel, indicator, section -> list.setSelectionFromTop(headings.get(section), 0));
        list.setOnItemClickListener((parent, view, position, id) -> {
            String name = rows.get(position).name();
            if (name != null) Toast.makeText(panel.activity, name, Toast.LENGTH_SHORT).show();
        });
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int state;

            @Override public void onScrollStateChanged(AbsListView view, int scrollState) {
                state = scrollState;
            }

            @Override public void onScroll(AbsListView view, int first, int visible, int total) {
                if (state != SCROLL_STATE_IDLE && visible > 0) rail.select(rows.get(first).section());
            }
        });
        FrameLayout.LayoutParams listSize = new FrameLayout.LayoutParams(-1, -1);
        listSize.setMarginEnd(panel.ui.dp(44));
        screen.addView(list, listSize);
        FrameLayout.LayoutParams bubble = new FrameLayout.LayoutParams(panel.ui.dp(52), panel.ui.dp(52), Gravity.END | Gravity.TOP);
        bubble.setMarginEnd(panel.ui.dp(48));
        screen.addView(indicator, bubble);
        screen.addView(rail, new FrameLayout.LayoutParams(panel.ui.dp(44), -1, Gravity.END | Gravity.CENTER_VERTICAL));
        panel.root.addView(screen, new LinearLayout.LayoutParams(-1, -1));
    }

    private static String latin(String value) {
        return switch (value) {
            case "王小明" -> "Wang Xiaoming";
            case "陈小雨" -> "Chen Xiaoyu";
            case "李梅" -> "Li Mei";
            case "张悦" -> "Zhang Yue";
            default -> value;
        };
    }

    private static String sectionForName(String value) {
        String normalized = Normalizer.normalize(latin(value), Normalizer.Form.NFD).toUpperCase(Locale.ROOT);
        char first = normalized.charAt(0);
        return first >= 'A' && first <= 'Z' ? String.valueOf(first) : "#";
    }

    private static String avatarForName(String name) {
        BreakIterator graphemes = BreakIterator.getCharacterInstance(Locale.ROOT);
        graphemes.setText(name);
        String first = name.substring(0, graphemes.next());
        String uppercase = first.toUpperCase(Locale.ROOT);
        graphemes.setText(uppercase);
        return graphemes.next() == uppercase.length() ? uppercase : first;
    }

    private static int avatarColor(String name) {
        int hash = 0x811c9dc5;
        byte[] bytes = Normalizer.normalize(name, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        for (byte value : bytes) hash = (hash ^ (value & 0xff)) * 0x01000193;
        return PALETTE[Integer.remainderUnsigned(hash, PALETTE.length)];
    }

    private static final class ContactAdapter extends BaseAdapter {
        private final DemoPanel panel;
        private final List<Row> rows;

        ContactAdapter(DemoPanel panel, List<Row> rows) {
            this.panel = panel;
            this.rows = rows;
        }

        @Override public int getCount() { return rows.size(); }
        @Override public Row getItem(int position) { return rows.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int position) { return isEnabled(position) ? 1 : 0; }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int position) { return rows.get(position).name() != null; }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            Row row = rows.get(position);
            if (row.name() == null) {
                TextView heading = convertView instanceof TextView label ? label : panel.ui.heading("", 14);
                heading.setText(row.section());
                heading.setBackgroundColor(panel.ui.bg);
                panel.ui.pad(heading, 16, 5);
                return heading;
            }
            ContactRow contact = convertView instanceof ContactRow recycled ? recycled : new ContactRow(panel);
            contact.name.setText(row.name());
            contact.avatar.setText(avatarForName(row.name()));
            contact.avatar.setBackground(panel.ui.shape(avatarColor(row.name()), 0, 19));
            return contact;
        }
    }

    private static final class ContactRow extends LinearLayout {
        private final TextView avatar;
        private final TextView name;

        ContactRow(DemoPanel panel) {
            super(panel.activity);
            setGravity(Gravity.CENTER_VERTICAL);
            panel.ui.pad(this, 16, 9);
            avatar = panel.ui.text("", 15, Color.WHITE);
            avatar.setGravity(Gravity.CENTER);
            avatar.setTypeface(Typeface.DEFAULT_BOLD);
            avatar.setIncludeFontPadding(false);
            avatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(avatar, new LayoutParams(panel.ui.dp(38), panel.ui.dp(38)));
            name = panel.ui.text("", 17, panel.ui.text);
            LayoutParams textSize = new LayoutParams(0, -2, 1);
            textSize.setMarginStart(panel.ui.dp(12));
            addView(name, textSize);
        }
    }

    private static final class LetterRail extends LinearLayout {
        private final DemoPanel panel;
        private final Consumer<String> navigate;
        private final TextView indicator;
        private String selected;
        private String tracking;

        LetterRail(DemoPanel panel, TextView indicator, Consumer<String> navigate) {
            super(panel.activity);
            this.panel = panel;
            this.indicator = indicator;
            this.navigate = navigate;
            setOrientation(VERTICAL);
            setContentDescription(panel.t("联系人索引"));
            for (int index = 0; index < INDEX.length(); index++) {
                String section = INDEX.substring(index, index + 1);
                TextView letter = panel.ui.text(section, 12, panel.ui.accent);
                letter.setGravity(Gravity.CENTER);
                letter.setIncludeFontPadding(false);
                letter.setOnClickListener(view -> go(section));
                addView(letter, new LayoutParams(-1, 0, 1));
            }
            select("A");
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int height = Math.min(MeasureSpec.getSize(heightMeasureSpec), panel.ui.dp(14 * INDEX.length()));
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        }

        @Override public boolean onInterceptTouchEvent(MotionEvent event) {
            return event.getActionMasked() == MotionEvent.ACTION_DOWN;
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                int last = INDEX.length() - 1;
                int row = Math.max(0, Math.min(last, (int) (event.getY() * INDEX.length() / getHeight())));
                String section = INDEX.substring(row, row + 1);
                if (!section.equals(tracking)) {
                    tracking = section;
                    go(section);
                    indicator.setText(section);
                    float center = getTop() + (row + 0.5f) * getHeight() / INDEX.length();
                    int bottom = ((View) getParent()).getHeight() - indicator.getHeight();
                    indicator.setTranslationY(Math.max(0, Math.min(bottom, center - indicator.getHeight() / 2f)));
                    indicator.setVisibility(View.VISIBLE);
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                tracking = null;
                indicator.setVisibility(View.INVISIBLE);
                if (action == MotionEvent.ACTION_UP) performClick();
            }
            return true;
        }

        @Override public boolean performClick() {
            return super.performClick();
        }

        void select(String section) {
            if (section.equals(selected)) return;
            if (selected != null) updateLetter(selected, false);
            selected = section;
            updateLetter(section, true);
        }

        private void go(String section) {
            select(section);
            navigate.accept(section);
        }

        private void updateLetter(String section, boolean active) {
            TextView letter = (TextView) getChildAt(INDEX.indexOf(section));
            letter.setTextColor(active ? panel.ui.onAccent : panel.ui.accent);
            letter.setBackground(active ? panel.ui.shape(panel.ui.accent, 0, 8) : null);
            letter.setSelected(active);
        }
    }
}
