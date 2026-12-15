package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.os.Build;
import android.view.View;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.SettingsActivity.SettingCell;
import org.telegram.utils.glass.GlassEngine;

import java.util.ArrayList;

public class FlexSettingsActivity extends FlexSettingsFragment {

    private static final int ID_ENHANCED_DOWNLOAD = 2;
    private static final int ID_DISABLE_WEBRTC = 3;
    private static final int ID_SHOW_DC_INFO = 4;
    private static final int ID_MARKDOWN = 5;
    private static final int ID_TRANSLATE = 6;
    private static final int ID_HIDE_MAIN_TABS = 7;
    private static final int ID_DISABLE_UI_TRANSPARENCY = 8;
    private static final int ID_DISABLE_UI_BLUR = 9;
    private static final int ID_LLM_SETTINGS = 10;
    private static final int ID_FILE_MANAGEMENT = 11;
    private static final int ID_DISABLE_NO_FORWARDS_RESTRICTIONS = 12;
    private static final int ID_DEFAULT_VIDEO_QUALITY = 13;
    private static final int ID_DEFAULT_PHOTO_QUALITY = 14;
    private static final int ID_AUTO_RETRY_FAILED_MEDIA = 15;
    private static final int ID_DISABLE_CHANNEL_SWIPE_NEXT = 16;
    private static final int ID_LAZY_ATTACH_CAMERA = 17;
    private static final int ID_FORWARD_HIDE_SOURCE = 18;
    private static final int ID_FORWARD_HIDE_CAPTION = 19;
    private static final int ID_AD_BLOCK = 20;
    private static final int ID_PLUS_ONE_SEND_MODE = 21;
    private static final int ID_LIQUID_GLASS = 22;
    private static final int ID_INTERFACE_STYLE = 23;
    private static final int ID_CHAT = 100;
    private static final int ID_DATA = 101;
    private static final int ID_LANGUAGE = 102;
    private static final int ID_NOTIFICATIONS = 103;

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.FlexSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(SettingCell.Factory.of(ID_INTERFACE_STYLE, IconBackgroundColors.SAND_GOLD.top, IconBackgroundColors.SAND_GOLD.bottom,
                R.drawable.settings_features, getString(R.string.FlexInterfaceStyle), null, styleNames()[FlexConfig.getUiStyle().ordinal()]));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.DataSettings)));
        addDataItems(items);
        items.add(UItem.asShadow(getString(R.string.FlexDefaultVideoQualityInfo)));

        items.add(UItem.asHeader(getString(R.string.ChatSettings)));
        addChatItems(items);
        items.add(UItem.asShadow(getString(R.string.FlexChatSettingsInfo)));

        items.add(UItem.asHeader(getString(R.string.FlexForwardingSettings)));
        addForwardingItems(items);
        items.add(UItem.asShadow(getString(R.string.FlexForwardingSettingsInfo) + "\n\n" + getString(R.string.FlexDisableNoForwardsRestrictionsInfo)));

        items.add(UItem.asHeader(getString(R.string.Calls)));
        items.add(settingSwitch(ID_DISABLE_WEBRTC, getString(R.string.FlexDisableWebrtc)).setChecked(FlexConfig.isWebRtcDisabled()));
        items.add(UItem.asShadow(getString(R.string.FlexFeaturesInfo)));

        items.add(UItem.asHeader(getString(R.string.ChangeChannelNameColor2)));
        addAppearanceItems(items);
        items.add(UItem.asShadow(getString(R.string.FlexHideMainTabsInfo)));

        items.add(UItem.asHeader(getString(R.string.General)));
        addGeneralItems(items);
        items.add(UItem.asShadow(getString(R.string.FlexSettingsInfo)));

        items.add(UItem.asHeader(getString(R.string.FlexQuickAccess)));
        addQuickAccessItems(items);
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_INTERFACE_STYLE:
                showStyleDialog();
                break;
            case ID_ENHANCED_DOWNLOAD:
                showDownloadSpeedBoostDialog();
                break;
            case ID_DEFAULT_VIDEO_QUALITY:
                showDefaultVideoQualityDialog();
                break;
            case ID_DEFAULT_PHOTO_QUALITY:
                SharedConfig.photoHighQualityDefault = !SharedConfig.photoHighQualityDefault;
                SharedConfig.saveConfig();
                refreshItems();
                break;
            case ID_AUTO_RETRY_FAILED_MEDIA:
                SharedConfig.toggleAutoRetryFailedMediaDownloads();
                refreshItems();
                break;
            case ID_DISABLE_CHANNEL_SWIPE_NEXT:
                SharedConfig.toggleDisableChannelSwipeNext();
                refreshItems();
                break;
            case ID_LAZY_ATTACH_CAMERA:
                SharedConfig.toggleLazyAttachCamera();
                refreshItems();
                break;
            case ID_DISABLE_WEBRTC:
                FlexConfig.setWebRtcDisabled(!FlexConfig.isWebRtcDisabled());
                refreshItems();
                break;
            case ID_DISABLE_NO_FORWARDS_RESTRICTIONS:
                FlexConfig.setNoForwardsRestrictionsDisabled(!FlexConfig.isNoForwardsRestrictionsDisabled());
                refreshItems();
                break;
            case ID_FORWARD_HIDE_SOURCE:
                FlexConfig.setForwardingSourceHiddenByDefault(!FlexConfig.isForwardingSourceHiddenByDefault());
                refreshItems();
                break;
            case ID_FORWARD_HIDE_CAPTION:
                FlexConfig.setForwardingCaptionHiddenByDefault(!FlexConfig.isForwardingCaptionHiddenByDefault());
                refreshItems();
                break;
            case ID_PLUS_ONE_SEND_MODE:
                showPlusOneSendModeDialog();
                break;
            case ID_SHOW_DC_INFO:
                FlexConfig.setDcInfoEnabled(!FlexConfig.isDcInfoEnabled());
                refreshItems();
                break;
            case ID_HIDE_MAIN_TABS:
                FlexConfig.setMainTabsHidden(!FlexConfig.isMainTabsHidden());
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.mainTabsVisibilityToggled);
                refreshItems();
                break;
            case ID_LIQUID_GLASS:
            case ID_DISABLE_UI_TRANSPARENCY:
            case ID_DISABLE_UI_BLUR:
                if (item.id == ID_LIQUID_GLASS) {
                    boolean enable = !item.checked;
                    if (enable) {
                        FlexConfig.setUiTransparencyDisabled(false);
                        FlexConfig.setUiBlurDisabled(false);
                    }
                    LiteMode.toggleFlag(LiteMode.FLAG_LIQUID_GLASS, enable);
                } else if (item.id == ID_DISABLE_UI_TRANSPARENCY) {
                    FlexConfig.setUiTransparencyDisabled(!FlexConfig.isUiTransparencyDisabled());
                } else {
                    FlexConfig.setUiBlurDisabled(!FlexConfig.isUiBlurDisabled());
                }
                GlassEngine.getCurrentGlassSettings();
                Theme.refreshThemeColors();
                refreshItems();
                break;
            case ID_MARKDOWN:
                presentFragment(new FlexMarkdownSettingsActivity());
                break;
            case ID_TRANSLATE:
                presentFragment(new FlexTranslateSettingsActivity());
                break;
            case ID_FILE_MANAGEMENT:
                presentFragment(new FlexFileSettingsActivity());
                break;
            case ID_LLM_SETTINGS:
                presentFragment(new FlexLlmSettingsActivity());
                break;
            case ID_AD_BLOCK:
                presentFragment(new FlexAdBlockSettingsActivity());
                break;
            case ID_CHAT:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
            case ID_DATA:
                presentFragment(new DataSettingsActivity());
                break;
            case ID_LANGUAGE:
                presentFragment(new LanguageSelectActivity());
                break;
            case ID_NOTIFICATIONS:
                presentFragment(new NotificationsSettingsActivity());
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private String[] styleNames() {
        return new String[]{getString(R.string.LiteOptionsLiquidGlass), "Material Design 2", "Material Design 3"};
    }

    private void showStyleDialog() {
        String title = getString(R.string.FlexInterfaceStyle);
        android.content.DialogInterface.OnClickListener select = (dialog, which) -> {
            dialog.dismiss();
            FlexConfig.UiStyle style = FlexConfig.UiStyle.values()[which];
            if (style == FlexConfig.getUiStyle()) return;
            FlexConfig.setUiStyle(style);
            GlassEngine.getCurrentGlassSettings();
            // Rebuild the open settings and the tabs beneath them, preserving the fragment stack.
            AndroidUtilities.runOnUIThread(() -> parentLayout.rebuildAllFragmentViews(true, true));
        };
        if (useSimpleActionBar()) {
            AlertDialog.Builder builder = settingsDialog();
            builder.setTitle(title);
            builder.setItems(styleNames(), select);
            showDialog(builder.create());
        } else {
            showDialog(new MaterialAlertDialogBuilder(materialContext(getContext(), resourceProvider))
                    .setTitle(title)
                    .setSingleChoiceItems(styleNames(), FlexConfig.getUiStyle().ordinal(), select)
                    .setNegativeButton(getString(R.string.Cancel), null)
                    .create());
        }
    }

    private void addDataItems(ArrayList<UItem> items) {
        items.add(UItem.asButton(ID_ENHANCED_DOWNLOAD, R.drawable.msg_speed, getString(R.string.FlexEnhancedDownload), getDownloadSpeedBoostTitle()));
        items.add(UItem.asButton(ID_DEFAULT_VIDEO_QUALITY, R.drawable.video_settings, getString(R.string.FlexDefaultVideoQuality), getDefaultVideoQualityTitle()));
        items.add(settingSwitch(ID_DEFAULT_PHOTO_QUALITY, getString(R.string.FlexDefaultPhotoQuality)).setChecked(SharedConfig.photoHighQualityDefault));
        items.add(settingSwitch(ID_AUTO_RETRY_FAILED_MEDIA, getString(R.string.FlexAutoRetryFailedMedia)).setChecked(SharedConfig.autoRetryFailedMediaDownloads));
        items.add(SettingCell.Factory.of(ID_FILE_MANAGEMENT, IconBackgroundColors.SAND_ALT.top, IconBackgroundColors.SAND_ALT.bottom, R.drawable.settings_folders, getString(R.string.FlexFileManagement)));
    }

    private void addChatItems(ArrayList<UItem> items) {
        items.add(SettingCell.Factory.of(ID_TRANSLATE, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_language, getString(R.string.FlexTranslationSettings)));
        items.add(SettingCell.Factory.of(ID_MARKDOWN, IconBackgroundColors.SAND_GOLD.top, IconBackgroundColors.SAND_GOLD.bottom, R.drawable.settings_policy, getString(R.string.FlexMarkdownSettings)));
        items.add(SettingCell.Factory.of(ID_AD_BLOCK, IconBackgroundColors.GREEN.top, IconBackgroundColors.GREEN.bottom, R.drawable.settings_privacy, getString(R.string.FlexAdBlockSettings)));
        items.add(settingSwitch(ID_LAZY_ATTACH_CAMERA, getString(R.string.FlexLazyAttachCamera)).setChecked(SharedConfig.lazyAttachCamera));
        items.add(settingSwitch(ID_DISABLE_CHANNEL_SWIPE_NEXT, getString(R.string.FlexDisableChannelSwipeNext)).setChecked(SharedConfig.disableChannelSwipeNext));
    }

    private void addForwardingItems(ArrayList<UItem> items) {
        items.add(UItem.asButton(ID_PLUS_ONE_SEND_MODE, R.drawable.msg_filled_plus, getString(R.string.FlexPlusOneSendMode), getPlusOneSendModeTitle()));
        items.add(settingSwitch(ID_FORWARD_HIDE_SOURCE, getString(R.string.FlexForwardHideSourceDefault)).setChecked(FlexConfig.isForwardingSourceHiddenByDefault()));
        items.add(settingSwitch(ID_FORWARD_HIDE_CAPTION, getString(R.string.FlexForwardHideCaptionDefault)).setChecked(FlexConfig.isForwardingCaptionHiddenByDefault()));
        items.add(settingSwitch(ID_DISABLE_NO_FORWARDS_RESTRICTIONS, getString(R.string.FlexDisableNoForwardsRestrictions)).setChecked(FlexConfig.isNoForwardsRestrictionsDisabled()));
    }

    private void addAppearanceItems(ArrayList<UItem> items) {
        items.add(settingSwitch(ID_HIDE_MAIN_TABS, getString(R.string.FlexHideMainTabs)).setChecked(FlexConfig.isMainTabsHidden()));
        items.add(settingSwitch(ID_SHOW_DC_INFO, getString(R.string.FlexShowDcInfo)).setChecked(FlexConfig.isDcInfoEnabled()));
        if (!useSimpleActionBar()) return;
        if (Build.VERSION.SDK_INT >= 33 && SharedConfig.canBlurChat()) {
            // Show the saved choice even while battery saving temporarily suspends effects.
            boolean liquid = LiteMode.isEnabledSetting(LiteMode.FLAG_LIQUID_GLASS) && LiteMode.isEnabledSetting(LiteMode.FLAG_CHAT_BLUR)
                    && !FlexConfig.isUiBlurDisabled() && !FlexConfig.isUiTransparencyDisabled();
            items.add(settingSwitch(ID_LIQUID_GLASS, getString(R.string.LiteOptionsLiquidGlass)).setChecked(liquid));
        }
        items.add(settingSwitch(ID_DISABLE_UI_TRANSPARENCY, getString(R.string.FlexDisableUiTransparency)).setChecked(FlexConfig.isUiTransparencyDisabled()));
        items.add(settingSwitch(ID_DISABLE_UI_BLUR, getString(R.string.FlexDisableUiBlur)).setChecked(FlexConfig.isUiBlurDisabled()));
    }

    private void addGeneralItems(ArrayList<UItem> items) {
        items.add(SettingCell.Factory.of(ID_LLM_SETTINGS, IconBackgroundColors.SAND.top, IconBackgroundColors.SAND.bottom, R.drawable.settings_features, getString(R.string.FlexLlmSettings)));
    }

    private void addQuickAccessItems(ArrayList<UItem> items) {
        items.add(SettingCell.Factory.of(ID_CHAT, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_chat, getString(R.string.ChatSettings)));
        items.add(SettingCell.Factory.of(ID_DATA, IconBackgroundColors.SAND_DEEP.top, IconBackgroundColors.SAND_DEEP.bottom, R.drawable.settings_data, getString(R.string.DataSettings)));
        items.add(SettingCell.Factory.of(ID_LANGUAGE, IconBackgroundColors.PURPLE.top, IconBackgroundColors.PURPLE.bottom, R.drawable.settings_language, getString(R.string.Language)));
        items.add(SettingCell.Factory.of(ID_NOTIFICATIONS, IconBackgroundColors.RED.top, IconBackgroundColors.RED.bottom, R.drawable.settings_sounds, getString(R.string.NotificationsAndSounds)));
    }

    private void refreshItems() {
        listView.adapter.update(true);
    }

    private void showDownloadSpeedBoostDialog() {
        CharSequence[] items = new CharSequence[] {
            getString(R.string.FlexDownloadSpeedBoostOff),
            getString(R.string.FlexDownloadSpeedBoostAverage),
            getString(R.string.FlexDownloadSpeedBoostExtreme)
        };
        AlertDialog.Builder builder = settingsDialog();
        builder.setTitle(getString(R.string.FlexEnhancedDownload));
        builder.setItems(items, (dialog, which) -> {
            FlexConfig.setDownloadSpeedBoost(which);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private CharSequence getDownloadSpeedBoostTitle() {
        int boost = FlexConfig.getDownloadSpeedBoost();
        if (boost == FlexConfig.BOOST_EXTREME) {
            return getString(R.string.FlexDownloadSpeedBoostExtreme);
        }
        if (boost == FlexConfig.BOOST_AVERAGE) {
            return getString(R.string.FlexDownloadSpeedBoostAverage);
        }
        return getString(R.string.FlexDownloadSpeedBoostOff);
    }

    private void showDefaultVideoQualityDialog() {
        int[] values = new int[] {
            FlexConfig.VIDEO_QUALITY_DEFAULT_HIGHEST,
            FlexConfig.VIDEO_QUALITY_DEFAULT_AUTO,
            FlexConfig.VIDEO_QUALITY_DEFAULT_ORIGINAL,
            2160,
            1440,
            1080,
            720,
            480,
            360,
            240,
            144
        };
        CharSequence[] items = new CharSequence[values.length];
        for (int i = 0; i < values.length; ++i) {
            items[i] = getDefaultVideoQualityTitle(values[i]);
        }
        AlertDialog.Builder builder = settingsDialog();
        builder.setTitle(getString(R.string.FlexDefaultVideoQuality));
        builder.setItems(items, (dialog, which) -> {
            FlexConfig.setDefaultVideoQuality(values[which]);
            listView.adapter.update(true);
        });
        showDialog(builder.create());
    }

    private CharSequence getDefaultVideoQualityTitle() {
        return getDefaultVideoQualityTitle(FlexConfig.getDefaultVideoQuality());
    }

    private CharSequence getDefaultVideoQualityTitle(int value) {
        if (value == FlexConfig.VIDEO_QUALITY_DEFAULT_HIGHEST) {
            return getString(R.string.FlexDefaultVideoQualityHighest);
        }
        if (value == FlexConfig.VIDEO_QUALITY_DEFAULT_AUTO) {
            return getString(R.string.QualityAuto);
        }
        if (value == FlexConfig.VIDEO_QUALITY_DEFAULT_ORIGINAL) {
            return getString(R.string.QualityOriginal);
        }
        return value + "p";
    }

    private void showPlusOneSendModeDialog() {
        CharSequence[] items = new CharSequence[] {
            getString(R.string.FlexPlusOneMessageOnly),
            getString(R.string.FlexPlusOneWithForward)
        };
        AlertDialog.Builder builder = settingsDialog();
        builder.setTitle(getString(R.string.FlexPlusOneSendMode));
        builder.setItems(items, (dialog, which) -> {
            FlexConfig.setPlusOneMessageOnly(which == 0);
            refreshItems();
        });
        showDialog(builder.create());
    }

    private CharSequence getPlusOneSendModeTitle() {
        return getString(FlexConfig.isPlusOneMessageOnly()
            ? R.string.FlexPlusOneMessageOnly
            : R.string.FlexPlusOneWithForward);
    }
}
