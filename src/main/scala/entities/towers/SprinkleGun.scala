package entities.towers

import engine.GameEngine
import entities.projectiles.Sprinkle
import entities.towers.TowerType.SprinkleGun
import utilities.*

class SprinkleGun(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, SprinkleGun):
  level1Frames = Seq(sprinkleGun1_lvl1, sprinkleGun2_lvl1, sprinkleGun3_lvl1, sprinkleGun4_lvl1)
  level2Frames = Seq(sprinkleGun1_lvl2, sprinkleGun2_lvl2, sprinkleGun3_lvl2, sprinkleGun2_lvl2)
  level3Frames = Seq(sprinkleGun1_lvl3, sprinkleGun2_lvl3, sprinkleGun3_lvl3, sprinkleGun2_lvl3)
  currentFrames = level1Frames
  upgradeCost = 200
  fireFrame = 0

  // Upgrades the tower
  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 300
      fireRate = 40
    else if level == 3 then
      fireRate = 25

    normalFireRate = fireRate

  // Shoots at a target
  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( target =>
      val projectile = new Sprinkle(this.x, this.y, this, target, engine)
      activeProjectiles += projectile
    )
