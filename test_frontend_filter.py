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

# 测试前端筛选功能
def test_frontend_filter(token):
    if not token:
        print("登录失败，无法测试筛选功能")
        return
    
    url = 'http://localhost:8080/api/reservation/admin/list'
    headers = {
        'Authorization': f'Bearer {token}'
    }
    
    # 模拟前端的请求参数
    # 测试1：选择自习室（roomId=2）
    print("\n测试1：选择自习室（roomId=2）")
    params = {
        'current': 1,
        'size': 10,
        'username': '',
        'roomId': 2,  # 数字类型
        'status': ''
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")
    
    # 测试2：选择状态（status=2）
    print("\n测试2：选择状态（status=2）")
    params = {
        'current': 1,
        'size': 10,
        'username': '',
        'roomId': '',  # 空字符串
        'status': 2  # 数字类型
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")
    
    # 测试3：组合筛选（roomId=2, status=2）
    print("\n测试3：组合筛选（roomId=2, status=2）")
    params = {
        'current': 1,
        'size': 10,
        'username': '',
        'roomId': 2,
        'status': 2
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Response: {response.json()}")

if __name__ == "__main__":
    token = login()
    test_frontend_filter(token)
