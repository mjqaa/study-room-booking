import pymysql

# 数据库连接配置
db_config = {
    'host': 'localhost',
    'user': 'root',
    'password': '123456',  # 替换为你的数据库密码
    'database': 'study_room',
    'charset': 'utf8mb4'
}

try:
    # 连接数据库
    conn = pymysql.connect(**db_config)
    cursor = conn.cursor()
    
    # 删除错误的自习室
    delete_sql = "DELETE FROM study_room WHERE room_name = '不仔细';"
    cursor.execute(delete_sql)
    
    # 提交事务
    conn.commit()
    
    print(f"已删除 {cursor.rowcount} 条错误记录")
    
    # 验证删除结果
    check_sql = "SELECT * FROM study_room WHERE room_name = '不仔细';"
    cursor.execute(check_sql)
    result = cursor.fetchall()
    
    if len(result) == 0:
        print("删除成功！")
    else:
        print("删除失败，仍存在错误记录")
        
except Exception as e:
    print(f"操作失败: {e}")
finally:
    if 'cursor' in locals():
        cursor.close()
    if 'conn' in locals():
        conn.close()
