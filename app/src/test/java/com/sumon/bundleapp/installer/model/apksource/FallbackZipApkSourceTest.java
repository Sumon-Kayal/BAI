package com.sumon.bundleapp.installer.model.apksource;

import android.content.Context;
import com.sumon.bundleapp.installer.model.filedescriptor.FileDescriptor;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class FallbackZipApkSourceTest {
    @Test
    public void retriesBeforeFirstApkAndReturnsEachEntryOnce() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        byte[] bytes;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (String name : new String[]{"notes.txt", "base.apk", "split.apk"}) {
                zip.putNextEntry(new ZipEntry(name));
                zip.write(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        bytes = output.toByteArray();
        int[] opens = {0};
        FileDescriptor descriptor = new FileDescriptor() {
            @Override public String name() { return "bundle.apks"; }
            @Override public long length() { return bytes.length; }
            @Override public InputStream open() throws Exception {
                if (++opens[0] == 1)
                    throw new ZipException("simulated streaming failure before any APK");
                return new ByteArrayInputStream(bytes);
            }
        };
        try (ApkSource source = new FallbackZipApkSource(context, descriptor)) {
            assertTrue(source.nextApk());
            assertEquals("base.apk", source.getApkName());
            try (InputStream in = source.openApkInputStream()) {
                assertArrayEquals("base.apk".getBytes(java.nio.charset.StandardCharsets.UTF_8), in.readAllBytes());
            }
            assertTrue(source.nextApk());
            assertEquals("split.apk", source.getApkName());
            assertFalse(source.nextApk());
        }
        assertEquals(2, opens[0]);
    }
}
