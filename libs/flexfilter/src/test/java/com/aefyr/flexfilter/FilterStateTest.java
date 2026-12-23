package com.aefyr.flexfilter;

import android.os.Parcel;

import com.aefyr.flexfilter.builtin.filter.singlechoice.SingleChoiceFilterConfig;
import com.aefyr.flexfilter.config.core.ComplexFilterConfig;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(RobolectricTestRunner.class)
public class FilterStateTest {
    @Test
    @Config(sdk = {28, 34})
    public void selectedOptionSurvivesParcelAndCanStillBeChanged() {
        SingleChoiceFilterConfig choice = new SingleChoiceFilterConfig("split", "Split APK")
                .addOption("all", "All").addOption("yes", "Yes");
        choice.options().get(1).setSelected();
        ComplexFilterConfig config = new ComplexFilterConfig(Collections.singletonList(choice));

        Parcel parcel = Parcel.obtain();
        try {
            config.snapshot().writeToParcel(parcel, 0);
            parcel.setDataPosition(0);
            ComplexFilterConfig restored = ComplexFilterConfig.CREATOR.createFromParcel(parcel);
            SingleChoiceFilterConfig copy = (SingleChoiceFilterConfig) restored.filters().get(0);
            assertEquals("yes", copy.getSelectedOption().id());
            copy.options().get(0).setSelected();
            assertEquals("all", copy.getSelectedOption().id());
            assertFalse(copy.options().get(1).isSelected());
            assertEquals("yes", choice.getSelectedOption().id());
        } finally {
            parcel.recycle();
        }
    }
}
