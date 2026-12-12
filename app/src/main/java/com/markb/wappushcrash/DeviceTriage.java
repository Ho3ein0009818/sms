package com.markb.wappushcrash;

import android.os.Build;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DeviceTriage {

    public static String getPatchStatus() {
        String patch = Build.VERSION.SECURITY_PATCH;
        String model = Build.MODEL;
        String release = Build.VERSION.RELEASE;

        if (patch == null || patch.isEmpty()) {
            return "Device: " + model + " (Android " + release + ")\nVerdict: UNKNOWN (Patch level unreadable)";
        }

        int cmp = patch.compareTo("2026-11-01");
        String verdict = (cmp >= 0) ? "PATCHED (Safe)" : "EXPOSED (Vulnerable)";
        return "Device: " + model + " (Android " + release + ")\n" +
                "Patch Level: " + patch + "\n" +
                "Verdict: " + verdict;
    }

    public static boolean cleanRawTable() {
        try {
            // اجرای دستور پاکسازی با دسترسی Root
            Process process = Runtime.getRuntime().exec(new String[]{"su", "-c", "content delete --uri content://sms/raw"});
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
