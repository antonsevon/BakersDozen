package engine

class WaveController(val waveManager: WaveManager, val waypoints: Vector[(Double, Double)]):
  private var spawnIndex = 0
  private var timer = 0

  def getNextEnemy() =
    timer += 1

    if timer >= waveManager.delayBetweenEnemy && !waveManager.allSpawned then
      timer = 0
      val enemy = waveManager.currentEnemy
      waveManager.nextEnemy()
      enemy
    else None

  def waveIsCleared(activeEnemies: Int) =
    waveManager.allSpawned && activeEnemies == 0


