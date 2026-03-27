import time
import os

# Define the base path for metrics
# If running in Docker with the new mount, this will be '/host/proc'
BASE_PATH = "/host/proc" if os.path.exists("/host/proc") else "/proc"

def get_cpu_percent():
    with open(f"{BASE_PATH}/stat") as f:
        line1 = f.readline().split()
    time.sleep(0.1)
    with open(f"{BASE_PATH}/stat") as f:
        line2 = f.readline().split()
    
    idle1, total1 = int(line1[4]), sum(int(x) for x in line1[1:])
    idle2, total2 = int(line2[4]), sum(int(x) for x in line2[1:])
    
    delta_total = total2 - total1
    if delta_total == 0: return 0.0
    return round(100.0 * (1 - (idle2 - idle1) / delta_total), 1)

def get_memory_percent():
    mem = {}
    with open(f"{BASE_PATH}/meminfo") as f:
        for line in f:
            key, val = line.split(":", 1)
            mem[key.strip()] = int(val.strip().split()[0])
            
    total = mem["MemTotal"]
    available = mem.get("MemAvailable", mem.get("MemFree"))
    used = total - available
    return round(100.0 * used / total, 1), round(used / 1024, 1), round(total / 1024, 1)

def get_disk_percent(path="/host"):
    # We measure the disk at /host because that's where your host drive is mounted
    target = path if os.path.exists(path) else "/"
    stat = os.statvfs(target)
    total = stat.f_blocks * stat.f_frsize
    free = stat.f_bfree * stat.f_frsize
    used = total - free
    return round(100.0 * used / total, 1), round(used / (1024**3), 2), round(total / (1024**3), 2)

def get_all_metrics():
    cpu = get_cpu_percent()
    mem_pct, mem_used_mb, mem_total_mb = get_memory_percent()
    disk_pct, disk_used_gb, disk_total_gb = get_disk_percent()
    return {
        "cpu": f"{cpu}%",
        "memory": f"{mem_pct}%",
        "disk": f"{disk_pct}%",
        "status": "Running",
        "detail": {
            "mem_used_mb": mem_used_mb,
            "mem_total_mb": mem_total_mb,
            "disk_used_gb": disk_used_gb,
            "disk_total_gb": disk_total_gb
        }
    }