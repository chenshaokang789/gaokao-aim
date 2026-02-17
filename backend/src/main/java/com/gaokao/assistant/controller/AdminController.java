package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.CollegeMapper;
import com.gaokao.assistant.mapper.CutoffMapper;
import com.gaokao.assistant.mapper.MajorMapper;
import com.gaokao.assistant.mapper.UniversityMapper;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UniversityMapper universityMapper;
    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final CutoffMapper cutoffMapper;

    public AdminController(UniversityMapper universityMapper, CollegeMapper collegeMapper, MajorMapper majorMapper, CutoffMapper cutoffMapper) {
        this.universityMapper = universityMapper;
        this.collegeMapper = collegeMapper;
        this.majorMapper = majorMapper;
        this.cutoffMapper = cutoffMapper;
    }

    @PostMapping("/universities/import/csv")
    public ResponseEntity<String> importUniversities(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a CSV file to upload.");
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CsvToBean<UniversityCsvRepresentation> csvToBean = new CsvToBeanBuilder<UniversityCsvRepresentation>(reader)
                    .withType(UniversityCsvRepresentation.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<UniversityCsvRepresentation> csvUniversities = csvToBean.parse();
            int count = 0;

            for (UniversityCsvRepresentation csvUni : csvUniversities) {
                // Check if university already exists
                if (universityMapper.findByName(csvUni.getName()) != null) {
                    continue; // Skip if exists
                }

                Entities.University university = new Entities.University();
                university.name = csvUni.getName();
                university.province = csvUni.getProvince();
                university.city = csvUni.getCity();
                university.is985 = "是".equals(csvUni.getIs985());
                university.is211 = "是".equals(csvUni.getIs211());
                university.doubleFirstClass = "是".equals(csvUni.getDoubleFirstClass());
                university.type = csvUni.getType();
                
                universityMapper.insert(university);
                count++;
            }

            return ResponseEntity.ok("Successfully imported " + count + " universities.");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error processing CSV: " + e.getMessage());
        }
    }

    @PostMapping("/universities")
    public ResponseEntity<String> createUniversity(@RequestBody Entities.University university) {
        universityMapper.insert(university);
        return ResponseEntity.ok("University created successfully: " + university.name);
    }

    // --- College Import ---
    @PostMapping("/colleges/import/csv")
    public ResponseEntity<String> importColleges(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a CSV file to upload.");
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CsvToBean<CollegeCsvRepresentation> csvToBean = new CsvToBeanBuilder<CollegeCsvRepresentation>(reader)
                    .withType(CollegeCsvRepresentation.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<CollegeCsvRepresentation> csvColleges = csvToBean.parse();
            int count = 0;
            int skipped = 0;

            for (CollegeCsvRepresentation csvCol : csvColleges) {
                Entities.University university = universityMapper.findByName(csvCol.getUniversityName());
                if (university == null) {
                    skipped++; // University not found
                    continue;
                }

                if (collegeMapper.findByNameAndUniversityId(csvCol.getCollegeName(), university.id) != null) {
                    continue; // Already exists
                }

                Entities.College college = new Entities.College();
                college.universityId = university.id;
                college.name = csvCol.getCollegeName();
                college.alias = csvCol.getAlias();
                
                collegeMapper.insert(college);
                count++;
            }

            return ResponseEntity.ok("Imported " + count + " colleges. Skipped " + skipped + " (University not found or duplicate).");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error processing CSV: " + e.getMessage());
        }
    }

    // --- Cutoff (Score) Import ---
    @PostMapping("/cutoffs/import/csv")
    public ResponseEntity<String> importCutoffs(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a CSV file to upload.");
        }

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CsvToBean<CutoffCsvRepresentation> csvToBean = new CsvToBeanBuilder<CutoffCsvRepresentation>(reader)
                    .withType(CutoffCsvRepresentation.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<CutoffCsvRepresentation> csvCutoffs = csvToBean.parse();
            int count = 0;
            int skipped = 0;

            for (CutoffCsvRepresentation csvCut : csvCutoffs) {
                // 1. Find University
                Entities.University university = universityMapper.findByName(csvCut.getUniversityName());
                if (university == null) {
                    skipped++;
                    continue;
                }

                // 2. Find College (Create if not exists? Assuming strict import for now, creating generic if not found might be better but let's stick to strict)
                // Actually, let's auto-create college if it doesn't exist, using a default name if college column is empty
                String collegeName = csvCut.getCollegeName();
                if (collegeName == null || collegeName.isEmpty()) {
                    collegeName = "本科普通批"; // Default placeholder
                }
                
                Entities.College college = collegeMapper.findByNameAndUniversityId(collegeName, university.id);
                if (college == null) {
                    college = new Entities.College();
                    college.universityId = university.id;
                    college.name = collegeName;
                    collegeMapper.insert(college);
                }

                // 3. Find Major (Standard Major)
                String majorName = csvCut.getMajorName();
                Entities.Major major = majorMapper.findByNameStd(majorName);
                if (major == null) {
                    major = new Entities.Major();
                    major.nameStd = majorName;
                    // Optional: parse code/category if available in CSV, else null
                    majorMapper.insertMajor(major);
                }

                // 4. Find/Create CollegeMajor
                Entities.CollegeMajor collegeMajor = majorMapper.findCollegeMajorByCollegeAndMajor(college.id, major.id);
                if (collegeMajor == null) {
                    collegeMajor = new Entities.CollegeMajor();
                    collegeMajor.collegeId = college.id;
                    collegeMajor.majorId = major.id;
                    collegeMajor.nameLocal = majorName; // Default to standard name
                    majorMapper.insertCollegeMajor(collegeMajor);
                }

                // 5. Insert Cutoff
                Entities.Cutoff cutoff = new Entities.Cutoff();
                cutoff.collegeMajorId = collegeMajor.id;
                cutoff.province = csvCut.getProvince();
                cutoff.year = csvCut.getYear();
                cutoff.subjectTrack = csvCut.getSubjectTrack();
                cutoff.batch = csvCut.getBatch();
                cutoff.minScore = csvCut.getMinScore();
                cutoff.minRank = csvCut.getMinRank();

                cutoffMapper.insert(cutoff);
                count++;
            }

            return ResponseEntity.ok("Imported " + count + " admission scores. Skipped " + skipped + ".");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error processing CSV: " + e.getMessage());
        }
    }


    // --- University CRUD ---
    @GetMapping("/universities")
    public List<Entities.University> listUniversities(@RequestParam(value = "keyword", required = false) String keyword) {
        return universityMapper.list(null, null, keyword);
    }

    @PutMapping("/universities/{id}")
    public ResponseEntity<String> updateUniversity(@PathVariable("id") Long id, @RequestBody Entities.University university) {
        university.id = id;
        universityMapper.update(university);
        return ResponseEntity.ok("University updated.");
    }

    @DeleteMapping("/universities/{id}")
    public ResponseEntity<String> deleteUniversity(@PathVariable("id") Long id) {
        universityMapper.delete(id);
        return ResponseEntity.ok("University deleted.");
    }

    // --- College CRUD ---
    @GetMapping("/colleges")
    public List<Entities.CollegeView> listColleges(@RequestParam(value = "keyword", required = false) String keyword) {
        return collegeMapper.listAdmin(keyword);
    }

    @GetMapping("/colleges/by-university")
    public List<Entities.College> listCollegesByUniversity(@RequestParam("universityId") Long universityId) {
        return collegeMapper.listByUniversity(universityId);
    }

    @PostMapping("/colleges")
    public ResponseEntity<String> createCollege(@RequestBody Entities.College college) {
        collegeMapper.insert(college);
        return ResponseEntity.ok("College created.");
    }

    @PutMapping("/colleges/{id}")
    public ResponseEntity<String> updateCollege(@PathVariable("id") Long id, @RequestBody Entities.College college) {
        college.id = id;
        collegeMapper.update(college);
        return ResponseEntity.ok("College updated.");
    }

    @DeleteMapping("/colleges/{id}")
    public ResponseEntity<String> deleteCollege(@PathVariable("id") Long id) {
        collegeMapper.delete(id);
        return ResponseEntity.ok("College deleted.");
    }

    // --- Cutoff CRUD ---
    @GetMapping("/cutoffs")
    public List<Entities.CutoffView> listCutoffs(@RequestParam(value = "keyword", required = false) String keyword) {
        return cutoffMapper.listAdmin(keyword);
    }

    @PostMapping("/cutoffs")
    public ResponseEntity<String> createCutoff(@RequestBody Entities.Cutoff cutoff) {
        cutoffMapper.insert(cutoff);
        return ResponseEntity.ok("Cutoff created.");
    }

    @PutMapping("/cutoffs/{id}")
    public ResponseEntity<String> updateCutoff(@PathVariable("id") Long id, @RequestBody Entities.Cutoff cutoff) {
        cutoff.id = id;
        cutoffMapper.update(cutoff);
        return ResponseEntity.ok("Cutoff updated.");
    }

    @DeleteMapping("/cutoffs/{id}")
    public ResponseEntity<String> deleteCutoff(@PathVariable("id") Long id) {
        cutoffMapper.delete(id);
        return ResponseEntity.ok("Cutoff deleted.");
    }

    // Helper for cascading dropdowns (Major selection)
    @GetMapping("/majors/by-college")
    public List<Entities.CollegeMajor> listMajorsByCollege(@RequestParam("collegeId") Long collegeId) {
        return collegeMapper.findMajorsByCollegeId(collegeId);
    }

    public static class UniversityCsvRepresentation {
        @CsvBindByName(column = "学校名称")
        private String name;

        @CsvBindByName(column = "省份")
        private String province;

        @CsvBindByName(column = "城市")
        private String city;

        @CsvBindByName(column = "985")
        private String is985;

        @CsvBindByName(column = "211")
        private String is211;

        @CsvBindByName(column = "双一流")
        private String doubleFirstClass;

        @CsvBindByName(column = "类型")
        private String type;

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getIs985() { return is985; }
        public void setIs985(String is985) { this.is985 = is985; }
        public String getIs211() { return is211; }
        public void setIs211(String is211) { this.is211 = is211; }
        public String getDoubleFirstClass() { return doubleFirstClass; }
        public void setDoubleFirstClass(String doubleFirstClass) { this.doubleFirstClass = doubleFirstClass; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    public static class CollegeCsvRepresentation {
        @CsvBindByName(column = "学校名称")
        private String universityName;

        @CsvBindByName(column = "学院名称")
        private String collegeName;

        @CsvBindByName(column = "别名")
        private String alias;

        public String getUniversityName() { return universityName; }
        public void setUniversityName(String universityName) { this.universityName = universityName; }
        public String getCollegeName() { return collegeName; }
        public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
        public String getAlias() { return alias; }
        public void setAlias(String alias) { this.alias = alias; }
    }

    public static class CutoffCsvRepresentation {
        @CsvBindByName(column = "学校名称")
        private String universityName;

        @CsvBindByName(column = "学院名称")
        private String collegeName; // Optional

        @CsvBindByName(column = "专业名称")
        private String majorName;

        @CsvBindByName(column = "省份")
        private String province;

        @CsvBindByName(column = "年份")
        private Integer year;

        @CsvBindByName(column = "选科") // e.g., 物理, 历史
        private String subjectTrack;

        @CsvBindByName(column = "批次")
        private String batch;

        @CsvBindByName(column = "最低分")
        private Integer minScore;

        @CsvBindByName(column = "最低位次")
        private Integer minRank;

        public String getUniversityName() { return universityName; }
        public void setUniversityName(String universityName) { this.universityName = universityName; }
        public String getCollegeName() { return collegeName; }
        public void setCollegeName(String collegeName) { this.collegeName = collegeName; }
        public String getMajorName() { return majorName; }
        public void setMajorName(String majorName) { this.majorName = majorName; }
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
        public String getSubjectTrack() { return subjectTrack; }
        public void setSubjectTrack(String subjectTrack) { this.subjectTrack = subjectTrack; }
        public String getBatch() { return batch; }
        public void setBatch(String batch) { this.batch = batch; }
        public Integer getMinScore() { return minScore; }
        public void setMinScore(Integer minScore) { this.minScore = minScore; }
        public Integer getMinRank() { return minRank; }
        public void setMinRank(Integer minRank) { this.minRank = minRank; }
    }
}
