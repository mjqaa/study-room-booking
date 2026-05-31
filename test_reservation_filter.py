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
    print(f"Login response: {response.json()}")
    if response.status_code == 200:
        return response.json()['data']['token']
    return None

# 测试预约管理筛选功能
def test_reservation_filter(token):
    if not token:
        print("登录失败，无法测试筛选功能")
        return
    
    url = 'http://localhost:8080/api/reservation/admin/list'
    headers = {
        'Authorization': f'Bearer {token}'
    }
    
    # 测试1：不筛选，获取所有预约
    print("\n测试1：不筛选，获取所有预约")
    params = {
        'current': 1,
        'size': 10
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")
    
    # 测试2：按自习室筛选
    print("\n测试2：按自习室筛选（roomId=2）")
    params = {
        'current': 1,
        'size': 10,
        'roomId': 2
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")
    
    # 测试3：按状态筛选
    print("\n测试3：按状态筛选（status=1）")
    params = {
        'current': 1,
        'size': 10,
        'status': 1
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")
    
    # 测试4：组合筛选
    print("\n测试4：组合筛选（roomId=1, status=1）")
    params = {
        'current': 1,
        'size': 10,
        'roomId': 1,
        'status': 1
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")

if __name__ == "__main__":
    token = login()
    test_reservation_filter(token)
