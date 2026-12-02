#!/usr/bin/env bash
# Export MongoDB readings to CSV and push to HDFS.
set -euo pipefail
mongoexport --db weatherdb --collection readings --type=csv \
  --fields city,date,temp_c,humidity,rainfall_mm --noHeaderLine \
  --out /tmp/weather_export.csv
hdfs dfs -mkdir -p /weather/input
hdfs dfs -put -f /tmp/weather_export.csv /weather/input/
hdfs dfs -rm -r -f /weather/output || true
echo "Exported to HDFS: /weather/input"
