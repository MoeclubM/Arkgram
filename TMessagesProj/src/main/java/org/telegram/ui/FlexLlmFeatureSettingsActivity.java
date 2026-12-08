package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.text.InputType;
import android.text.TextUtils;
import android.view.View;

import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class FlexLlmFeatureSettingsActivity extends UniversalFragment {

    private static final int ID_MODEL = 1;
    private static final int ID_PROMPT = 2;
    private static final int ID_PROVIDERS = 3;

    public static final int OFFICIAL_AI = 2;
    private final int feature;

    public FlexLlmFeatureSettingsActivity(boolean summary) {
        this(summary ? 1 : 0);
    }

    public FlexLlmFeatureSettingsActivity(int feature) {
        this.feature = feature;
    }

    @Override
    protected CharSequence getTitle() {
        return feature == OFFICIAL_AI ? getString(R.string.FlexOfficialAi) : feature == 1 ? getString(R.string.FlexAiSummarySettings) : getString(R.string.FlexTranslationLlmSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getTitle()));
        items.add(UItem.asButton(ID_PROVIDERS, R.drawable.msg2_data, getString(R.string.FlexLlmProviders)));
        items.add(UItem.asButton(ID_MODEL, R.drawable.msg2_data, getString(R.string.FlexLlmModel), formatPlainValue(getModel())));
        items.add(UItem.asButton(ID_PROMPT, R.drawable.menu_feature_code, getString(R.string.FlexLlmPrompt), formatPromptValue(getPrompt())));
        items.add(UItem.asShadow(getInfoText()));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_PROVIDERS) {
            presentFragment(new FlexLlmSettingsActivity());
        } else if (item.id == ID_MODEL) {
            showModelDialog();
        } else if (item.id == ID_PROMPT) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexLlmPrompt), getString(R.string.FlexLlmPromptHint), getPrompt(), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, true, R.string.FlexLlmClearValue, this::setPrompt);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    public static CharSequence getProviderTitle(int provider) {
        if (provider == FlexConfig.LLM_PROVIDER_OPENAI) {
            return getString(R.string.FlexLlmProviderOpenAi);
        }
        if (provider == FlexConfig.LLM_PROVIDER_OPENROUTER) {
            return getString(R.string.FlexLlmProviderOpenRouter);
        }
        if (provider == FlexConfig.LLM_PROVIDER_DEEPSEEK) {
            return getString(R.string.FlexLlmProviderDeepSeek);
        }
        if (provider == FlexConfig.LLM_PROVIDER_GROQ) {
            return getString(R.string.FlexLlmProviderGroq);
        }
        if (provider == FlexConfig.LLM_PROVIDER_SILICONFLOW) {
            return getString(R.string.FlexLlmProviderSiliconFlow);
        }
        if (provider == FlexConfig.LLM_PROVIDER_ANTHROPIC) {
            return getString(R.string.FlexLlmProviderAnthropic);
        }
        return getString(R.string.FlexLlmProviderCustom);
    }

    public static CharSequence getApiTypeTitle(int apiType) {
        if (apiType == FlexConfig.LLM_API_TYPE_RESPONSES) {
            return getString(R.string.FlexLlmApiTypeResponses);
        }
        if (apiType == FlexConfig.LLM_API_TYPE_CLAUDE_MESSAGES) {
            return getString(R.string.FlexLlmApiTypeClaudeMessages);
        }
        return getString(R.string.FlexLlmApiTypeChatCompletions);
    }

    public static CharSequence getProviderApiTitle(int provider) {
        return getProviderTitle(provider) + " [" + getApiTypeTitle(FlexConfig.getProviderApiType(provider)) + "]";
    }

    private void setModelRef(String value) {
        if (feature == OFFICIAL_AI) {
            FlexConfig.setOfficialAiModelRef(value);
        } else if (feature == 1) {
            FlexConfig.setAiSummaryLlmModelRef(value);
        } else {
            FlexConfig.setTranslationLlmModelRef(value);
        }
    }

    private String getModel() {
        return feature == OFFICIAL_AI ? FlexConfig.getLlmModelFromRef(FlexConfig.getOfficialAiModelRef()) : feature == 1 ? FlexConfig.getAiSummaryLlmModel() : FlexConfig.getLlmModel();
    }

    private String getPrompt() {
        return feature == OFFICIAL_AI ? FlexConfig.getOfficialAiPrompt() : feature == 1 ? FlexConfig.getAiSummaryLlmPrompt() : FlexConfig.getLlmPrompt();
    }

    private void setPrompt(String value) {
        if (feature == OFFICIAL_AI) {
            FlexConfig.setOfficialAiPrompt(value);
        } else if (feature == 1) {
            FlexConfig.setAiSummaryLlmPrompt(value);
        } else {
            FlexConfig.setLlmPrompt(value);
        }
    }

    private String getInfoText() {
        return feature == OFFICIAL_AI ? getString(R.string.FlexOfficialAiInfo) : feature == 1 ? getString(R.string.FlexAiSummarySettingsInfo) : getString(R.string.FlexTranslationLlmSettingsInfo);
    }

    private CharSequence formatPlainValue(String value) {
        if (TextUtils.isEmpty(value)) {
            return getString(feature == OFFICIAL_AI ? R.string.FlexTranslationProviderTelegram : R.string.FlexLlmNotSet);
        }
        int provider = feature == OFFICIAL_AI ? FlexConfig.getLlmProviderFromRef(FlexConfig.getOfficialAiModelRef()) : feature == 1 ? FlexConfig.getAiSummaryLlmProvider() : FlexConfig.getTranslationLlmProvider();
        return getProviderApiTitle(provider) + " / " + value;
    }

    private CharSequence formatPromptValue(String value) {
        if (TextUtils.isEmpty(value)) {
            return getString(R.string.FlexLlmNotSet);
        }
        String singleLine = value.replace('\n', ' ').trim();
        if (singleLine.length() <= 36) {
            return singleLine;
        }
        return singleLine.substring(0, 36) + "...";
    }

    private void showModelDialog() {
        ArrayList<String> refs = new ArrayList<>();
        ArrayList<CharSequence> items = new ArrayList<>();
        if (feature == OFFICIAL_AI) {
            refs.add("");
            items.add(getString(R.string.FlexTranslationProviderTelegram));
        }
        for (int provider = FlexConfig.LLM_PROVIDER_CUSTOM; provider <= FlexConfig.LLM_PROVIDER_ANTHROPIC; ++provider) {
            ArrayList<String> models = FlexConfig.getProviderModelList(provider);
            for (int i = 0; i < models.size(); ++i) {
                String model = models.get(i);
                refs.add(FlexConfig.makeLlmModelRef(provider, model));
                items.add(getProviderApiTitle(provider) + " / " + model);
            }
        }
        if (items.isEmpty()) {
            BulletinFactory.of(this).createErrorBulletin(getString(R.string.FlexLlmNoModelsConfigured)).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(getString(R.string.FlexLlmModel));
        builder.setItems(items.toArray(new CharSequence[0]), (dialog, which) -> {
            setModelRef(refs.get(which));
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

}
