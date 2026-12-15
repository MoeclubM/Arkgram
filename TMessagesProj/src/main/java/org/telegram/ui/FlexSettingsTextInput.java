package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.StringRes;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.LayoutHelper;

final class FlexSettingsTextInput {

    // Match AlertsCreator's text dialogs, retaining password, numeric and multiline input modes.
    static void show(FlexSettingsFragment fragment, String title, String info, String hint, String value, int inputType,
                     @StringRes int positiveLabel, @StringRes int clearLabel, Utilities.Callback<String> onSave) {
        Context context = fragment.getContext();
        if (context == null) {
            return;
        }
        Theme.ResourcesProvider resources = Theme.getWindowsProvider(fragment.getResourceProvider());
        boolean multiline = (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        boolean glass = fragment.useSimpleActionBar();
        Context themed = glass ? context : FlexSettingsFragment.materialContext(context, resources);
        LinearLayout container = new LinearLayout(themed);
        EditText editText;
        if (glass) {
            AlertsCreator.ThemedCursorEditText field = new AlertsCreator.ThemedCursorEditText(context);
            field.setPadding(dp(16), dp(13), dp(16), dp(13));
            field.setCursorWidth(1.5f);
            field.setCursorColorKey(Theme.key_windowBackgroundWhiteBlueText4, resources);
            ThemeBind.textColor(field, Theme.key_dialogTextBlack, resources);
            ThemeBind.hintTextColor(field, Theme.key_groupcreate_hintText, resources);
            ThemeBind.fillBackground(field, Theme.createRoundRectDrawable(dp(22),
                    Theme.multAlpha(Theme.getColor(Theme.key_dialogTextBlack, resources), 0.06f)),
                    ThemeBind.multAlpha(Theme.key_dialogTextBlack, 0.06f), resources);
            field.setHint(hint);
            container.addView(field, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 20, 9, 20, 9));
            editText = field;
        } else {
            TextInputLayout box = new TextInputLayout(themed);
            box.setBoxBackgroundMode(FlexConfig.getUiStyle() == FlexConfig.UiStyle.MD3
                    ? TextInputLayout.BOX_BACKGROUND_FILLED : TextInputLayout.BOX_BACKGROUND_OUTLINE);
            box.setHint(hint);
            editText = new TextInputEditText(box.getContext());
            box.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            container.addView(box, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24, 16, 24, 8));
        }
        editText.setSingleLine(!multiline);
        editText.setInputType(inputType);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        // Keep endpoint punctuation, masked keys and numbers ordered even in RTL dialogs.
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        boolean ltr = (inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                || variation == InputType.TYPE_TEXT_VARIATION_URI || variation == InputType.TYPE_TEXT_VARIATION_PASSWORD;
        if (ltr) editText.setTextDirection(View.TEXT_DIRECTION_LTR);
        editText.setGravity((multiline ? Gravity.TOP : Gravity.CENTER_VERTICAL) | (!ltr && LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT));
        editText.setText(value);
        editText.setSelection(editText.length());
        editText.setImeOptions(multiline ? EditorInfo.IME_FLAG_NO_ENTER_ACTION : EditorInfo.IME_ACTION_DONE);
        if (multiline) {
            editText.setMinLines(4);
            editText.setMaxLines(10);
        }
        Dialog dialog;
        boolean canClear = clearLabel != 0 && !TextUtils.isEmpty(value);
        if (glass) {
            AlertDialog.Builder builder = fragment.settingsDialog();
            builder.setTitle(title);
            builder.setMessage(info);
            builder.makeCustomMaxHeight();
            builder.setView(container);
            builder.setWidth(Math.min(dp(320), AndroidUtilities.displaySize.x * 85 / 100));
            builder.setPositiveButton(getString(positiveLabel), null);
            builder.setNegativeButton(getString(R.string.Cancel), null);
            if (canClear) builder.setNeutralButton(getString(clearLabel), (d, which) -> onSave.run(""));
            dialog = builder.create();
        } else {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(themed);
            builder.setTitle(title).setMessage(info).setView(container);
            builder.setPositiveButton(getString(positiveLabel), null);
            builder.setNegativeButton(getString(R.string.Cancel), null);
            if (canClear) builder.setNeutralButton(getString(clearLabel), (d, which) -> onSave.run(""));
            dialog = builder.create();
        }
        // Bind after show so both dialog implementations keep an invalid field open.
        dialog.setOnShowListener(d -> {
            View save = glass ? ((AlertDialog) dialog).getButton(DialogInterface.BUTTON_POSITIVE)
                    : ((androidx.appcompat.app.AlertDialog) dialog).getButton(DialogInterface.BUTTON_POSITIVE);
            if (glass) {
                int accent = Theme.getColor(Theme.key_dialogButton, resources);
                ThemeBind.selectorBackground(save, Theme.createSimpleSelectorRoundRectDrawable(dp(20),
                        Theme.multAlpha(accent, 0.13f), Theme.multAlpha(accent, 0.24f)),
                        ThemeBind.multAlpha(Theme.key_dialogButton, 0.13f), ThemeBind.multAlpha(Theme.key_dialogButton, 0.24f), resources);
            }
            save.setOnClickListener(v -> {
                String text = editText.getText().toString().trim();
                if (text.isEmpty() && clearLabel == 0) {
                    AndroidUtilities.shakeView(editText);
                    return;
                }
                onSave.run(text);
                dialog.dismiss();
            });
            if (!multiline) {
                editText.setOnEditorActionListener((v, action, event) -> {
                    if (event == null ? action != EditorInfo.IME_ACTION_DONE : event.getKeyCode() != KeyEvent.KEYCODE_ENTER) {
                        return false;
                    }
                    if (event == null || event.getAction() == KeyEvent.ACTION_DOWN) save.performClick();
                    return true;
                });
            }
            editText.requestFocus();
            AndroidUtilities.showKeyboard(editText);
        });
        fragment.showDialog(dialog, d -> AndroidUtilities.hideKeyboard(editText));
    }

    static CharSequence maskSecret(String value, @StringRes int emptyLabel) {
        if (TextUtils.isEmpty(value)) {
            return getString(emptyLabel);
        }
        return value.length() <= 4 ? "****" : "****" + value.substring(value.length() - 4);
    }
}
