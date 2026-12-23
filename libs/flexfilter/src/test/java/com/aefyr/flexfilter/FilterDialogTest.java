package com.aefyr.flexfilter;

import android.os.Bundle;
import android.view.View;

import androidx.fragment.app.FragmentActivity;

import com.aefyr.flexfilter.builtin.DefaultFilterConfigViewHolderFactory;
import com.aefyr.flexfilter.builtin.filter.singlechoice.SingleChoiceFilterConfig;
import com.aefyr.flexfilter.config.core.ComplexFilterConfig;
import com.aefyr.flexfilter.ui.FilterDialog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.Collections;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class FilterDialogTest {
    public static class HostActivity extends FragmentActivity implements FilterDialog.OnApplyConfigListener {
        final IllegalArgumentException error = new IllegalArgumentException("Listener failed");

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            setTheme(com.google.android.material.R.style.Theme_MaterialComponents_Light_NoActionBar);
            super.onCreate(savedInstanceState);
        }

        @Override
        public void onApplyConfig(ComplexFilterConfig config) {
            throw error;
        }
    }

    @Test
    public void sheetShowsChoicesAndPropagatesOriginalListenerFailure() {
        try (ActivityController<HostActivity> controller = Robolectric.buildActivity(HostActivity.class).setup()) {
            HostActivity host = controller.get();
            SingleChoiceFilterConfig choice = new SingleChoiceFilterConfig("split", "Split APK")
                    .addOption("all", "All").addOption("yes", "Yes");
            choice.options().get(0).setSelected();
            ComplexFilterConfig config = new ComplexFilterConfig(Collections.singletonList(choice));
            FilterDialog dialog = FilterDialog.newInstance("Filter", config, DefaultFilterConfigViewHolderFactory.class);
            dialog.showNow(host.getSupportFragmentManager(), "filter");

            View content = dialog.requireDialog().findViewById(R.id.container_bottom_sheet_dialog_base_content);
            View apply = dialog.requireDialog().findViewById(R.id.button_bottom_sheet_dialog_base_ok);
            View sheet = (View) content.getParent();
            sheet.measure(View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.AT_MOST));
            assertTrue(content.getMeasuredHeight() > 0);
            assertTrue(apply.getMeasuredHeight() > 0);
            assertSame(host.error, assertThrows(IllegalArgumentException.class, apply::performClick));
        }
    }
}
