package com.gaokao.assistant.model;

public class Entities {
    public static class University {
        public Long id;
        public String name;
        public String province;
        public String city;
        public Boolean is985;
        public Boolean is211;
        public Boolean doubleFirstClass;
        public String type;
    }
    public static class College {
        public Long id;
        public Long universityId;
        public String name;
        public String alias;
    }
    public static class Major {
        public Long id;
        public String moeCode;
        public String nameStd;
        public String disciplineCategory;
        public String subCategory;
    }
    public static class CollegeMajor {
        public Long id;
        public Long collegeId;
        public Long majorId;
        public String nameLocal;
        public String degreeAwarded;
    }
    public static class Cutoff {
        public Long id;
        public Long collegeMajorId;
        public String province;
        public Integer year;
        public String subjectTrack;
        public String batch;
        public Integer minScore;
        public Integer minRank;
    }
    public static class AdmissionGroup {
        public Long id;
        public Long universityId;
        public String province;
        public Integer year;
        public String groupCode;
        public String groupName;
    }
    public static class SearchMajorResult {
        public University university;
        public College college;
        public CollegeMajor collegeMajor;
        public Cutoff latestCutoff;
    }

    public static class CollegeView extends College {
        public String universityName;
    }

    public static class CutoffView extends Cutoff {
        public String universityName;
        public String collegeName;
        public String majorName;
    }
}
