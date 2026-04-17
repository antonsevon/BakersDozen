package entities.towers

import engine.GameEngine
import entities.Enemy
import entities.projectiles.Piping
import entities.towers.TowerType.PipingBag
import utilities.*

import scala.math.hypot

class PipingBag(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, PipingBag):
  var effectTime: Double = 5 * 60 // seconds * fps
  var effectAmount: Double = 0.7
  
  level1Frames = Seq(pipingBag1_lvl1, pipingBag2_lvl1, pipingBag3_lvl1, pipingBag4_lvl1)
  level2Frames = Seq(pipingBag1_lvl2, pipingBag2_lvl2, pipingBag3_lvl2, pipingBag4_lvl2)
  level3Frames = Seq(pipingBag1_lvl3, pipingBag2_lvl3, pipingBag3_lvl3, pipingBag4_lvl3)
  currentFrames = level1Frames
  upgradeCost = 230

  // Shoots at a target
  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( target =>
      val projectile = new Piping(this.x, this.y, this, target, engine)
      activeProjectiles += projectile
    )

  // Upgrades the tower
  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 270
      effectAmount = 0.5
      fireRate = 45
      effectTime *= 1.2
    else if level == 3 then
      effectAmount = 0.4
      fireRate = 40

    normalFireRate = fireRate

  // First tries to find an enemy not slowed, if none then picks a slowed one
  override def findTargetEnemy(enemies: Seq[Enemy]): Option[Enemy] =
    val notSlowed = enemies.find( enemy =>
      !enemy.isSlowed && enemy.isAlive && hypot( (enemy.x - x), (enemy.y - y) ) <= range
    )

    if notSlowed.isDefined then notSlowed
    else enemies.find( enemy =>
      enemy.isAlive && hypot( (enemy.x - x), (enemy.y - y) ) <= range
    )