package com.smartlostfound.dto.response;

import java.util.List;

public class AdminDashboardDto {
    private long totalUsers;
    private long totalLostItems;
    private long totalFoundItems;
    private long pendingClaims;
    private long approvedClaims;
    private long recoveredItems;
    private long pendingModerations;
    private List<ItemDto> recentReports;
    private List<ClaimDto> pendingVerifications;

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalLostItems() {
        return totalLostItems;
    }

    public void setTotalLostItems(long totalLostItems) {
        this.totalLostItems = totalLostItems;
    }

    public long getTotalFoundItems() {
        return totalFoundItems;
    }

    public void setTotalFoundItems(long totalFoundItems) {
        this.totalFoundItems = totalFoundItems;
    }

    public long getPendingClaims() {
        return pendingClaims;
    }

    public void setPendingClaims(long pendingClaims) {
        this.pendingClaims = pendingClaims;
    }

    public long getApprovedClaims() {
        return approvedClaims;
    }

    public void setApprovedClaims(long approvedClaims) {
        this.approvedClaims = approvedClaims;
    }

    public long getRecoveredItems() {
        return recoveredItems;
    }

    public void setRecoveredItems(long recoveredItems) {
        this.recoveredItems = recoveredItems;
    }

    public long getPendingModerations() {
        return pendingModerations;
    }

    public void setPendingModerations(long pendingModerations) {
        this.pendingModerations = pendingModerations;
    }

    public List<ItemDto> getRecentReports() {
        return recentReports;
    }

    public void setRecentReports(List<ItemDto> recentReports) {
        this.recentReports = recentReports;
    }

    public List<ClaimDto> getPendingVerifications() {
        return pendingVerifications;
    }

    public void setPendingVerifications(List<ClaimDto> pendingVerifications) {
        this.pendingVerifications = pendingVerifications;
    }
}
