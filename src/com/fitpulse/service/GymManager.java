package com.fitpulse.service;

import com.fitpulse.Config;
import com.fitpulse.database.DatabaseManager;
import com.fitpulse.model.GymMember;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;

public class GymManager {

    private final ArrayList<GymMember> memberList;
    private int totalCheckIns;

    public GymManager() {
        this.memberList = new ArrayList<>();
        this.totalCheckIns = 0;
        DatabaseManager.initialize();
        List<GymMember> loaded = DatabaseManager.loadAllMembers();
        memberList.addAll(loaded);
        for (GymMember m : memberList) {
            m.refreshStatusFromDate();
        }
        this.totalCheckIns = DatabaseManager.getTotalCheckIns();
    }

    public boolean addMember(GymMember member) {
        if (member == null || member.getMemberId() == null || member.getMemberId().isBlank()) {
            return false;
        }
        if (findMemberById(member.getMemberId()) != null) {
            return false;
        }
        memberList.add(member);
        DatabaseManager.saveMember(member);
        return true;
    }

    public GymMember findMemberById(String id) {
        if (id == null) return null;
        String target = id.trim().toUpperCase();
        for (GymMember m : memberList) {
            if (m.getMemberId().equalsIgnoreCase(target)) {
                return m;
            }
        }
        return null;
    }

    public List<GymMember> getAllMembers() {
        for (GymMember m : memberList) {
            m.refreshStatusFromDate();
        }
        return memberList;
    }

    public List<GymMember> getExpiringMembers() {
        List<GymMember> alerts = new ArrayList<>();
        for (GymMember m : memberList) {
            m.refreshStatusFromDate();
            if ("EXPIRED".equalsIgnoreCase(m.getStatus())
                    || "DUE SOON".equalsIgnoreCase(m.getStatus())) {
                alerts.add(m);
            }
        }
        return alerts;
    }

    public int getTotalCheckIns() {
        return totalCheckIns;
    }

    public void incrementCheckIns() {
        totalCheckIns++;
    }

    public boolean updateMemberName(String memberId, String newName) {
        GymMember m = findMemberById(memberId);
        if (m == null || newName == null || newName.trim().isEmpty()) return false;
        m.setName(newName.trim());
        DatabaseManager.saveMember(m);
        return true;
    }

    public boolean updateMemberStatus(String memberId, String newStatus) {
        GymMember m = findMemberById(memberId);
        if (m == null) return false;
        String s = newStatus.trim().toUpperCase();
        if (!s.equals("ACTIVE") && !s.equals("EXPIRED") && !s.equals("DUE SOON")) {
            return false;
        }
         LocalDate today = LocalDate.now();
       switch (s) {
           case "EXPIRED"  -> m.setExpirationDate(today.minusDays(1));
           case "DUE SOON" -> m.setExpirationDate(today.plusDays(3));
           default         -> m.setExpirationDate(today.plusDays(Config.DEFAULT_MEMBERSHIP_DAYS));
       }
        DatabaseManager.saveMember(m);
        return true;
    }

    public boolean deleteMember(String memberId) {
        GymMember m = findMemberById(memberId);
        if (m == null) return false;
        memberList.remove(m);
        DatabaseManager.deleteMember(memberId);
        return true;
    }

    public void saveMember(GymMember m) {
        DatabaseManager.saveMember(m);
    }
}
