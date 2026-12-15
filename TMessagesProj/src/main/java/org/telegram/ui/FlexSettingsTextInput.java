package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;

import androidx.annotation.StringRes;

import org.telegram.messenger.AndroidUtilities;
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
        AlertsCreator.ThemedCursorEditText editText = new AlertsCreator.ThemedCursorEditText(context);
        editText.setSingleLine(!multiline);
        editText.setInputType(inputType);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        // Keep endpoint punctuation, masked keys and numbers ordered even in RTL dialogs.
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        boolean ltr = (inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                || variation == InputType.TYPE_TEXT_VARIATION_URI || variation == InputType.TYPE_TEXT_VARIATION_PASSWORD;
        if (ltr) editText.setTextDirection(View.TEXT_DIRECTION_LTR);
        editText.setGravity((multiline ? Gravity.TOP : Gravity.CENTER_VERTICAL) | (!ltr && LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT));
        editText.setHint(hint);
        editText.setText(value);
        editText.setSelection(editText.length());
        editText.setImeOptions(multiline ? EditorInfo.IME_FLAG_NO_ENTER_ACTION : EditorInfo.IME_ACTION_DONE);
        if (multiline) {
            editText.setMinLines(4);
            editText.setMaxLines(10);
        }
        editText.setPadding(dp(16), dp(13), dp(16), dp(13));
        editText.setCursorWidth(1.5f);
        editText.setCursorColorKey(Theme.key_windowBackgroundWhiteBlueText4, resources);
        ThemeBind.textColor(editText, Theme.key_dialogTextBlack, resources);
        ThemeBind.hintTextColor(editText, Theme.key_groupcreate_hintText, resources);
        ThemeBind.fillBackground(editText, Theme.createRoundRectDrawable(dp(22),
                Theme.multAlpha(Theme.getColor(Theme.key_dialogTextBlack, resources), 0.06f)),
                ThemeBind.multAlpha(Theme.key_dialogTextBlack, 0.06f), resources);

        LinearLayout container = new LinearLayout(context);
        container.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 20, 9, 20, 9));
        AlertDialog.Builder builder = fragment.settingsDialog();
        builder.setTitle(title);
        builder.setMessage(info);
        builder.makeCustomMaxHeight();
        builder.setView(container);
        builder.setWidth(Math.min(dp(320), AndroidUtilities.displaySize.x * 85 / 100));
        builder.setPositiveButton(getString(positiveLabel), (dialog, which) -> {
            String text = editText.getText().toString().trim();
            if (text.isEmpty() && clearLabel == 0) {
                AndroidUtilities.shakeView(editText);
                return;
            }
            onSave.run(text);
            dialog.dismiss();
        });
        builder.setNegativeButton(getString(R.string.Cancel), (dialog, which) -> dialog.dismiss());
        if (clearLabel != 0 && !TextUtils.isEmpty(value)) {
            builder.setNeutralButton(getString(clearLabel), (dialog, which) -> {
                onSave.run("");
                dialog.dismiss();
            });
        }
        AlertDialog dialog = builder.create();
        dialog.setDismissDialogByButtons(false);
        if (!multiline) {
            editText.setOnEditorActionListener((v, action, event) -> {
                if (event == null ? action != EditorInfo.IME_ACTION_DONE : event.getKeyCode() != KeyEvent.KEYCODE_ENTER) {
                    return false;
                }
                if (event == null || event.getAction() == KeyEvent.ACTION_DOWN) {
                    dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
                }
                return true;
            });
        }
        dialog.setOnShowListener(d -> {
            // A filled primary action distinguishes save from cancel and clear without replacing the theme accent.
            View save = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
            int accent = Theme.getColor(Theme.key_dialogButton, resources);
            ThemeBind.selectorBackground(save, Theme.createSimpleSelectorRoundRectDrawable(dp(20),
                    Theme.multAlpha(accent, 0.13f), Theme.multAlpha(accent, 0.24f)),
                    ThemeBind.multAlpha(Theme.key_dialogButton, 0.13f), ThemeBind.multAlpha(Theme.key_dialogButton, 0.24f), resources);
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
