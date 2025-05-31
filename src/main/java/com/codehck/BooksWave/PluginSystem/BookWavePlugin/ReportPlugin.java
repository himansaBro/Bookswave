package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

public interface ReportPlugin {
    public String generateReport(String dbURL,String dbUsername,String dbPassword);
    public ReportPluginData UnitDetails();
}
