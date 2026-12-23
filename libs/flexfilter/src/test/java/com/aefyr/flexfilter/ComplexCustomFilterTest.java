package com.aefyr.flexfilter;

import com.aefyr.flexfilter.applier.ComplexCustomFilter;
import com.aefyr.flexfilter.applier.CustomFilter;
import com.aefyr.flexfilter.applier.FilterApplier;
import com.aefyr.flexfilter.builtin.DefaultCustomFilterFactory;
import com.aefyr.flexfilter.builtin.filter.singlechoice.SingleChoiceFilterConfig;
import com.aefyr.flexfilter.config.core.ComplexFilterConfig;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ComplexCustomFilterTest {
    private final List<Integer> input = Arrays.asList(1, 2, 3);
    private final FilterApplier<Integer> applier = new FilterApplier<>();
    private final CustomFilter<Integer> removeOdd = new CustomFilter<>() {
        @Override
        public boolean filterSimple(Integer value) {
            return value % 2 != 0;
        }
    };

    @Test
    public void reusingBuilderDoesNotChangeAnEarlierFilter() {
        ComplexCustomFilter.Builder<Integer> builder = new ComplexCustomFilter.Builder<>();
        ComplexCustomFilter<Integer> first = builder.build();
        ComplexCustomFilter<Integer> second = builder.add(removeOdd).build();

        assertEquals(input, applier.apply(first, input));
        assertEquals(Collections.singletonList(2), applier.apply(second, input));
    }

    @Test
    public void unimplementedFactoryMethodDoesNotPreventOtherFilters() {
        ComplexFilterConfig config = new ComplexFilterConfig(Collections.singletonList(
                new SingleChoiceFilterConfig("split", "Split APK")));
        ComplexCustomFilter<Integer> filter = new ComplexCustomFilter.Builder<Integer>()
                .with(config, new DefaultCustomFilterFactory<>() {})
                .add(removeOdd)
                .build();

        assertEquals(Collections.singletonList(2), applier.apply(filter, input));
    }
}
