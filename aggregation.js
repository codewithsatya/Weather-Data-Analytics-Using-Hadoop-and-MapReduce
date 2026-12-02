// Run: mongosh weatherdb mongodb/aggregation.js
// Modern replacement for mapReduce.
db.readings.aggregate([
  { $group: {
      _id: { city: "$city", year: { $year: "$date" }, month: { $month: "$date" } },
      avgTemp: { $avg: "$temp_c" },
      minTemp: { $min: "$temp_c" },
      maxTemp: { $max: "$temp_c" },
      avgHumidity: { $avg: "$humidity" },
      totalRain: { $sum: "$rainfall_mm" },
      readings: { $sum: 1 }
  }},
  { $sort: { "_id.city": 1, "_id.year": 1, "_id.month": 1 } },
  { $merge: { into: "monthly_stats_agg", whenMatched: "replace" } }
]);

db.monthly_stats_agg.find().forEach(printjson);
