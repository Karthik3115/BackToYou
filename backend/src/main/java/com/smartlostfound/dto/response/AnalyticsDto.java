package com.smartlostfound.dto.response;

import java.util.List;
import java.util.Map;

public class AnalyticsDto {
    private List<Map<String, Object>> lostVsFoundStats;
    private List<Map<String, Object>> monthlyTrends;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> recoveryStatistics;
    private double recoveryRatePercent;
    private long totalItems;
    private long totalClaims;
    private long totalRecoveries;

    public List<Map<String, Object>> getLostVsFoundStats() {
        return lostVsFoundStats;
    }

    public void setLostVsFoundStats(List<Map<String, Object>> lostVsFoundStats) {
        this.lostVsFoundStats = lostVsFoundStats;
    }

    public List<Map<String, Object>> getMonthlyTrends() {
        return monthlyTrends;
    }

    public void setMonthlyTrends(List<Map<String, Object>> monthlyTrends) {
        this.monthlyTrends = monthlyTrends;
    }

    public List<Map<String, Object>> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(List<Map<String, Object>> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }

    public List<Map<String, Object>> getRecoveryStatistics() {
        return recoveryStatistics;
    }

    public void setRecoveryStatistics(List<Map<String, Object>> recoveryStatistics) {
        this.recoveryStatistics = recoveryStatistics;
    }

    public double getRecoveryRatePercent() {
        return recoveryRatePercent;
    }

    public void setRecoveryRatePercent(double recoveryRatePercent) {
        this.recoveryRatePercent = recoveryRatePercent;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public long getTotalClaims() {
        return totalClaims;
    }

    public void setTotalClaims(long totalClaims) {
        this.totalClaims = totalClaims;
    }

    public long getTotalRecoveries() {
        return totalRecoveries;
    }

    public void setTotalRecoveries(long totalRecoveries) {
        this.totalRecoveries = totalRecoveries;
    }
}
