import TowerType.{PipingBag, RollingPin, SprinkleGun}
import scalafx.scene.image.Image

import scala.math.*
import scala.collection.mutable.Buffer

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int, val baseFireRate: Double, val baseProjSpeed: Double, val thumbnail: Image):
  case SprinkleGun extends TowerType(1.5, 50, 100, 40, 3, sprinkleGunTop1_lvl1)
  case PipingBag extends TowerType(1.3, 15, 200, 50, 3, pipingBagTop1_lvl1)
  case RollingPin extends TowerType(2.5, 80, 300, 120, 2, selectedTile2)

trait Tower(val x: Double, val y: Double, val col: Int, val row: Int, var towerType: TowerType):
  var range: Double = towerType.baseRange * Config.tileSize
  var damage: Double = towerType.baseDamage
  var cost: Int = towerType.cost
  var projSpeed: Double = towerType.baseProjSpeed
  var fireRate: Double = towerType.baseFireRate
  var reloadTime: Double = 0
  var level: Int = 1 // 1-3
  var upgradeCost: Int = 0
  var spentOnUpgrades: Int = 0

  var currentAngle: Double = 0

  var activeProjectiles = Buffer[Projectile]()

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0
  val animationSpeed = Config.animationSpeed

  var level1Frames = Seq[Image]()
  var level2Frames = Seq[Image]()
  var level3Frames = Seq[Image]()
  var currentFrames = level1Frames

  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % 3

  // Updates stuff :)
  def update(enemies: Seq[Enemy]) =
    val target = findTargetEnemy(enemies) // TODO: Update with obstacle targeting

    if target.isDefined then 
      updateAnimation()

      if reloadTime > 0 then
        reloadTime -= 1
      else
        target.foreach( target =>
          shoot(target)
          reloadTime = fireRate
        )
    else
      currentAnimFrame = 0
      frameClock = 0

    activeProjectiles.foreach( _.update() )
    activeProjectiles = activeProjectiles.filter( !_.atGoal )

  // Calculates the target enemy
  def findTargetEnemy(enemies: Seq[Enemy]): Option[Enemy] =
    enemies.find( enemy =>
      enemy.isAlive && hypot( (enemy.x - x), (enemy.y - y) ) <= range
    )

  // Calculates the angle between the tower's target and the tower for pointing purposes
  def findAngle(enemies: Seq[Enemy]): Double =
    findTargetEnemy(enemies) match // TODO: Also feature obstacles
      case Some(target) =>
        val xDiff = x - target.x
        val yDiff = y - target.y

        val angle = toDegrees(atan2(yDiff, xDiff))

        if !angle.isNaN && !angle.isInfinity then
          currentAngle = angle

      case None => ()

      currentAngle

  // Shoots at the enemy
  def shoot(target: Enemy | Tile): Unit

  def sellValue() =
    (this.cost + spentOnUpgrades) / 2

  def upgrade(): Unit =
    if level < 3 then
      spentOnUpgrades += upgradeCost
      damage *= 1.3
      range *= 1.2
      level += 1
      fireRate /= 1.4
      currentFrames = if level == 2 then level2Frames else level3Frames

  def sell(engine: GameEngine): Unit =
    engine.towers -= this
    engine.player.money += sellValue()
    engine.mapManager.getTileAtPixel(x, y).foreach( _.clearTile() )

  def directFire(x: Double, y: Double, engine: GameEngine) = // TODO: Do
    val tile = engine.mapManager.getTileAtPixel(x, y)

    tile match
      case Some(enemy: Enemy) => ???
      case Some(obstacle) => ???


end Tower

class SprinkleGun(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, SprinkleGun):
  level1Frames = Seq(sprinkleGunTop1_lvl1, sprinkleGunTop2_lvl1, sprinkleGunTop3_lvl1, sprinkleGunTop4_lvl1)
  level2Frames = Seq(sprinkleGunTop1_lvl2, sprinkleGunTop2_lvl2, sprinkleGunTop3_lvl2, sprinkleGunTop2_lvl2)
  level3Frames = Seq(sprinkleGunTop1_lvl3, sprinkleGunTop2_lvl3, sprinkleGunTop3_lvl3, sprinkleGunTop2_lvl3)
  currentFrames = level1Frames
  upgradeCost = 200

  override def upgrade(): Unit =
    super.upgrade()
    if level == 2 then upgradeCost = 300

  def shoot(target: Enemy | Tile) = // TODO: Update to feature obstacles
    val projectile = new Sprinkle(this.x, this.y, this, target)
    activeProjectiles += projectile

class PipingBag(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, PipingBag):
  level1Frames = Seq(pipingBagTop1_lvl1, pipingBagTop2_lvl1, pipingBagTop3_lvl1, pipingBagTop4_lvl1)
  level2Frames = Seq(pipingBagTop1_lvl2, pipingBagTop2_lvl2, pipingBagTop3_lvl2, pipingBagTop4_lvl2)
  level3Frames = Seq(pipingBagTop1_lvl3, pipingBagTop2_lvl3, pipingBagTop3_lvl3, pipingBagTop4_lvl3)
  currentFrames = level1Frames

  var effectTime: Double = 8 * 60 // seconds * fps
  var effectAmount: Double = 0.5
  upgradeCost = 230

  def shoot(target: Enemy | Tile) =
    val projectile = new Piping(this.x, this.y, this, target)
    activeProjectiles += projectile

  override def upgrade(): Unit =
    super.upgrade()
    if level == 2 then upgradeCost = 270
    effectTime *= 1.1
    effectAmount *= 1.3


class RollingPin(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, RollingPin):
  level1Frames = Seq()
  level2Frames = Seq()
  level3Frames = Seq()

  upgradeCost = 350

  def shoot(target: Enemy | Tile) =
    val projectile = new Pin(this.x, this.y, this, target, engine)
    activeProjectiles += projectile

  override def upgrade(): Unit =
    super.upgrade()
    if level == 2 then upgradeCost = 450