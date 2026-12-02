#!/usr/bin/env python3
"""Aggregate per city-month: avg/min/max temp, total rain, avg humidity."""
import sys


def emit(key, t, r, h):
    n = len(t)
    print(f"{key}\tavg_temp={sum(t)/n:.2f}\tmin={min(t):.1f}\tmax={max(t):.1f}"
          f"\train={sum(r):.1f}\tavg_hum={sum(h)/n:.1f}")


current, t, r, h = None, [], [], []
for line in sys.stdin:
    key, val = line.rstrip("\n").split("\t", 1)
    temp, rain, hum = map(float, val.split(","))
    if current and key != current:
        emit(current, t, r, h)
        t, r, h = [], [], []
    current = key
    t.append(temp); r.append(rain); h.append(hum)
if current:
    emit(current, t, r, h)
