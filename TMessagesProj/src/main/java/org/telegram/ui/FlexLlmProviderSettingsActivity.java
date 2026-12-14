package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.text.InputType;
import android.text.TextUtils;
import android.view.View;

import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.FlexLlmHelper;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FlexLlmProviderSettingsActivity extends FlexSettingsFragment {

    private static final int ID_API_URL = 1;
    private static final int ID_API_KEY = 2;
    private static final int ID_API_TYPE = 3;
    private static final int ID_ADD_MODEL = 4;
    private static final int ID_FETCH_MODELS = 5;
    private static final int ID_MODEL_BASE = 1000;

    private final int provider;

    public FlexLlmProviderSettingsActivity(int provider) {
        this.provider = provider;
    }

    @Override
    protected CharSequence getTitle() {
        return FlexLlmFeatureSettingsActivity.getProviderTitle(provider);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.FlexLlmProviderConfig)));
        items.add(UItem.asButton(ID_API_TYPE, R.drawable.msg2_data, getString(R.string.FlexLlmApiType), FlexLlmFeatureSettingsActivity.getApiTypeTitle(FlexConfig.getProviderApiType(provider))));
        items.add(UItem.asButton(ID_API_URL, R.drawable.msg2_data, getString(R.string.FlexLlmApiUrl), formatPlainValue(FlexConfig.getProviderApiUrl(provider))));
        items.add(UItem.asButton(ID_API_KEY, R.drawable.msg_translate, getString(R.string.FlexLlmApiKey), FlexSettingsTextInput.maskSecret(FlexConfig.getProviderApiKey(provider), R.string.FlexLlmNotSet)));
        items.add(UItem.asShadow(getString(R.string.FlexLlmApiUrlHint)));
        items.add(UItem.asHeader(getString(R.string.FlexLlmModels)));
        items.add(UItem.asButton(ID_ADD_MODEL, R.drawable.msg_filled_plus, getString(R.string.FlexLlmAddModel)));
        items.add(UItem.asButton(ID_FETCH_MODELS, R.drawable.msg2_data, getString(R.string.FlexLlmFetchModels)));
        ArrayList<String> models = FlexConfig.getProviderModelList(provider);
        for (int i = 0; i < models.size(); ++i) {
            items.add(UItem.asButton(ID_MODEL_BASE + i, R.drawable.menu_feature_code, models.get(i), getString(R.string.Delete)));
        }
        items.add(UItem.asShadow(getString(R.string.FlexLlmModelsHint)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_API_URL) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexLlmApiUrl), getString(R.string.FlexLlmApiUrlHint), null, FlexConfig.getProviderApiUrl(provider), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, R.string.Done, R.string.FlexLlmClearValue, value -> {
                FlexConfig.setProviderApiUrl(provider, value);
                listView.adapter.update(true);
            });
        } else if (item.id == ID_API_TYPE) {
            showApiTypeDialog();
        } else if (item.id == ID_API_KEY) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexLlmApiKey), null, null, FlexConfig.getProviderApiKey(provider), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, R.string.Done, R.string.FlexLlmClearValue, value -> {
                FlexConfig.setProviderApiKey(provider, value);
                listView.adapter.update(true);
            });
        } else if (item.id == ID_ADD_MODEL) {
            FlexSettingsTextInput.show(this, getString(R.string.FlexLlmAddModel), getString(R.string.FlexLlmModelHint), null, "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, R.string.Add, 0, value -> {
                addModel(value);
                listView.adapter.update(true);
            });
        } else if (item.id == ID_FETCH_MODELS) {
            fetchModels();
        } else if (item.id >= ID_MODEL_BASE) {
            ArrayList<String> models = FlexConfig.getProviderModelList(provider);
            int index = item.id - ID_MODEL_BASE;
            if (index < models.size()) {
                showRemoveModelDialog(models.get(index));
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private CharSequence formatPlainValue(String value) {
        return TextUtils.isEmpty(value) ? getString(R.string.FlexLlmNotSet) : value;
    }


    private void addModel(String value) {
        String model = value == null ? "" : value.trim();
        if (model.isEmpty()) {
            return;
        }
        ArrayList<String> models = FlexConfig.getProviderModelList(provider);
        if (!models.contains(model)) {
            models.add(model);
            FlexConfig.setProviderModelsText(provider, TextUtils.join("\n", models));
        }
    }

    private void removeModel(String value) {
        ArrayList<String> models = FlexConfig.getProviderModelList(provider);
        if (models.remove(value)) {
            FlexConfig.setProviderModelsText(provider, TextUtils.join("\n", models));
        }
    }

    private void fetchModels() {
        FlexLlmHelper.requestModels(FlexConfig.getProviderApiType(provider), FlexConfig.getProviderApiUrl(provider), FlexConfig.getProviderApiKey(provider), (models, error) -> {
            if (!TextUtils.isEmpty(error)) {
                BulletinFactory.of(this).createErrorBulletin(error).show();
                return;
            }
            CharSequence[] items = new CharSequence[models.size()];
            for (int i = 0; i < models.size(); ++i) {
                items[i] = models.get(i);
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), resourceProvider);
            builder.setTitle(getString(R.string.FlexLlmFetchModels));
            builder.setItems(items, (dialog, which) -> {
                addModel(models.get(which));
                listView.adapter.update(true);
            });
            showDialog(builder.create());
        });
    }

    private void showApiTypeDialog() {
        int[] values = new int[] {
            FlexConfig.LLM_API_TYPE_CHAT_COMPLETIONS,
            FlexConfig.LLM_API_TYPE_RESPONSES,
            FlexConfig.LLM_API_TYPE_CLAUDE_MESSAGES
        };
        CharSequence[] items = new CharSequence[values.length];
        for (int i = 0; i < values.length; ++i) {
            items[i] = FlexLlmFeatureSettingsActivity.getApiTypeTitle(values[i]);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), resourceProvider);
        builder.setTitle(getString(R.string.FlexLlmApiType));
        builder.setItems(items, (dialog, which) -> {
            FlexConfig.setProviderApiType(provider, values[which]);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private void showRemoveModelDialog(String model) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), resourceProvider);
        builder.setTitle(getString(R.string.FlexLlmModel));
        builder.setMessage(model);
        builder.setPositiveButton(getString(R.string.Delete), (dialog, which) -> {
            removeModel(model);
            listView.adapter.update(true);
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

}
