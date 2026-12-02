// Run: mongosh weatherdb mongodb/mapreduce.js
// Monthly temperature stats and rainfall per city using MongoDB MapReduce.
const mapFn = function () {
  const key = this.city + "-" + this.date.getFullYear() + "-" +
              String(this.date.getMonth() + 1).padStart(2, "0");
  emit(key, { count: 1, sumTemp: this.temp_c, minTemp: this.temp_c,
              maxTemp: this.temp_c, rain: this.rainfall_mm });
};

const reduceFn = function (key, values) {
  const r = { count: 0, sumTemp: 0, minTemp: Infinity, maxTemp: -Infinity, rain: 0 };
  values.forEach(v => {
    r.count += v.count;
    r.sumTemp += v.sumTemp;
    r.minTemp = Math.min(r.minTemp, v.minTemp);
    r.maxTemp = Math.max(r.maxTemp, v.maxTemp);
    r.rain += v.rain;
  });
  return r;
};

const finalizeFn = function (key, r) {
  r.avgTemp = r.sumTemp / r.count;
  return r;
};

db.readings.mapReduce(mapFn, reduceFn, {
  out: { replace: "monthly_stats" },
  finalize: finalizeFn
});

db.monthly_stats.find().sort({ _id: 1 }).forEach(printjson);
