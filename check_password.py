import hashlib

# 计算"123456"的MD5加密结果
password = "123456"
md5_hash = hashlib.md5(password.encode()).hexdigest()
print("MD5 of '123456':", md5_hash)

# 数据库中的密码
db_password = "0192023a7bbd73250516f069df18b500"
print("Database password:", db_password)
print("Match:", md5_hash == db_password)
