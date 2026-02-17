package com.gaokao.assistant.dto;

public class Models {
    public static class University {
        public Integer id;
        public String name;
        public String province;
        public String city;
        public Boolean is985;
        public Boolean is211;
        public Boolean doubleFirstClass;
        public String type;
        public String[] badges;
    }
    public static class College {
        public Integer id;
        public Integer universityId;
        public String name;
        public String alias;
    }
    public static class Major {
        public Integer id;
        public String moeCode;
        public String nameStd;
        public String disciplineCategory;
        public String subCategory;
    }
    public static class CollegeMajor {
        public Integer id;
        public Integer collegeId;
        public Integer majorId;
        public String nameLocal;
        public String degreeAwarded;
    }
    public static class Cutoff {
        public Integer id;
        public Integer collegeMajorId;
        public String province;
        public Integer year;
        public String subjectTrack;
        public String batch;
        public Integer minScore;
        public Integer minRank;
        public Integer avgScore;
        public Integer maxScore;
        public Integer minScoreDiffToControl;
        public Integer admittedCount;
    }
    public static class AdmissionGroup {
        public Integer id;
        public Integer universityId;
        public String province;
        public Integer year;
        public String groupCode;
        public String groupName;
        public Object subjectRequirements;
    }
    public static class GroupOffer {
        public Integer id;
        public Integer admissionGroupId;
        public Integer collegeMajorId;
        public Integer tuition;
        public Integer planQuota;
    }
    public static class SearchMajorResult {
        public University university;
        public College college;
        public CollegeMajor collegeMajor;
        public Cutoff latestCutoff;
    }
    public static class MatchRequest {
        public String province;
        public Integer year;
        public String subjectTrack;
        public Integer score;
        public Integer rank;
        public Object constraints;
    }
    public static class MatchItem {
        public String category;
        public University university;
        public College college;
        public CollegeMajor collegeMajor;
        public Integer minRank;
        public Integer minScore;
        public String explanation;
    }
    public static class MatchResponse {
        public java.util.List<MatchItem> chong;
        public java.util.List<MatchItem> wen;
        public java.util.List<MatchItem> bao;
    }
}
