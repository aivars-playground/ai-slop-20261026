import org.apache.spark.sql.{Dataset, SparkSession}

object Main {
  def main(args: Array[String]): Unit = {

    val spark = SparkSession.builder()
      .master("local[*]") // Run locally with all available cores
      .appName("Simple Application")
      .getOrCreate()

    import spark.implicits._

    val exampleFile = "testdata/wordcount/README_100.md"
    val lines: Dataset[String] = spark.read.textFile(exampleFile).cache()

    val wordCounts: Long = lines
      .flatMap(line => line.split("\\s+"))
      .filter(_.nonEmpty)
      .count()

    println("-->" + wordCounts)
  }
}

