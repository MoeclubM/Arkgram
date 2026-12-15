package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.switchmaterial.SwitchMaterial;

import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LiteMode;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.Components.UniversalFragment;

// Use the same section backgrounds, scrolling glass header and insets as Telegram settings.
abstract class FlexSettingsFragment extends UniversalFragment {
    @Override
    protected boolean useSimpleActionBar() {
        return FlexConfig.getUiStyle() == FlexConfig.UiStyle.GLASS;
    }

    static Context materialContext(Context context, Theme.ResourcesProvider resources) {
        boolean dark = resources != null ? resources.isDark() : Theme.isCurrentThemeDark();
        boolean md3 = FlexConfig.getUiStyle() == FlexConfig.UiStyle.MD3;
        return new ContextThemeWrapper(context, md3
                ? (dark ? R.style.ArkMaterial3Dark : R.style.ArkMaterial3)
                : (dark ? R.style.ArkMaterial2Dark : R.style.ArkMaterial2));
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(useSimpleActionBar());
        super.createView(context);
        if (!useSimpleActionBar()) {
            // Keep the standard app bar above the list. MD2 uses flat groups, MD3 inset surfaces.
            boolean md3 = FlexConfig.getUiStyle() == FlexConfig.UiStyle.MD3;
            listView.setSections(md3 ? dp(12) : 0, md3 ? dp(16) : 0, false);
            listView.setSectionsDrawBackground(true);
            actionBar.setCastShadows(!md3);
            return fragmentView;
        }
        // Share the action bar capture. Scrolling changes only the pill's opacity, never its factory.
        simpleActionBar.setTitleGlass(true);
        simpleActionBar.setTitleMinSideInset(dp(78));
        listView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView view, int dx, int dy) {
                View first = view.getLayoutManager().findViewByPosition(0);
                float progress = first == null ? 1f : (view.getPaddingTop() - first.getTop()) / (float) dp(36);
                simpleActionBar.setScrolledTitleAlpha(Math.max(0f, Math.min(1f, progress)));
            }
        });
        listView.setSections(dp(16), dp(22), false);
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    protected UItem settingSwitch(int id, CharSequence text) {
        if (useSimpleActionBar()) return UItem.asCheck(id, text);
        UItem item = MaterialSwitchRow.create(id, text);
        item.clickCallback = v -> onClick(item, v, listView.getChildAdapterPosition((View) v.getParent()), 0, 0);
        return item;
    }

    // Let Material own the thumb drag and accessibility, and keep the same settings callbacks as Telegram.
    private static final class MaterialSwitchRow extends UItem.UItemFactory<FrameLayout> {
        static { setup(new MaterialSwitchRow()); }

        static UItem create(int id, CharSequence text) {
            UItem item = UItem.ofFactory(MaterialSwitchRow.class);
            item.id = id;
            item.text = text;
            return item;
        }

        @Override
        public FrameLayout createView(Context context, RecyclerListView list, int account, int guid, Theme.ResourcesProvider resources) {
            FrameLayout row = new FrameLayout(context);
            // Telegram's LinearLayoutManager defaults to WRAP_CONTENT on both axes.
            row.setLayoutParams(new RecyclerView.LayoutParams(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            Context themed = materialContext(context, resources);
            SwitchCompat control = FlexConfig.getUiStyle() == FlexConfig.UiStyle.MD3
                    ? new MaterialSwitch(themed) : new SwitchMaterial(themed);
            control.setLayoutDirection(LocaleController.isRTL ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            control.setPaddingRelative(dp(20), dp(8), dp(16), dp(8));
            control.setMinHeight(dp(52));
            control.setSwitchPadding(dp(12));
            control.setTextSize(16);
            ThemeBind.textColor(control, Theme.key_windowBackgroundWhiteBlackText, resources);
            row.addView(control, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            return row;
        }

        @Override
        public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView list) {
            SwitchCompat control = (SwitchCompat) ((FrameLayout) view).getChildAt(0);
            control.setOnCheckedChangeListener(null);
            control.setText(item.text);
            control.setChecked(item.checked);
            control.setOnCheckedChangeListener((button, checked) -> item.clickCallback.onClick(button));
        }

        @Override
        public boolean contentsEquals(UItem a, UItem b) {
            return a.checked == b.checked && a.enabled == b.enabled;
        }
    }

    // Keep blur local to the settings dialogs. The underlying list only needs one snapshot.
    protected AlertDialog.Builder settingsDialog() {
        return new AlertDialog.Builder(getContext(), resourceProvider)
                .setDimAlpha(0.32f)
                .setBlurredBackground(LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS), 0.78f);
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return useSimpleActionBar() ? listView : null;
    }
}
