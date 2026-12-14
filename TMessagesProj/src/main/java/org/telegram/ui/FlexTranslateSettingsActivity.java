package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.text.InputType;
import android.text.TextUtils;
import android.view.View;

import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.TranslateController;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.TranslateAlert2;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FlexTranslateSettingsActivity extends FlexSettingsFragment {

    private static final int ID_SHOW_BUTTON = 1;
    private static final int ID_SHOW_CHAT_BUTTON = 2;
    private static final int ID_PROVIDER = 3;
    private static final int ID_TARGET_LANGUAGE = 4;
    private static final int ID_DEEPL_API_URL = 5;
    private static final int ID_DEEPL_API_KEY = 6;
    private static final int ID_LLM_SETTINGS = 7;
    @Override
    protected CharSequence getTitle() {
        return getString(R.string.FlexTranslationSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        TranslateController translateController = getMessagesController().getTranslateController();
        String toLanguage = TranslateAlert2.languageName(TranslateAlert2.getToLanguage());
        if (toLanguage == null) {
            toLanguage = TranslateAlert2.getToLanguage();
        }

        items.add(UItem.asHeader(getString(R.string.TranslateMessages)));
        items.add(UItem.asCheck(ID_SHOW_BUTTON, getString(R.string.ShowTranslateButton)).setChecked(translateController.isContextTranslateEnabled()));
        items.add(UItem.asCheck(ID_SHOW_CHAT_BUTTON, getString(R.string.ShowTranslateChatButton)).setChecked(translateController.isChatTranslateEnabled()));
        items.add(UItem.asButton(ID_PROVIDER, R.drawable.msg_translate, getString(R.string.FlexTranslationProvider), getProviderTitle()));
        items.add(UItem.asButton(ID_TARGET_LANGUAGE, R.drawable.msg2_language, getString(R.string.FlexTranslationTargetLanguage), TranslateAlert2.capitalFirst(toLanguage)));
        if (FlexConfig.getTranslationProvider() == FlexConfig.TRANSLATION_PROVIDER_DEEPL) {
            items.add(UItem.asHeader(getString(R.string.FlexTranslationProviderConfig)));
            items.add(UItem.asButton(ID_DEEPL_API_URL, R.drawable.msg2_data, getString(R.string.FlexTranslationDeepLApiUrl), FlexConfig.getDeepLApiUrl()));
            items.add(UItem.asButton(ID_DEEPL_API_KEY, R.drawable.msg_translate, getString(R.string.FlexTranslationDeepLApiKey), FlexSettingsTextInput.maskSecret(FlexConfig.getDeepLApiKey(), R.string.FlexTranslationNotSet)));
            items.add(UItem.asShadow(getString(R.string.FlexTranslationDeepLApiUrlHint)));
        } else if (FlexConfig.getTranslationProvider() == FlexConfig.TRANSLATION_PROVIDER_LLM) {
            items.add(UItem.asHeader(getString(R.string.FlexTranslationProviderConfig)));
            items.add(UItem.asButton(ID_LLM_SETTINGS, R.drawable.outline_ai_translate2, getString(R.string.FlexTranslationLlmSettings), getLlmSettingsValue()));
            items.add(UItem.asShadow(getString(R.string.FlexTranslationLlmSettingsInfo)));
        }
        items.add(UItem.asShadow(getString(R.string.FlexTranslationInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        TranslateController translateController = getMessagesController().getTranslateController();
        if (item.id == ID_SHOW_BUTTON) {
            translateController.setContextTranslateEnabled(!translateController.isContextTranslateEnabled());
            listView.adapter.update(true);
        } else if (item.id == ID_SHOW_CHAT_BUTTON) {
            translateController.setChatTranslateEnabled(!translateController.isChatTranslateEnabled());
            listView.adapter.update(true);
        } else if (item.id == ID_PROVIDER) {
            showProviderDialog();
        } else if (item.id == ID_TARGET_LANGUAGE) {
            showLanguageDialog();
        } else if (item.id == ID_DEEPL_API_URL) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexTranslationDeepLApiUrl), getString(R.string.FlexTranslationDeepLApiUrlHint), null, FlexConfig.getDeepLApiUrl(), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, R.string.Done, R.string.FlexTranslationClearValue, value -> {
                FlexConfig.setDeepLApiUrl(value);
                listView.adapter.update(true);
            });
        } else if (item.id == ID_DEEPL_API_KEY) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexTranslationDeepLApiKey), null, null, FlexConfig.getDeepLApiKey(), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, R.string.Done, R.string.FlexTranslationClearValue, value -> {
                FlexConfig.setDeepLApiKey(value);
                listView.adapter.update(true);
            });
        } else if (item.id == ID_LLM_SETTINGS) {
            presentFragment(new FlexLlmFeatureSettingsActivity(false));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void showProviderDialog() {
        CharSequence[] items = new CharSequence[] {
            getString(R.string.FlexTranslationProviderTelegram),
            getString(R.string.FlexTranslationProviderGoogle),
            getString(R.string.FlexTranslationProviderGoogleCn),
            getString(R.string.FlexTranslationProviderDeepL),
            getString(R.string.FlexTranslationProviderLlm)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), resourceProvider);
        builder.setTitle(getString(R.string.FlexTranslationProvider));
        builder.setItems(items, (dialog, which) -> {
            FlexConfig.setTranslationProvider(which);
            listView.adapter.update(true);
            if (which == FlexConfig.TRANSLATION_PROVIDER_LLM) presentFragment(new FlexLlmFeatureSettingsActivity(false));
        });
        showDialog(builder.create());
    }

    private void showLanguageDialog() {
        ArrayList<TranslateController.Language> languages = TranslateController.getLanguages();
        CharSequence[] items = new CharSequence[languages.size()];
        for (int i = 0; i < languages.size(); i++) {
            items[i] = languages.get(i).displayName;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), resourceProvider);
        builder.setTitle(getString(R.string.FlexTranslationTargetLanguage));
        builder.setItems(items, (dialog, which) -> {
            TranslateAlert2.setToLanguage(languages.get(which).code);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private CharSequence getProviderTitle() {
        int provider = FlexConfig.getTranslationProvider();
        if (provider == FlexConfig.TRANSLATION_PROVIDER_GOOGLE_CN) {
            return getString(R.string.FlexTranslationProviderGoogleCn);
        }
        if (provider == FlexConfig.TRANSLATION_PROVIDER_GOOGLE) {
            return getString(R.string.FlexTranslationProviderGoogle);
        }
        if (provider == FlexConfig.TRANSLATION_PROVIDER_DEEPL) {
            return getString(R.string.FlexTranslationProviderDeepL);
        }
        if (provider == FlexConfig.TRANSLATION_PROVIDER_LLM) {
            return getString(R.string.FlexTranslationProviderLlm);
        }
        return getString(R.string.FlexTranslationProviderTelegram);
    }


    private CharSequence getLlmSettingsValue() {
        String model = FlexConfig.getLlmModel();
        CharSequence provider = FlexLlmFeatureSettingsActivity.getProviderApiTitle(FlexConfig.getTranslationLlmProvider());
        return TextUtils.isEmpty(model) ? provider : provider + " / " + model;
    }

}
