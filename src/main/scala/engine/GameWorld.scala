package engine

import entities.*
import entities.projectiles.Projectile
import entities.towers.Tower
import map.MapManager
import utilities.{Config, Level}

import scala.collection.mutable.Buffer

class GameWorld(val level: Level):
  val tileSize = Config.tileSize
  val player = Player()
  val mapManager = new MapManager(tileSize)
  val waveManager = new WaveManager()
  
  var enemies = Buffer[Enemy]()
  var deadEnemies = Buffer[Enemy]()
  var towers = Buffer[Tower]()
  var projectiles = Buffer[Projectile]()
  
  var spawnedEnemies = 0
  var framesSinceLastSpawn = 0
  var framesSinceLastWave = 0
  val waveDelay = 8 * Config.fps

  var difficultyMult = 1.5
  var selectingDifficulty = false
  var selectedLevel = 0

  var afterWinTimer: Double = 0
  var isPaused = false
  var towerSold = false
  
  player.money = level.startMoney
  val jsonPath = getClass.getResource(s"/levels/${level.file}").getPath
  mapManager.loadMap(jsonPath, waveManager)
  
  // Reports that a sale has happened
  def reportSale() = towerSold = true

  // Upon choosing a level, sets the selected level and selecting difficulty to true
  def onLevelClick(levelNr: Int) =
    selectedLevel = levelNr
    selectingDifficulty = true

  // For each enemy, checks if that enemy has died or reached the goal.
  // If dead, player receives money, if at goal, player takes damage.
  private def checkCollision() =
    enemies.foreach( enemy =>
      if !enemy.isAlive then player.getMoney(enemy)
      else if enemy.atGoal then player.takeDamage()
    )

  // Filters the dead enemies out. Also adds recently deceased enemies to a list of dead enemies for death animation.
  private def filterEnemies() =
    val justDied = enemies.filter( !_.isAlive )

    deadEnemies ++= justDied

    enemies = enemies.filter( enemy =>
      enemy.isAlive && !enemy.atGoal 
    )

    deadEnemies = deadEnemies.filter( enemy =>
      enemy.deathAnimFrame < enemy.deathFrames.length - 1
    )
    
  // Handles transitioning between waves based on the frames since last wave counter. 
  // Updates said counter and calls on loadWave for next wave. 
  // Resets spawned enemies and frames since last wave counters when transitioning wave.
  private def transitionWave() =
    framesSinceLastWave += 1
    if framesSinceLastWave >= waveDelay && waveManager.waveIndex < waveManager.waveAmount - 1 then
      waveManager.waveIndex += 1
      waveManager.loadWave(getClass.getResource(s"/levels/${level.file}").getPath)
      spawnedEnemies = 0
      framesSinceLastWave = 0
    
  // Handles spawning of a single enemy. 
  // Calls on Wave Manager's nextEnemy. 
  // Adds one to the spawned enemies counter.
  private def spawnEnemy() =
    waveManager.currentEnemy.foreach( enemy =>
      enemy match
        case EnemyType.Doughnut => enemies += Doughnut(mapManager.getWaypointsWorld, waveManager.waveDifficulty, difficultyMult)
        case EnemyType.Croissant => enemies += Croissant(mapManager.getWaypointsWorld, waveManager.waveDifficulty, difficultyMult)
        case EnemyType.IceCream => enemies += IceCream(mapManager.getWaypointsWorld, waveManager.waveDifficulty, difficultyMult)
        case EnemyType.BossDoughnut => enemies += BossDoughnut(mapManager.getWaypointsWorld, waveManager.waveDifficulty, difficultyMult)

      waveManager.nextEnemy()
      spawnedEnemies += 1
    )
    
  // Handles spawning of multiple enemies. 
  // Also checks if the wave is over and the dead enemies list is empty. If so, calls on transitionWave.
  private def spawnEnemies() = 
    if waveManager.waveIndex < waveManager.waveAmount then
      if !waveManager.allSpawned then
        framesSinceLastSpawn += 1
        if framesSinceLastSpawn >= waveManager.delayBetweenEnemy then
          spawnEnemy()
          framesSinceLastSpawn = 0
      else if waveOver && deadEnemies.isEmpty then
        transitionWave()

  // Returns the current projectiles.
  def getProjectiles = towers.flatMap(_.activeProjectiles).toSeq

  // Applies the ice cream freezing effect.
  def applyFreezing() =
    enemies.foreach {
      case iceCream: IceCream => iceCream.freeze(this)
      case _ => ()
    }

  // Checks if the wave is over.
  def waveOver = waveManager.allSpawned && enemies.isEmpty

  // Checks if the player has won the level.
  def hasWon =
    var won = false
    val lastWave = waveManager.waveIndex == waveManager.waveAmount - 1

    if lastWave && waveOver && player.isAlive then
      if afterWinTimer == waveDelay then
        won = true
      else
        afterWinTimer += 1

    won
  
  // Updates everything if the player is alive and the game hasn't been won yet. 
  // Calls on other update methods.
  def update(): Unit =
    if player.isAlive && !hasWon then
      spawnEnemies()

      towers.foreach( _.applyBoostTimer() )

      enemies.foreach(_.update())
      deadEnemies.foreach( _.updateAnimation() )
      applyFreezing()
      
      towers.foreach( _.updateStats() )

      towers.foreach(_.update(this))

      checkCollision()
      filterEnemies()