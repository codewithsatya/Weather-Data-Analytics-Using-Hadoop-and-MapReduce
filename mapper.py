#!/usr/bin/env python3
"""Input: city,date,temp_c,humidity,rainfall_mm
Output: city-YYYY-MM <TAB> temp,rain,humidity"""
import sys

for line in sys.stdin:
    parts = line.strip().split(",")
    if len(parts) != 5 or parts[0] == "city":
        continue
    city, date, temp, hum, rain = parts
    try:
        float(temp)
    except ValueError:
        continue
    month = date[:7]  # YYYY-MM (works for ISO dates)
    print(f"{city}-{month}\t{temp},{rain},{hum}")
