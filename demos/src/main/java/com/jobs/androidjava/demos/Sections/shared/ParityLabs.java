package com.jobs.androidjava.demos;

import com.jobs.clipboard.JobsClipboard;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AlignmentSpan;
import android.text.style.StyleSpan;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.security.SecureRandom;

final class ParityLabs {
    static final String[] IDS = {
            "JobsHandwritingDemoVC", "JobsSwiftGraphicCaptchaDemoVC", "UILabelScrollingDemoVC",
            "JobsLabelBehaviorDemoVC", "JobsInteractiveLabelDemoVC", "JobsBulletTextDemoVC",
            "JobsViewPushDemoVC", "JobsSideDrawerDemoVC", "SafetyPushDemoVC", "SafetyPresentDemoVC",
            "JobsScreenshotProtectionDemoVC", "RichTextDemoVC", "JobsTextDemoVC", "JobsMarkdownDocumentsDemoVC",
            "CoreTextLearningDemoVC", "JobsLandscapeSwitchDemoVC"
    };

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "JobsHandwritingDemoVC" -> drawing(panel);
            case "JobsSwiftGraphicCaptchaDemoVC" -> captcha(panel);
            case "JobsViewPushDemoVC", "JobsSideDrawerDemoVC", "SafetyPushDemoVC", "SafetyPresentDemoVC" -> navigation(panel, id);
            case "JobsScreenshotProtectionDemoVC" -> secureScreen(panel);
            case "CoreTextLearningDemoVC" -> textLayout(panel);
            case "JobsLandscapeSwitchDemoVC" -> orientation(panel);
            default -> labels(panel, id);
        }
    }

    private static void drawing(DemoPanel panel) {
        class CanvasView extends View {
            final Path strokes = new Path();
            final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);

            CanvasView(Context context) {
                super(context);
                ink.setColor(panel.ui.accent);
                ink.setStyle(Paint.Style.STROKE);
                ink.setStrokeWidth(panel.ui.dp(4));
                ink.setStrokeCap(Paint.Cap.ROUND);
                setBackground(panel.ui.shape(panel.ui.surface, panel.ui.border, 12));
                setContentDescription(panel.t("手写区域"));
            }

            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                canvas.drawPath(strokes, ink);
            }

            @Override public boolean onTouchEvent(MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> {
                        getParent().requestDisallowInterceptTouchEvent(true);
                        strokes.moveTo(event.getX(), event.getY());
                    }
                    case MotionEvent.ACTION_MOVE -> {
                        for (int i = 0; i < event.getHistorySize(); i += 1) strokes.lineTo(event.getHistoricalX(i), event.getHistoricalY(i));
                        strokes.lineTo(event.getX(), event.getY());
                    }
                    case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        strokes.lineTo(event.getX(), event.getY());
                        getParent().requestDisallowInterceptTouchEvent(false);
                        if (event.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                    }
                    default -> { return false; }
                }
                invalidate();
                return true;
            }

            @Override public boolean performClick() {
                super.performClick();
                return true;
            }
        }
        panel.add(panel.caption("在下方描画，松开后可继续写下一笔。"));
        CanvasView canvas = new CanvasView(panel.activity);
        panel.root.addView(canvas, new LinearLayout.LayoutParams(-1, panel.ui.dp(295)));
        panel.action("清空手写", () -> {
            canvas.strokes.reset();
            canvas.invalidate();
        });
    }

    private static void captcha(DemoPanel panel) {
        SecureRandom random = new SecureRandom();
        String letters = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
        TextView challenge = panel.ui.heading("", 30);
        challenge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD_ITALIC);
        challenge.setGravity(Gravity.CENTER);
        panel.ui.pad(challenge, 12, 14);
        challenge.setBackground(panel.ui.shape(panel.ui.raised, panel.ui.border, 12));
        panel.add(challenge);
        EditText answer = panel.field("输入验证码", "");
        answer.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        panel.add(answer);
        TextView output = panel.caption("");
        Runnable regenerate = () -> {
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 5; i += 1) code.append(letters.charAt(random.nextInt(letters.length())));
            challenge.setText(code);
            challenge.setLetterSpacing(.23f);
            answer.setText("");
            output.setText("");
        };
        panel.action("更换验证码", regenerate);
        panel.action("校验", () -> output.setText(panel.t(challenge.getText().toString().equalsIgnoreCase(answer.getText().toString().trim())
                ? "校验通过" : "验证码不匹配")));
        panel.add(output);
        regenerate.run();
    }

    private static void labels(DemoPanel panel, String id) {
        String example = switch (id) {
            case "JobsBulletTextDemoVC" -> "• " + panel.t("先打开演示目录")
                    + "\n• " + panel.t("选择要体验的控件") + "\n• " + panel.t("返回继续浏览");
            case "RichTextDemoVC" -> "<b>Jobs Demo</b><br><i>" + panel.t("同一目录")
                    + "</i> · <u>" + panel.t("原生样式") + "</u>";
            case "JobsMarkdownDocumentsDemoVC" -> "# Jobs Demo\n**Swift UIKit** · Android Java\n- " + panel.t("预览");
            default -> "Jobs Demo · Android " + panel.t("原生文字控件") + " · Swift UIKit";
        };
        EditText value = panel.field("输入文本", example);
        value.setMinLines(id.equals("JobsBulletTextDemoVC") || id.equals("JobsMarkdownDocumentsDemoVC") ? 3 : 1);
        panel.add(value);
        TextView preview = panel.ui.text(example, 20, panel.ui.text);
        panel.ui.pad(preview, 12, 15);
        preview.setBackground(panel.ui.shape(panel.ui.surface, panel.ui.border, 13));
        panel.add(preview);
        Runnable apply = () -> {
            String text = value.getText().toString();
            if (id.equals("RichTextDemoVC")) {
                preview.setText(android.text.Html.fromHtml(text, android.text.Html.FROM_HTML_MODE_COMPACT));
            } else if (id.equals("JobsMarkdownDocumentsDemoVC")) {
                String normalized = TextUtils.htmlEncode(text).replaceAll("(?m)^# ([^\\n]+)", "<h2>$1</h2>")
                        .replaceAll("\\*\\*([^*]+?)\\*\\*", "<b>$1</b>").replace("\n", "<br>");
                preview.setText(android.text.Html.fromHtml(normalized, android.text.Html.FROM_HTML_MODE_COMPACT));
            } else {
                preview.setText(text);
            }
        };
        panel.action("更新预览", apply);
        if (id.equals("JobsInteractiveLabelDemoVC")) {
            PopupMenu menu = new PopupMenu(panel.activity, preview);
            panel.cleanup(menu::dismiss);
            menu.getMenu().add(panel.t("复制"));
            menu.setOnMenuItemClickListener(item -> {
                JobsClipboard.copy(panel.activity, "Jobs", preview.getText());
                return true;
            });
            preview.setOnClickListener(view -> menu.show());
            preview.setClickable(true);
        }
        if (id.equals("UILabelScrollingDemoVC") || id.equals("JobsLabelBehaviorDemoVC")) {
            panel.action("一般模式", () -> {
                preview.setSingleLine(false);
                preview.setEllipsize(null);
                preview.setSelected(false);
            });
            panel.action("省略号模式", () -> {
                preview.setSingleLine(true);
                preview.setEllipsize(TextUtils.TruncateAt.END);
                preview.setSelected(false);
            });
            panel.action("连续跑马灯", () -> {
                preview.setSingleLine(true);
                preview.setEllipsize(TextUtils.TruncateAt.MARQUEE);
                preview.setMarqueeRepeatLimit(-1);
                preview.setSelected(true);
            });
        }
        apply.run();
    }

    private static void navigation(DemoPanel panel, String route) {
        TextView output = panel.text("导航演示");
        if ("JobsSideDrawerDemoVC".equals(route)) {
            panel.action("打开侧滑菜单", () -> {
                android.widget.FrameLayout root = panel.activity.findViewById(android.R.id.content);
                LinearLayout layer = panel.ui.column();
                layer.setBackgroundColor(panel.ui.surface);
                panel.ui.pad(layer, 13, 18);
                android.widget.PopupWindow menu = new android.widget.PopupWindow(layer, panel.ui.dp(240),
                        root.getHeight() - panel.ui.dp(80), true);
                menu.setBackgroundDrawable(panel.ui.shape(panel.ui.surface, panel.ui.border, 12));
                menu.setOutsideTouchable(true);
                layer.addView(panel.ui.heading(panel.t("侧滑菜单"), 20));
                layer.addView(panel.ui.button(panel.t("关闭侧滑菜单"), false, menu::dismiss));
                menu.showAtLocation(root, Gravity.CENTER_VERTICAL | Gravity.START, 0, 0);
                layer.setTranslationX(-panel.ui.dp(240));
                layer.animate().translationX(0).setDuration(200).start();
                panel.cleanup(menu::dismiss);
            });
        } else if ("SafetyPresentDemoVC".equals(route)) {
            AlertDialog[] shown = {null};
            panel.action("安全弹窗", () -> {
                if (shown[0] != null && shown[0].isShowing()) return;
                shown[0] = panel.ui.dialog().setTitle(panel.t("提示")).setMessage(panel.t("同一时间只打开一层弹窗。"))
                        .setPositiveButton(panel.t("关闭"), null).show();
            });
            panel.cleanup(() -> { if (shown[0] != null) shown[0].dismiss(); });
        } else {
            panel.action("从右侧推入预览", () -> {
                output.setTranslationX(panel.ui.dp(240));
                output.animate().translationX(0).setDuration(260).start();
            });
            panel.action("从底部推入预览", () -> {
                output.setTranslationY(panel.ui.dp(160));
                output.animate().translationY(0).setDuration(260).start();
            });
            panel.action("进入按钮示例", () -> panel.open("UIButtonDemoVC"));
        }
        panel.add(output);
    }

    private static void textLayout(DemoPanel panel) {
        EditText input = panel.field("输入文本", "Jobs Android Java · " + panel.t("粗体") + " / "
                + panel.t("斜体") + "\n" + panel.t("对齐、段落与换行预览。"));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        panel.add(input);
        TextView output = panel.text("");
        panel.ui.pad(output, 12, 14);
        output.setBackground(panel.ui.shape(panel.ui.surface, panel.ui.border, 12));
        output.setLineSpacing(panel.ui.dp(4), 1.10f);
        output.setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY);
        panel.add(output);
        int[] style = {Typeface.NORMAL};
        Layout.Alignment[] alignment = {Layout.Alignment.ALIGN_NORMAL};
        Runnable render = () -> {
            SpannableString value = new SpannableString(input.getText().toString());
            if (value.length() > 0) {
                value.setSpan(new StyleSpan(style[0]), 0, value.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                value.setSpan(new AlignmentSpan.Standard(alignment[0]), 0, value.length(), Spanned.SPAN_PARAGRAPH);
            }
            output.setText(value);
        };
        panel.action("正常", () -> { style[0] = Typeface.NORMAL; render.run(); });
        panel.action("粗体", () -> { style[0] = Typeface.BOLD; render.run(); });
        panel.action("斜体", () -> { style[0] = Typeface.ITALIC; render.run(); });
        panel.action("切换对齐", () -> {
            alignment[0] = switch (alignment[0]) {
                case ALIGN_NORMAL -> Layout.Alignment.ALIGN_CENTER;
                case ALIGN_CENTER -> Layout.Alignment.ALIGN_OPPOSITE;
                default -> Layout.Alignment.ALIGN_NORMAL;
            };
            render.run();
        });
        render.run();
    }

    private static void orientation(DemoPanel panel) {
        int initial = panel.activity.getRequestedOrientation();
        TextView current = panel.caption("");
        Runnable update = () -> {
            boolean horizontal = panel.activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
            current.setText(panel.t("当前方向") + " · " + panel.t(horizontal ? "横屏" : "竖屏"));
        };
        View.OnLayoutChangeListener layout = (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> update.run();
        panel.root.addOnLayoutChangeListener(layout);
        String[] labels = {"竖屏", "横屏", "跟随系统"};
        int[] modes = {ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED};
        for (int index = 0; index < modes.length; index += 1) {
            int mode = modes[index];
            panel.action(labels[index], () -> {
                try {
                    if (!panel.activity.isFinishing()) panel.activity.setRequestedOrientation(mode);
                    update.run();
                } catch (IllegalStateException unavailable) {
                    current.setText(panel.t("系统未允许切换显示方向"));
                }
            });
        }
        panel.add(current);
        update.run();
        panel.cleanup(() -> {
            panel.root.removeOnLayoutChangeListener(layout);
            if (!panel.activity.isFinishing() && panel.activity.getRequestedOrientation() != initial) {
                try { panel.activity.setRequestedOrientation(initial); } catch (IllegalStateException ignored) { }
            }
        });
    }

    private static void secureScreen(DemoPanel panel) {
        Window window = panel.activity.getWindow();
        int flag = WindowManager.LayoutParams.FLAG_SECURE;
        boolean enabled = (window.getAttributes().flags & flag) != 0;
        if (panel.themeState.initialSecure == null) panel.themeState.initialSecure = enabled;
        boolean[] secure = {enabled};
        TextView output = panel.caption(enabled ? "已启用截图保护" : "截图保护关闭");
        panel.action("切换截图保护", () -> {
            secure[0] = !secure[0];
            if (secure[0]) window.addFlags(flag);
            else window.clearFlags(flag);
            output.setText(panel.t(secure[0] ? "已启用截图保护" : "截图保护关闭"));
        });
        panel.add(output);
        panel.cleanup(() -> {
            if (panel.isRebuilding()) return;
            if (panel.themeState.initialSecure) window.addFlags(flag);
            else window.clearFlags(flag);
        });
    }
}
