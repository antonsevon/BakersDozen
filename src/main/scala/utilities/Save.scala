package utilities

import upickle.default.*
import java.io.{File, PrintWriter}
import scala.io.Source

object Save:
  val filePath = "achievements.json"

  // Saves the acheivement data
  // Created with the help of AI
  def save(data: SaveData) =
    val writer = new PrintWriter(new File(filePath))

    try
      writer.write(write(data, 4))
      writer.flush()
    finally
      writer.close()

  // Loads the achievement data
  // Created with the help of AI
  def load(): SaveData =
    val file = new File(filePath)

    if !file.exists then
      SaveData(Map())
    else
      try
        val json = Source.fromFile(file).mkString

        read[SaveData](json)
      catch
        case _: Exception =>
          SaveData(Map())