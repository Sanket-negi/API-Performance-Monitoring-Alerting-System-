import time
import requests
import psycopg2
from datetime import datetime

# --------------------------
# PostgreSQL Connection
# --------------------------
conn = psycopg2.connect(
    host="localhost",
    database="metricsdb",
    user="postgres",
    password="admin",  
    port=5432
)
cursor = conn.cursor()

# --------------------------
# Function to measure API latency
# --------------------------
def measure_latency(api_url, api_name):
    start = time.time()
    try:
        response = requests.get(api_url, timeout=5)
        latency = int((time.time() - start) * 1000)  # convert to ms
        status_code = response.status_code
    except Exception:
        latency = -1   # error
        status_code = 0

    # Insert into database
    cursor.execute(
        """
        INSERT INTO api_metric (api_name, latency_ms, status_code, timestamp)
        VALUES (%s, %s, %s, NOW())
        """,
        (api_name, latency, status_code)
    )
    conn.commit()

    # Print live log
    if status_code == 0:
        print(f"[ERROR] {api_name} is DOWN! (latency: -1ms)")
    else:
        print(f"[OK] {api_name}: {latency}ms (status {status_code})")

# --------------------------
# Continuous Monitoring Loop
# --------------------------
API_LIST = [
    ("GitHub", "https://api.github.com"),
    ("HTTPBin", "https://httpbin.org/get")
]

print("Monitoring started...\n")

while True:
    for api_name, api_url in API_LIST:
        measure_latency(api_url, api_name)
    time.sleep(10)   # check every 10 seconds
