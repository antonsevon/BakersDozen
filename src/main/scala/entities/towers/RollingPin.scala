package entities.towers

import engine.GameEngine
import entities.projectiles.Pin
import entities.towers.TowerType.RollingPin
import utilities.*

class RollingPin(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, RollingPin):
  level1Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  level2Frames = Seq(rollingPin1_lvl2, rollingPin2_lvl2, rollingPin3_lvl2, rollingPin4_lvl2, rollingPin5_lvl2, rollingPin6_lvl2)
  level3Frames = Seq(rollingPin1_lvl3, rollingPin2_lvl3, rollingPin3_lvl3, rollingPin4_lvl3, rollingPin5_lvl3, rollingPin6_lvl3)
  currentFrames = level1Frames
  upgradeCost = 350

  // Shoots at a target
  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( target =>
      val projectile = new Pin(this.x, this.y, this, target, engine)
      activeProjectiles += projectile
    )

  // Upgrades the tower
  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 450
      fireRate = 100
    else if level == 3 then
      fireRate = 80

    normalFireRate = fireRate