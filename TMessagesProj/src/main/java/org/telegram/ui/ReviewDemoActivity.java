package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.telegram.messenger.FlexConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.DialogCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SectionsScrollView;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.impl.BlurredBackgroundProviderImpl;
import org.telegram.ui.Components.glass.GlassTabView;

/** Local sample data. Never activates a UserConfig or creates a Telegram session. */
public class ReviewDemoActivity extends BaseFragment {
    public static final String PHONE = "12025550100";
    private static final int[] NAMES = {R.string.ReviewDemoContactOne, R.string.ReviewDemoContactTwo, R.string.ReviewDemoContactThree};
    private static final int[] MESSAGES = {R.string.ReviewDemoMessageOne, R.string.ReviewDemoMessageTwo, R.string.ReviewDemoMessageThree};
    private SectionsScrollView scroll;
    private LinearLayout content;
    private int currentPage;
    private MainTabsLayout navigation;
    private final GlassTabView[] tabs = new GlassTabView[4];

    @Override
    protected boolean useSimpleActionBar() {
        return FlexConfig.getUiStyle() == FlexConfig.UiStyle.GLASS;
    }

    @Override
    protected SectionsScrollView getScrollViewForSimpleGlass() {
        return useSimpleActionBar() ? scroll : null;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        final boolean glass = useSimpleActionBar();
        ActionBar.ActionBarMenuOnItemClick back = new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        };
        if (glass) {
            simpleActionBar.setTitle(getString(R.string.ReviewDemoTitle));
            simpleActionBar.setSubtitle(getString(R.string.ReviewDemoOffline));
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
            simpleActionBar.setActionBarMenuOnItemClick(back);
        } else {
            actionBar.setTitle(getString(R.string.ReviewDemoTitle));
            actionBar.setSubtitle(getString(R.string.ReviewDemoOffline));
            actionBar.setBackButtonImage(R.drawable.ic_ab_back);
            actionBar.setActionBarMenuOnItemClick(back);
        }

        FrameLayout root = new FrameLayout(context);
        fragmentView = root;
        content = new SectionsScrollView.SectionsLinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll = new SectionsScrollView(context, content, getResourceProvider());
        scroll.setDrawBackground(true);
        // The last row clears the dock at rest, but scrolls under its live glass.
        content.setPadding(dp(12), dp(12), dp(12), dp(MainTabsLayout.dockHeight()));
        scroll.addView(content);
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        navigation = new MainTabsLayout(context, getResourceProvider());
        navigation.setNavigationDock();
        int sideMargin = glass ? 11 : 0;
        if (glass) {
            BlurredBackgroundDrawable background = getBaseSimpleGlass().factory.create(navigation,
                    BlurredBackgroundProviderImpl.mainTabs(getResourceProvider()));
            background.setPadding(dp(DialogsActivity.MAIN_TABS_MARGIN));
            background.setRadius(dp(DialogsActivity.MAIN_TABS_HEIGHT / 2f));
            navigation.setBackground(background);
        }
        GlassTabView.TabAnimation[] icons = {GlassTabView.TabAnimation.CHATS, GlassTabView.TabAnimation.CONTACTS,
                GlassTabView.TabAnimation.SETTINGS, GlassTabView.TabAnimation.CONTACTS};
        int[] titles = {R.string.MainTabsChats, R.string.MainTabsContacts, R.string.Settings, R.string.MainTabsProfile};
        for (int i = 0; i < tabs.length; i++) {
            final int position = i;
            tabs[i] = GlassTabView.createMainTab(context, getResourceProvider(), icons[i], titles[i]);
            tabs[i].setNavigationDockStyle();
            tabs[i].setOnClickListener(v -> showPage(position));
            navigation.addView(tabs[i]);
            navigation.setViewVisible(tabs[i], true, false);
        }
        root.addView(navigation, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT,
                MainTabsLayout.dockHeight(), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, sideMargin, 0, sideMargin, 0));
        showPage(currentPage);
        return fragmentView;
    }

    private void showPage(int position) {
        currentPage = position;
        navigation.setSelectedPosition(position, content.getChildCount() > 0);
        navigation.setTabSelected(tabs[position], true);
        content.removeAllViews();
        Context context = content.getContext();
        TextInfoPrivacyCell notice = new TextInfoPrivacyCell(context);
        notice.setText(getString(R.string.ReviewDemoInfo));
        content.addView(notice);
        if (position == 0) {
            for (int i = 0; i < NAMES.length; i++) {
                final int index = i;
                DialogCell.CustomDialog dialog = new DialogCell.CustomDialog();
                dialog.id = i;
                dialog.name = getString(NAMES[i]);
                dialog.message = getString(MESSAGES[i]);
                dialog.date = (int) (System.currentTimeMillis() / 1000) - i * 3600;
                dialog.unread_count = i == 0 ? 2 : 0;
                dialog.pinned = i == 0;
                dialog.sent = DialogCell.SENT_STATE_NOTHING;
                DialogCell cell = new DialogCell(null, context, false, false, currentAccount, getResourceProvider());
                cell.setDialog(dialog);
                cell.useSeparator = i < NAMES.length - 1;
                cell.setOnClickListener(v -> presentFragment(new ReviewDemoChatActivity(getString(NAMES[index]), getString(MESSAGES[index]))));
                content.addView(cell);
            }
        } else if (position == 1) {
            for (int i = 0; i < NAMES.length; i++) {
                final int index = i;
                TextSettingsCell cell = new TextSettingsCell(context);
                cell.setText(getString(NAMES[i]), true);
                cell.setOnClickListener(v -> presentFragment(new ReviewDemoChatActivity(getString(NAMES[index]), getString(MESSAGES[index]))));
                content.addView(cell);
            }
        } else if (position == 2) {
            int[] labels = {R.string.FlexSettings, R.string.FlexLlmSettings, R.string.FlexTranslationSettings, R.string.FlexAdBlockSettings,
                    R.string.PrivacyPolicy, R.string.ArkGramAccountDeletion};
            for (int i = 0; i < labels.length; i++) {
                final int index = i;
                TextSettingsCell cell = new TextSettingsCell(context);
                cell.setText(getString(labels[i]), true);
                cell.setOnClickListener(v -> {
                    if (index >= 4) {
                        Browser.openUrl(getParentActivity(), context.getString(index == 4
                                ? R.string.ArkGramPrivacyPolicyUrl : R.string.ArkGramAccountDeletionUrl));
                    } else {
                        presentFragment(index == 0 ? new FlexSettingsActivity()
                                : index == 1 ? new FlexLlmSettingsActivity()
                                : index == 2 ? new FlexTranslateSettingsActivity() : new FlexAdBlockSettingsActivity());
                    }
                });
                content.addView(cell);
            }
        } else {
            TextInfoPrivacyCell profile = new TextInfoPrivacyCell(context);
            profile.setText(getString(R.string.ReviewDemoTitle) + "\n+1 202-555-0100\n" + getString(R.string.ReviewDemoOffline));
            content.addView(profile);
        }
    }
}
