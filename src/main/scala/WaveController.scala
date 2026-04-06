class WaveController(val waveManager: WaveManager, val waypoints: Vector[(Double, Double)]):
  private var spawnIndex = 0
  private var timer = 0

  def getNextEnemy() =
    timer += 1

    if timer >= waveManager.delayBetweenEnemy && spawnIndex < waveManager.enemyCount then
      timer = 0
      spawnIndex += 1
    else None

  def waveIsCleared(activeEnemies: Int) =
    spawnIndex >= waveManager.enemyCount && activeEnemies == 0


