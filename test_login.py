import requests
import json

# 测试登录API
url = "http://localhost:8080/api/user/login"
headers = {"Content-Type": "application/json"}
data = {"username": "admin", "password": "123456"}

response = requests.post(url, headers=headers, data=json.dumps(data))
print("Status code:", response.status_code)
print("Response:", response.json())

# 测试获取座位列表API（需要token）
if response.status_code == 200:
    token = response.json().get("data", {}).get("token")
    if token:
        print("\nTesting seat list API with token...")
        seat_url = "http://localhost:8080/api/seat/room/1"
        seat_headers = {"Content-Type": "application/json", "Authorization": f"Bearer {token}"}
        seat_response = requests.get(seat_url, headers=seat_headers)
        print("Seat API status code:", seat_response.status_code)
        print("Seat API response:", seat_response.json())
