
import university_data

def escape_sql(s):
    if not s:
        return ""
    return s.replace("'", "''")

def get_location(name):
    # Basic location mapping (can be expanded)
    locations = {
        "北京": ["北京", "清华", "人民", "北航", "北理", "北师", "农大", "民大", "北交", "北工", "北科", "北化工", "北邮", "北林", "北中医", "北外", "传媒", "央音", "体育", "政法", "华北电力", "石油", "地质", "矿业", "央财", "贸大"],
        "上海": ["复旦", "上海", "同济", "华东", "东华", "财经"],
        "天津": ["南开", "天津", "医科", "河北工业"],
        "重庆": ["重庆", "西南"],
        "河北": ["华北"],
        "山西": ["太原"],
        "内蒙古": ["内蒙古"],
        "辽宁": ["大连", "东北", "辽宁"],
        "吉林": ["吉林", "延边"],
        "黑龙江": ["哈尔滨", "东北林业", "东北农业"],
        "江苏": ["南京", "东南", "苏州", "江南", "河海", "药科", "矿业"],
        "浙江": ["浙江"],
        "安徽": ["中国科学技术", "安徽", "合肥"],
        "福建": ["厦门", "福州"],
        "江西": ["南昌"],
        "山东": ["山东", "海洋", "石油"],
        "河南": ["郑州"],
        "湖北": ["武汉", "华中", "地质", "理工", "财经", "农业"],
        "湖南": ["中南", "湖南", "师范"],
        "广东": ["中山", "华南", "暨南"],
        "广西": ["广西"],
        "海南": ["海南"],
        "四川": ["四川", "电子", "西南", "农业"],
        "贵州": ["贵州"],
        "云南": ["云南"],
        "西藏": ["西藏"],
        "陕西": ["西安", "西北", "长安", "师范"],
        "甘肃": ["兰州"],
        "青海": ["青海"],
        "宁夏": ["宁夏"],
        "新疆": ["新疆", "石河子"]
    }
    
    for prov, keywords in locations.items():
        for k in keywords:
            if k in name:
                return prov, prov # Simplified City=Province for now, except for known ones
    return "其他", "其他"

def get_type(name):
    if "理工" in name or "科技" in name or "工业" in name or "工程" in name or "邮电" in name or "电子" in name or "建筑" in name:
        return "理工"
    if "师范" in name:
        return "师范"
    if "医" in name:
        return "医药"
    if "农" in name or "林" in name:
        return "农林"
    if "财" in name or "贸" in name or "商" in name:
        return "财经"
    if "政法" in name:
        return "政法"
    if "语言" in name or "外语" in name:
        return "语言"
    if "艺术" in name or "音乐" in name or "美术" in name or "体育" in name or "传媒" in name or "电影" in name:
        return "艺术"
    if "民族" in name:
        return "民族"
    return "综合"

def get_colleges_by_type(u_type):
    if u_type == "理工":
        return ["计算机科学与技术学院", "机械工程学院", "电子信息工程学院", "自动化学院", "材料科学与工程学院", "理学院", "土木工程学院", "经济管理学院"]
    elif u_type == "师范":
        return ["教育学院", "文学院", "历史文化学院", "数学科学学院", "物理与电子科学学院", "化学化工学院", "外国语学院", "生命科学学院", "马克思主义学院", "心理学院"]
    elif u_type == "医药":
        return ["基础医学院", "临床医学院", "公共卫生学院", "药学院", "护理学院", "中医药学院", "口腔医学院"]
    elif u_type == "农林":
        return ["农学院", "植物保护学院", "园艺学院", "动物科学学院", "动物医学院", "林学院", "生命科学学院", "食品科学与工程学院", "资源与环境学院"]
    elif u_type == "财经":
        return ["金融学院", "会计学院", "工商管理学院", "国际经济与贸易学院", "经济学院", "财政税务学院", "统计学院", "法学院"]
    elif u_type == "政法":
        return ["法学院", "民商经济法学院", "国际法学院", "刑事司法学院", "政治与公共管理学院", "社会学院", "新闻传播学院"]
    elif u_type == "语言":
        return ["英语学院", "国际商学院", "亚洲学院", "欧洲语言文化学院", "高级翻译学院", "中国语言文学学院"]
    elif u_type == "艺术":
        return ["美术学院", "设计学院", "音乐学院", "戏剧影视学院", "舞蹈学院", "艺术管理学院"]
    elif u_type == "民族":
        return ["民族学与社会学学院", "中国少数民族语言文学学院", "历史文化学院", "哲学与宗教学学院", "经济学院", "法学院", "管理学院"]
    else: # 综合
        return ["文学院", "历史学院", "哲学系", "经济学院", "法学院", "数学科学学院", "物理学院", "化学与分子工程学院", "生命科学学院", "信息科学技术学院", "外国语学院", "新闻与传播学院"]

def generate():
    sql_lines = []
    
    # 985 Universities
    u985 = university_data.get_985_data()
    uni_id = 1
    
    for u in u985:
        name = u['name']
        prov = u['province']
        city = u['city']
        colleges = u['colleges']
        u_type = get_type(name) # Auto-detect type if not provided, or refine based on name
        
        sql_lines.append(f"INSERT INTO university (id, name, province, city, is_985, is_211, double_first_class, type) VALUES ({uni_id}, '{name}', '{prov}', '{city}', TRUE, TRUE, TRUE, '{u_type}');")
        
        for c_name in colleges:
            sql_lines.append(f"INSERT INTO college (university_id, name) VALUES ({uni_id}, '{escape_sql(c_name)}');")
        
        uni_id += 1
        
    # Major 211 Universities
    u211 = university_data.get_211_data()
    for u in u211:
        name = u['name']
        prov = u['province']
        city = u['city']
        colleges = u['colleges']
        u_type = get_type(name)
        
        sql_lines.append(f"INSERT INTO university (id, name, province, city, is_985, is_211, double_first_class, type) VALUES ({uni_id}, '{name}', '{prov}', '{city}', FALSE, TRUE, TRUE, '{u_type}');")
        
        for c_name in colleges:
            sql_lines.append(f"INSERT INTO college (university_id, name) VALUES ({uni_id}, '{escape_sql(c_name)}');")
            
        uni_id += 1
        
    # Other 211 Universities (Generated)
    other_names = university_data.get_other_211_names()
    for name in other_names:
        prov, city = get_location(name)
        u_type = get_type(name)
        colleges = get_colleges_by_type(u_type)
        
        sql_lines.append(f"INSERT INTO university (id, name, province, city, is_985, is_211, double_first_class, type) VALUES ({uni_id}, '{name}', '{prov}', '{city}', FALSE, TRUE, TRUE, '{u_type}');")
        
        for c_name in colleges:
            sql_lines.append(f"INSERT INTO college (university_id, name) VALUES ({uni_id}, '{escape_sql(c_name)}');")
            
        uni_id += 1
        
    # Write to file
    with open(r"c:\Users\景宏晟\Documents\trae_projects\test\backend\src\main\resources\sql\data-h2.sql", "w", encoding="utf-8") as f:
        f.write("\n".join(sql_lines))
        
    print(f"Generated SQL for {uni_id - 1} universities.")

if __name__ == "__main__":
    generate()
