package entities.towers

import engine.GameEngine
import entities.projectiles.FlourBomb
import entities.towers.TowerType.FlourMortar
import utilities.*

class FlourMortar(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, FlourMortar):
  var splashRadius: Double = 2 * Config.tileSize
  
  level1Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  level2Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  level3Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  currentFrames = level1Frames
  upgradeCost = 400
  fireFrame = 4

  // Shoots at a target
  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( target =>
      val projectile = new FlourBomb(this.x, this.y, this, target, engine)
      activeProjectiles += projectile
    )

  // Upgrades the tower
  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 500
      fireRate = 180
      splashRadius *= 1.2
    else if level == 3 then
      fireRate = 150

    normalFireRate = fireRate