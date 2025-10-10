package com.zyy.view.renderer;

import com.formdev.flatlaf.FlatLightLaf;

public class ZyyBioTheme extends FlatLightLaf {
    public static final String NAME = "ZyyBioTheme";

    public static boolean setup() {
        return setup(new ZyyBioTheme());
    }

    public static void installLafInfo() {
        installLafInfo(NAME, ZyyBioTheme.class);
    }

    @Override
    public String getName() {
        return NAME;
    }
}
