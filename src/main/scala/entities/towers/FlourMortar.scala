package entities.towers

import engine.GameWorld
import entities.Enemy
import entities.projectiles.{FlourBomb, Projectile}
import entities.towers.TowerType.FlourMortar
import utilities.*

class FlourMortar(x: Double, y: Double, col: Int, row: Int, engine: GameWorld) extends Tower(x, y, col, row, FlourMortar):
  var splashRadius: Double = 2 * Config.tileSize
  
  level1Frames = Seq(flourMortar1_lvl1, flourMortar2_lvl1, flourMortar3_lvl1, flourMortar4_lvl1, flourMortar5_lvl1, flourMortar6_lvl1)
  level2Frames = Seq(flourMortar1_lvl2, flourMortar2_lvl2, flourMortar3_lvl2, flourMortar4_lvl2, flourMortar5_lvl2, flourMortar6_lvl2)
  level3Frames = Seq(flourMortar1_lvl3, flourMortar2_lvl3, flourMortar3_lvl3, flourMortar4_lvl3, flourMortar5_lvl3, flourMortar6_lvl3)
  currentFrames = level1Frames
  upgradeCost = 400
  fireFrame = 4

  // Creates a new flour bomb projectile for this tower
  override def newProjectile(target: Enemy, engine: GameWorld) =
    Some(new FlourBomb(this.x, this.y, this, target, engine))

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