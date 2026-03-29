import EnemyType.{Doughnut, TestEnemy}
import ujson.*

import scala.io.Source
import scala.collection.mutable.Buffer

class WaveManager:
  var waveIndex: Int = 0
  var enemyCount: Int = 0
  var waveAmount: Int = 0
  var currentEnemy: Option[EnemyType] = None
  var delayBetweenEnemy: Int = 120

  def hasWon = waveIndex == waveAmount // TODO: actually not winnable atm

  def loadWave(filename: String) =
    val raw = Source.fromFile(filename).mkString
    val json = ujson.read(raw)

    waveAmount = json("waveAmount").num.toInt

    if waveIndex < waveAmount then
      val waveData = json("waves")(waveIndex)
      enemyCount = waveData("count").num.toInt
      
      delayBetweenEnemy = (waveData("delay").num * 60).toInt

      currentEnemy = waveData("type").str match
        case "doughnut" => Some(EnemyType.Doughnut)
        case "test"     => Some(EnemyType.TestEnemy)
        case _          => None
