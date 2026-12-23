package com.aefyr.flexfilter;

import android.os.Handler;
import android.os.Looper;

import com.aefyr.flexfilter.applier.ComplexCustomFilter;
import com.aefyr.flexfilter.applier.CustomFilter;
import com.aefyr.flexfilter.applier.LiveFilterApplier;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LiveFilterApplierTest {
    @Test
    public void failedRequestKeepsLastResultAndAllowsAnotherRequest() throws Exception {
        LiveFilterApplier<Integer> applier = new LiveFilterApplier<>();
        applyAndDrain(applier, 1, false);
        assertEquals(singletonList(1), applier.asLiveData().getValue());

        applyAndDrain(applier, 2, true);
        assertEquals(singletonList(1), applier.asLiveData().getValue());

        applyAndDrain(applier, 3, false);
        assertEquals(singletonList(3), applier.asLiveData().getValue());
    }

    @Test
    public void supersededInFlightRequestCannotChangeSelectionObserver() throws Exception {
        LiveFilterApplier<Integer> applier = new LiveFilterApplier<>();
        applyAndDrain(applier, 1, false);
        CountDownLatch firstStarted = new CountDownLatch(1);
        CountDownLatch unblockFirst = new CountDownLatch(1);
        CountDownLatch secondStarted = new CountDownLatch(1);
        CountDownLatch unblockSecond = new CountDownLatch(1);
        CountDownLatch secondReturned = new CountDownLatch(1);
        try {
            applier.apply(blockingFilter(firstStarted, unblockFirst, null), singletonList(2));
            assertTrue(firstStarted.await(5, TimeUnit.SECONDS));
            applier.apply(blockingFilter(secondStarted, unblockSecond, secondReturned), singletonList(3));
            unblockFirst.countDown();
            assertTrue(secondStarted.await(5, TimeUnit.SECONDS));
            shadowOf(Looper.getMainLooper()).idle();
            // Result 2 is obsolete, and 3 has not finished. Keep the last valid list.
            assertEquals(singletonList(1), applier.asLiveData().getValue());
        } finally {
            unblockFirst.countDown();
            unblockSecond.countDown();
        }
        assertTrue(secondReturned.await(5, TimeUnit.SECONDS));
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(singletonList(3), applier.asLiveData().getValue());
    }

    private ComplexCustomFilter<Integer> blockingFilter(CountDownLatch started, CountDownLatch unblock,
                                                         CountDownLatch returned) {
        return new ComplexCustomFilter.Builder<Integer>().add(new CustomFilter<Integer>() {
            @Override
            public List<Integer> filterComplex(List<Integer> list) {
                started.countDown();
                try {
                    if (!unblock.await(5, TimeUnit.SECONDS))
                        throw new IllegalStateException("Filter timed out");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(e);
                }
                if (returned != null)
                    new Handler(Looper.myLooper()).post(returned::countDown);
                return list;
            }
        }).build();
    }

    private void applyAndDrain(LiveFilterApplier<Integer> applier, int input, boolean fail) throws Exception {
        CountDownLatch finished = new CountDownLatch(1);
        CustomFilter<Integer> filter = new CustomFilter<>() {
            @Override
            public List<Integer> filterComplex(List<Integer> list) {
                // A message on the same worker runs only after the current request returns.
                new Handler(Looper.myLooper()).post(finished::countDown);
                if (fail)
                    throw new IllegalStateException("Test filter failed");
                return list;
            }
        };
        applier.apply(new ComplexCustomFilter.Builder<Integer>().add(filter).build(), singletonList(input));
        assertTrue("Filter worker stopped responding", finished.await(5, TimeUnit.SECONDS));
        shadowOf(Looper.getMainLooper()).idle();
    }
}
