import com.mongodb.hadoop.MongoInputFormat;
import com.mongodb.hadoop.MongoOutputFormat;
import com.mongodb.hadoop.io.BSONWritable;
import com.mongodb.hadoop.util.MongoConfigUtil;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.io.*;
import org.apache.hadoop.mapreduce.*;
import org.bson.BSONObject;
import org.bson.BasicBSONObject;

import java.io.IOException;
import java.util.Calendar;

/** Average temperature per city-month, read from and written to MongoDB. */
public class WeatherMapReduce {

    public static class WeatherMapper
            extends Mapper<Object, BSONObject, Text, DoubleWritable> {
        @Override
        protected void map(Object key, BSONObject doc, Context ctx)
                throws IOException, InterruptedException {
            Calendar cal = Calendar.getInstance();
            cal.setTime((java.util.Date) doc.get("date"));
            String k = doc.get("city") + "-" + cal.get(Calendar.YEAR) + "-"
                    + String.format("%02d", cal.get(Calendar.MONTH) + 1);
            ctx.write(new Text(k),
                    new DoubleWritable(((Number) doc.get("temp_c")).doubleValue()));
        }
    }

    public static class WeatherReducer
            extends Reducer<Text, DoubleWritable, Text, BSONWritable> {
        @Override
        protected void reduce(Text key, Iterable<DoubleWritable> vals, Context ctx)
                throws IOException, InterruptedException {
            double sum = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            int n = 0;
            for (DoubleWritable v : vals) {
                double d = v.get();
                sum += d; min = Math.min(min, d); max = Math.max(max, d); n++;
            }
            BasicBSONObject out = new BasicBSONObject();
            out.put("avgTemp", sum / n);
            out.put("minTemp", min);
            out.put("maxTemp", max);
            out.put("count", n);
            ctx.write(key, new BSONWritable(out));
        }
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        MongoConfigUtil.setInputURI(conf, "mongodb://localhost:27017/weatherdb.readings");
        MongoConfigUtil.setOutputURI(conf, "mongodb://localhost:27017/weatherdb.hadoop_monthly_stats");

        Job job = Job.getInstance(conf, "Weather Analytics");
        job.setJarByClass(WeatherMapReduce.class);
        job.setMapperClass(WeatherMapper.class);
        job.setReducerClass(WeatherReducer.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(DoubleWritable.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(BSONWritable.class);
        job.setInputFormatClass(MongoInputFormat.class);
        job.setOutputFormatClass(MongoOutputFormat.class);
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
