package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

import java.awt.image.BufferedImage;
import java.util.Map;

public record ReportPluginData(String pluginName, String description, BufferedImage thumbnail, ReportPlugin plugin, Map<String,String> params) {
    public static ReportPluginData getData(ReportPlugin plugin){
        return plugin.UnitDetails();
    }
    public ReportPluginData getDTO(){
        return new ReportPluginData(pluginName,description,thumbnail,null,params);
    }
}
