package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.StringRes;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;

final class FlexSettingsTextInput {

    // Settings use the same editor. A zero clear label keeps required fields from offering a clear button.
    static void show(BaseFragment fragment, String title, String hint, String value, int inputType, boolean multiline, @StringRes int clearLabel, Utilities.Callback<String> onSave) {
        Context context = fragment.getContext();
        if (context == null) {
            return;
        }
        Theme.ResourcesProvider resources = fragment.getResourceProvider();
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        if (!TextUtils.isEmpty(hint)) {
            TextView hintView = new TextView(context);
            hintView.setText(hint);
            hintView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            hintView.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, resources));
            container.addView(hintView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24, 4, 24, 12));
        }

        EditTextBoldCursor editText = new EditTextBoldCursor(context);
        editText.setInputType(inputType);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        editText.setText(value);
        editText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, resources));
        editText.setHintColor(Theme.getColor(Theme.key_groupcreate_hintText, resources));
        editText.setCursorColor(Theme.getColor(Theme.key_chat_messagePanelCursor, resources));
        editText.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, resources), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, resources), Theme.getColor(Theme.key_text_RedRegular, resources));
        editText.setSingleLine(!multiline);
        editText.setMaxLines(multiline ? 12 : 1);
        if (multiline) {
            editText.setMinLines(6);
            editText.setGravity(Gravity.TOP | (LocaleController.isRTL ? Gravity.RIGHT : Gravity.LEFT));
        }
        editText.setFocusable(true);
        editText.setImeOptions(multiline ? EditorInfo.IME_FLAG_NO_ENTER_ACTION : EditorInfo.IME_ACTION_DONE);
        editText.setBackgroundDrawable(null);
        container.addView(editText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 24, 0, 24, 12));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setView(container);
        builder.setWidth(AndroidUtilities.dp(multiline ? 320 : 292));
        builder.setPositiveButton(getString(R.string.Done), (dialog, which) -> onSave.run(editText.getText().toString().trim()));
        builder.setNegativeButton(getString(R.string.Cancel), null);
        if (clearLabel != 0 && !TextUtils.isEmpty(value)) {
            builder.setNeutralButton(getString(clearLabel), (dialog, which) -> onSave.run(""));
        }
        fragment.showDialog(builder.create());
        editText.setSelection(editText.getText().length());
    }

    static CharSequence maskSecret(String value, @StringRes int emptyLabel) {
        if (TextUtils.isEmpty(value)) {
            return getString(emptyLabel);
        }
        return value.length() <= 4 ? "****" : "****" + value.substring(value.length() - 4);
    }
}
