"""Load weather CSV into MongoDB (weatherdb.readings)."""
import csv
import sys
from datetime import datetime
from pymongo import MongoClient

URI = "mongodb://localhost:27017"


def main(path):
    client = MongoClient(URI)
    col = client["weatherdb"]["readings"]
    col.drop()
    docs = []
    with open(path, newline="") as f:
        for row in csv.DictReader(f):
            docs.append({
                "city": row["city"],
                "date": datetime.strptime(row["date"], "%Y-%m-%d"),
                "temp_c": float(row["temp_c"]),
                "humidity": float(row["humidity"]),
                "rainfall_mm": float(row["rainfall_mm"]),
            })
    col.insert_many(docs)
    col.create_index([("city", 1), ("date", 1)])
    print(f"Inserted {len(docs)} documents")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Usage: python load_to_mongo.py <csv_file>")
    main(sys.argv[1])
