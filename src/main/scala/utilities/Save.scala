package utilities

import upickle.default.*

import java.io.{File, PrintWriter}
import scala.io.Source

object Save:
  val filePath = "achievements.json"

  def save(data: SaveData) =
    val writer = new PrintWriter(new File(filePath))

    try
      writer.write(write(data, 4))
      writer.flush()
    finally
      writer.close()

  def load(): SaveData =
    val file = new File(filePath)

    if !file.exists then
      SaveData(Map())
    else
      try
        val jsonString = Source.fromFile(file).mkString

        read[SaveData](jsonString)
      catch
        case _: Exception =>
          SaveData(Map())