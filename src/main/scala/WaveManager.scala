import ujson.*

import scala.io.Source

class WaveManager:
  
  var waveIndex: Int = 0
  var enemyCount: Int = 0

  def loadWave(filename: String) =
    val raw = Source.fromFile(filename).mkString
    val json = ujson.read(raw)
    
    // val waveAmount = ??? // TODO: Should count the wave amount in json add limit to data
    
    enemyCount = json("waves")(waveIndex)("count").num.toInt

