import requests

# 登录获取token
def login():
    url = 'http://localhost:8080/api/user/login'
    data = {
        'username': 'admin',
        'password': '123456'
    }
    response = requests.post(url, json=data)
    print(f"Login status code: {response.status_code}")
    if response.status_code == 200:
        return response.json()['data']['token']
    return None

# 模拟前端的实际请求
def test_frontend_request(token):
    if not token:
        print("登录失败，无法测试筛选功能")
        return
    
    url = 'http://localhost:8080/api/reservation/admin/list'
    headers = {
        'Authorization': f'Bearer {token}'
    }
    
    # 模拟前端选择自习室（roomId=2）的请求
    print("\n测试：模拟前端选择自习室（roomId=2）的请求")
    params = {
        'current': 1,
        'size': 10,
        'username': '',
        'roomId': 2,  # 数字类型
        'status': ''  # 空字符串
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    for record in response.json()['data']['records']:
        print(f"  Reservation ID: {record['id']}, Room ID: {record['roomId']}, Room Name: {record['roomName']}")
    
    # 模拟前端选择状态（status=2）的请求
    print("\n测试：模拟前端选择状态（status=2）的请求")
    params = {
        'current': 1,
        'size': 10,
        'username': '',
        'roomId': '',  # 空字符串
        'status': 2  # 数字类型
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    for record in response.json()['data']['records']:
        print(f"  Reservation ID: {record['id']}, Status: {record['status']}")

if __name__ == "__main__":
    token = login()
    test_frontend_request(token)
