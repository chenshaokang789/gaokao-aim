
import os

def append_test_data():
    sql_lines = []
    
    # Majors
    majors = [
        (1, '080901', '计算机科学与技术', '工学', '计算机类'),
        (2, '080902', '软件工程', '工学', '计算机类'),
        (3, '080910T', '人工智能', '工学', '计算机类'),
        (4, '080701', '电子信息工程', '工学', '电子信息类'),
        (5, '080101', '土木工程', '工学', '土木类'),
        (6, '080102', '建筑学', '工学', '建筑类')
    ]
    
    sql_lines.append("\n-- Test Data for Majors")
    for m in majors:
        sql_lines.append(f"INSERT INTO major (id, moe_code, name_std, discipline_category, sub_category) VALUES ({m[0]}, '{m[1]}', '{m[2]}', '{m[3]}', '{m[4]}');")
        
    # College Majors
    # College 7: 信息科学技术学院 (Assuming ID 7) -> CS, AI, EE
    # College 26: 软件学院 (Assuming ID 26) -> SE
    # College 2: 土木水利学院 (Assuming ID 2) -> Civil
    # College 1: 建筑学院 (Assuming ID 1) -> Architecture
    
    college_majors = [
        (1, 7, 1, '计算机科学与技术', '工学学士'),
        (2, 7, 3, '人工智能', '工学学士'),
        (3, 7, 4, '电子信息工程', '工学学士'),
        (4, 26, 2, '软件工程', '工学学士'),
        (5, 2, 5, '土木工程', '工学学士'),
        (6, 1, 6, '建筑学', '建筑学学士')
    ]
    
    sql_lines.append("\n-- Test Data for College Majors")
    for cm in college_majors:
        sql_lines.append(f"INSERT INTO college_major (id, college_id, major_id, name_local, degree_awarded) VALUES ({cm[0]}, {cm[1]}, {cm[2]}, '{cm[3]}', '{cm[4]}');")
        
    # Cutoff Scores
    # college_major_id, province, year, subject_track, batch, min_score, min_rank
    cutoffs = [
        # CS (ID 1)
        (1, '北京', 2024, '不限', '本科批', 685, 100),
        (1, '北京', 2023, '不限', '本科批', 680, 120),
        (1, '浙江', 2024, '不限', '一段', 690, 50),
        (1, '浙江', 2023, '不限', '一段', 688, 60),
        # AI (ID 2)
        (2, '北京', 2024, '不限', '本科批', 688, 80),
        (2, '浙江', 2024, '不限', '一段', 692, 30),
        # SE (ID 4)
        (4, '北京', 2024, '不限', '本科批', 682, 150),
        (4, '浙江', 2024, '不限', '一段', 685, 80),
    ]
    
    sql_lines.append("\n-- Test Data for Cutoffs")
    cutoff_id = 1
    for c in cutoffs:
        sql_lines.append(f"INSERT INTO cutoff (id, college_major_id, province, year_, subject_track, batch, min_score, min_rank) VALUES ({cutoff_id}, {c[0]}, '{c[1]}', {c[2]}, '{c[3]}', '{c[4]}', {c[5]}, {c[6]});")
        cutoff_id += 1
        
    with open(r"c:\Users\景宏晟\Documents\trae_projects\test\backend\src\main\resources\sql\data-h2.sql", "a", encoding="utf-8") as f:
        f.write("\n".join(sql_lines))
        
    print("Appended test data to data-h2.sql")

if __name__ == "__main__":
    append_test_data()
