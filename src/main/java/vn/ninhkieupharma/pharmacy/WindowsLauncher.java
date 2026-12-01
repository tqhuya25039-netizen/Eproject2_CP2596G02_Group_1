package vn.ninhkieupharma.pharmacy;

import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.util.Arrays;
import java.util.Locale;

public final class WindowsLauncher {
    private WindowsLauncher() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Localization.useEnglishOnly();
        String[] desktopArgs = Arrays.copyOf(args, args.length + 1);
        desktopArgs[args.length] = "--desktop";
        NinhKieuPharmaApp.main(desktopArgs);
    }
}
