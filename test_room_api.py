import requests
import json

# 测试登录API
login_url = "http://localhost:8080/api/user/login"
headers = {"Content-Type": "application/json"}
data = {"username": "admin", "password": "123456"}

response = requests.post(login_url, headers=headers, data=json.dumps(data))
print("Login status code:", response.status_code)
print("Login response:", response.json())

# 测试获取自习室列表API（需要token）
if response.status_code == 200:
    token = response.json().get("data", {}).get("token")
    if token:
        print("\nTesting study room list API with token...")
        room_url = "http://localhost:8080/api/room/list"
        room_headers = {"Content-Type": "application/json", "Authorization": f"Bearer {token}"}
        room_response = requests.get(room_url, headers=room_headers)
        print("Room API status code:", room_response.status_code)
        print("Room API response:", room_response.json())
        
        # 检查自习室数据的结构
        data = room_response.json().get("data", [])
        if data:
            print("\nFirst room data:", data[0])
            print("First room keys:", list(data[0].keys()))
