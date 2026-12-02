# Weather Data Analytics using Hadoop, MapReduce & MongoDB

**Author:** Satyakam Patnaik

Analyze weather records (temperature, humidity, rainfall) at scale using
**MongoDB** for storage and **MapReduce** (MongoDB's built-in and Hadoop) for processing.

## Architecture

```
CSV weather data -> load_to_mongo.py -> MongoDB (weatherdb.readings)
                                           |-> mongo mapReduce / aggregation
                                           |-> export -> HDFS -> Hadoop Streaming MapReduce
                                           |-> Mongo-Hadoop connector (Java MapReduce)
                                                          |
                                                 Results -> MongoDB (weatherdb.monthly_stats)
```

## Project Structure

```
data/sample_weather.csv          Sample dataset
scripts/load_to_mongo.py         Load CSV into MongoDB
scripts/export_to_hdfs.sh        Export Mongo -> CSV -> HDFS
mongodb/mapreduce.js             MongoDB-native MapReduce
mongodb/aggregation.js           Modern aggregation pipeline equivalent
hadoop/streaming/mapper.py       Hadoop Streaming mapper
hadoop/streaming/reducer.py      Hadoop Streaming reducer
hadoop/java/                     Java MapReduce with Mongo-Hadoop connector
```

## Prerequisites

- MongoDB 6+ (`mongosh`), Python 3.9+, Hadoop 3.x, Java 8/11
- `pip install -r requirements.txt`

## Quick Start

```bash
# 1. Load data
python scripts/load_to_mongo.py data/sample_weather.csv

# 2. MongoDB MapReduce
mongosh weatherdb mongodb/mapreduce.js

# 3. Hadoop Streaming
bash scripts/export_to_hdfs.sh
hadoop jar $HADOOP_HOME/share/hadoop/tools/lib/hadoop-streaming-*.jar \
  -files hadoop/streaming/mapper.py,hadoop/streaming/reducer.py \
  -mapper "python3 mapper.py" -reducer "python3 reducer.py" \
  -input /weather/input -output /weather/output
hdfs dfs -cat /weather/output/part-*
```

## Analytics Produced

- Average / min / max temperature per city per month
- Total rainfall per city per month
- Average humidity per city

## Notes

- `db.collection.mapReduce()` is deprecated since MongoDB 5.0; the aggregation
  pipeline (`mongodb/aggregation.js`) is the recommended alternative.
- The Java job needs the [mongo-hadoop](https://github.com/mongodb/mongo-hadoop) connector jar.

## License

MIT (c) Satyakam Patnaik
