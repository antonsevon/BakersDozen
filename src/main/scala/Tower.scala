import TowerType.{SprinkleGun, PipingBag}
import scalafx.scene.image.Image

import scala.math.*
import scala.collection.mutable.Buffer

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int, var topFrames: Seq[Image]):
  case SprinkleGun extends TowerType(1.5, 30, 100, Seq(sprinkleGunTop1_lvl1, sprinkleGunTop2_lvl1, sprinkleGunTop3_lvl1, sprinkleGunTop4_lvl1))
  case PipingBag extends TowerType(1.2, 10, 200, Seq(pipingBagTop1_lvl1, pipingBagTop2_lvl1, pipingBagTop3_lvl1, pipingBagTop4_lvl1))

trait Tower(val x: Double, val y: Double, val col: Int, val row: Int, var towerType: TowerType):
  var range: Double = towerType.baseRange * Config.tileSize
  var damage: Double = towerType.baseDamage
  var cost: Int = towerType.cost
  var projSpeed: Double = 4
  var fireRate: Int = 30 // In frames
  var reloadTime = 0
  var level: Int = 1 // 1-3
  var upgradeCost: Int = 0

  var currentAngle: Double = 0

  var activeProjectiles = Buffer[Projectile]()

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0
  val animationSpeed = 15
  var currentFrames = towerType.topFrames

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

  def upgrade(): Unit =
    if level < 3 then
      upgradeCost *= 2
      damage *= 1.5
      range *= 1.3
      level += 1
  // def sell(): Unit

  // def directFire(): Unit

end Tower

class SprinkleGun(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, SprinkleGun):
  val level2Frames = Seq(sprinkleGunTop1_lvl2, sprinkleGunTop2_lvl2, sprinkleGunTop3_lvl2, sprinkleGunTop2_lvl2)
  val level3Frames = Seq(sprinkleGunTop1_lvl3, sprinkleGunTop2_lvl3, sprinkleGunTop3_lvl3, sprinkleGunTop2_lvl3)

  upgradeCost = 100

  def shoot(target: Enemy | Tile) = // TODO: Update to feature obstacles, add firerate constriction
    val projectile = new Sprinkle(this.x, this.y, this, target)
    activeProjectiles += projectile

  override def upgrade(): Unit =
    super.upgrade()
    currentFrames = if level == 2 then level2Frames else level3Frames
    println(s"Upgraded tower. New level: ${this.level}")

class PipingBag(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, PipingBag):
  val level2Frames = Seq(pipingBagTop1_lvl2, pipingBagTop2_lvl2, pipingBagTop3_lvl2, pipingBagTop4_lvl2)
  val level3Frames = Seq(pipingBagTop1_lvl3, pipingBagTop2_lvl3, pipingBagTop3_lvl3, pipingBagTop4_lvl3)

  var effectTime: Int = 8 * 60 // seconds * fps
  var effectAmount: Double = 0.5
  upgradeCost = 150

  override def upgrade(): Unit =
    super.upgrade()
    currentFrames = if level == 2 then level2Frames else level3Frames
    println(s"Upgraded tower. New level: ${this.level}")

  def shoot(target: Enemy | Tile) =
    val projectile = new Piping(this.x, this.y, this, target)
    activeProjectiles += projectile
