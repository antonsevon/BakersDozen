package engine

class WaveController(val waveManager: WaveManager, val waypoints: Vector[(Double, Double)]):
  private var spawnIndex = 0
  private var timer = 0

  // Returns the next enemy
  def getNextEnemy =
    timer += 1

    if timer >= waveManager.delayBetweenEnemy && !waveManager.allSpawned then
      timer = 0
      val enemy = waveManager.currentEnemy
      waveManager.nextEnemy()
      enemy
    else None

  // Tells if the wave has been cleared
  def waveIsCleared(activeEnemies: Int) =
    waveManager.allSpawned && activeEnemies == 0


