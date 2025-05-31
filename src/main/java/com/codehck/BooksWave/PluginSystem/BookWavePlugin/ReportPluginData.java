package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

import java.awt.image.BufferedImage;

public record ReportPluginData(String pluginName, String description, BufferedImage thumbnail, ReportPlugin plugin) {
    public static ReportPluginData getData(ReportPlugin plugin){
        return plugin.UnitDetails();
    }
}
