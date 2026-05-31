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

# 测试详细的筛选功能
def test_filter_detailed(token):
    if not token:
        print("登录失败，无法测试筛选功能")
        return
    
    url = 'http://localhost:8080/api/reservation/admin/list'
    headers = {
        'Authorization': f'Bearer {token}'
    }
    
    # 测试1：获取所有预约（无筛选）
    print("\n测试1：获取所有预约（无筛选）")
    params = {
        'current': 1,
        'size': 10
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    
    # 测试2：按自习室ID筛选（roomId=1）
    print("\n测试2：按自习室ID筛选（roomId=1）")
    params = {
        'current': 1,
        'size': 10,
        'roomId': 1
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    for record in response.json()['data']['records']:
        print(f"  Reservation ID: {record['id']}, Room ID: {record['roomId']}, Room Name: {record['roomName']}")
    
    # 测试3：按自习室ID筛选（roomId=2）
    print("\n测试3：按自习室ID筛选（roomId=2）")
    params = {
        'current': 1,
        'size': 10,
        'roomId': 2
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    for record in response.json()['data']['records']:
        print(f"  Reservation ID: {record['id']}, Room ID: {record['roomId']}, Room Name: {record['roomName']}")
    
    # 测试4：按状态筛选（status=2）
    print("\n测试4：按状态筛选（status=2）")
    params = {
        'current': 1,
        'size': 10,
        'status': 2
    }
    response = requests.get(url, headers=headers, params=params)
    print(f"Status code: {response.status_code}")
    print(f"Total records: {len(response.json()['data']['records'])}")
    for record in response.json()['data']['records']:
        print(f"  Reservation ID: {record['id']}, Status: {record['status']}")

if __name__ == "__main__":
    token = login()
    test_filter_detailed(token)
