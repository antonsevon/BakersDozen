import ujson.*

import scala.io.Source

class WaveManager:

  var waveIndex: Int = 0
  var enemyCount: Int = 0
  var waveAmount: Int = 0

  def loadWave(filename: String) =
    val raw = Source.fromFile(filename).mkString
    val json = ujson.read(raw)

    waveAmount = json("waveAmount").num.toInt

    enemyCount = json("waves")(waveIndex)("count").num.toInt

