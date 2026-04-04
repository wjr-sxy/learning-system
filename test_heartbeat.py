import requests
import json

BASE_URL = "http://localhost:8081/api"

def login(username, password):
    url = f"{BASE_URL}/auth/login"
    payload = {"username": username, "password": password}
    try:
        response = requests.post(url, json=payload)
        response.raise_for_status()
        data = response.json()
        if data['code'] == 200:
            return data['data']['token']
        else:
            print(f"Login failed: {data}")
            return None
    except Exception as e:
        print(f"Login error: {e}")
        if 'response' in locals():
            print(response.text)
        return None

def send_heartbeat(token):
    url = f"{BASE_URL}/stats/online/heartbeat"
    headers = {"Authorization": f"Bearer {token}"}
    payload = {"duration": 30}
    try:
        response = requests.post(url, json=payload, headers=headers)
        print(f"Heartbeat Status Code: {response.status_code}")
        print(f"Heartbeat Response: {response.text}")
    except Exception as e:
        print(f"Heartbeat error: {e}")

if __name__ == "__main__":
    print("Testing Heartbeat...")
    # Try student login
    token = login("student", "123456")
    if not token:
        # Try teacher login if student fails
        print("Trying teacher login...")
        token = login("teacher", "123456")
    
    if token:
        print(f"Got token: {token[:10]}...")
        send_heartbeat(token)
    else:
        print("Could not get token.")
