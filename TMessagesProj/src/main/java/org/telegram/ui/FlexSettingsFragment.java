package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.LiteMode;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UniversalFragment;

// Use the same section backgrounds, scrolling glass header and insets as Telegram settings.
abstract class FlexSettingsFragment extends UniversalFragment {
    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        super.createView(context);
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

    // Keep blur local to the settings dialogs. The underlying list only needs one snapshot.
    protected AlertDialog.Builder settingsDialog() {
        return new AlertDialog.Builder(getContext(), resourceProvider)
                .setDimAlpha(0.32f)
                .setBlurredBackground(LiteMode.isEnabled(LiteMode.FLAG_LIQUID_GLASS), 0.78f);
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }
}
