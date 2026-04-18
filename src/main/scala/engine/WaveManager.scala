package engine

import entities.EnemyType

import ujson.*
import scala.io.Source

class WaveManager:
  var waveIndex: Int = 0
  var waveAmount: Int = 0
  var delayBetweenEnemy: Int = 120
  var waveDifficulty: Double = 0
  var waveEnemies: Vector[String] = Vector()
  var enemyIndex = 0

  // Gets the current enemy to be spawned
  def currentEnemy: Option[EnemyType] =
    if enemyIndex < waveEnemies.length then
      waveEnemies(enemyIndex) match
        case "doughnut"  => Some(EnemyType.Doughnut)
        case "croissant" => Some(EnemyType.Croissant)
        case "icecream"  => Some(EnemyType.IceCream)
        case "bossDoughnut" => Some(EnemyType.BossDoughnut)
        case _           => None
    else None

  // Incereases the enemy index by one and moves to the next enemy
  def nextEnemy() = enemyIndex += 1

  // Returns the enemy count of the wave
  def enemyCount = waveEnemies.length

  // Tells if all enemies from the wave have been spawned
  def allSpawned = enemyIndex >= enemyCount

  // Loads waves from the json file
  def loadWave(filename: String) =
    val raw = Source.fromFile(filename).getLines().mkString
    val json = ujson.read(raw)
    val waves = json("waves").arr
    waveAmount = waves.length

    if waveIndex < waveAmount then
      val waveData = waves(waveIndex)
      waveEnemies = waveData("enemyType").arr.map(_.str).toVector
      enemyIndex = 0
      delayBetweenEnemy = (waveData("delay").num * 60).toInt
      waveDifficulty = waveData("waveDifficulty").num


