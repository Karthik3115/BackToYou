package com.smartlostfound.dto.response;

import java.util.List;
import java.util.Map;

public class UserDashboardDto {
    private long totalLostReports;
    private long totalFoundReports;
    private long activeClaims;
    private long recoveredItems;
    private long unreadNotifications;
    private List<ItemDto> recentReports;
    private List<ClaimDto> recentClaims;
    private List<AuditLogDto> recentActivities;
    private Map<String, Long> claimStatusOverview;

    public long getTotalLostReports() {
        return totalLostReports;
    }

    public void setTotalLostReports(long totalLostReports) {
        this.totalLostReports = totalLostReports;
    }

    public long getTotalFoundReports() {
        return totalFoundReports;
    }

    public void setTotalFoundReports(long totalFoundReports) {
        this.totalFoundReports = totalFoundReports;
    }

    public long getActiveClaims() {
        return activeClaims;
    }

    public void setActiveClaims(long activeClaims) {
        this.activeClaims = activeClaims;
    }

    public long getRecoveredItems() {
        return recoveredItems;
    }

    public void setRecoveredItems(long recoveredItems) {
        this.recoveredItems = recoveredItems;
    }

    public long getUnreadNotifications() {
        return unreadNotifications;
    }

    public void setUnreadNotifications(long unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }

    public List<ItemDto> getRecentReports() {
        return recentReports;
    }

    public void setRecentReports(List<ItemDto> recentReports) {
        this.recentReports = recentReports;
    }

    public List<ClaimDto> getRecentClaims() {
        return recentClaims;
    }

    public void setRecentClaims(List<ClaimDto> recentClaims) {
        this.recentClaims = recentClaims;
    }

    public List<AuditLogDto> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<AuditLogDto> recentActivities) {
        this.recentActivities = recentActivities;
    }

    public Map<String, Long> getClaimStatusOverview() {
        return claimStatusOverview;
    }

    public void setClaimStatusOverview(Map<String, Long> claimStatusOverview) {
        this.claimStatusOverview = claimStatusOverview;
    }
}
