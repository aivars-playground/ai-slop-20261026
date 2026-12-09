import org.apache.spark.sql.SparkSession

object SparkConnectExample {
  def main(args: Array[String]): Unit = {
    // Connect to the remote Spark Connect server
    val spark = SparkSession.builder()
      .remote("sc://localhost:15002")
      .getOrCreate()

    // Standard DataFrame operations work as usual
    spark.range(10).count()

    spark.stop()
  }
}