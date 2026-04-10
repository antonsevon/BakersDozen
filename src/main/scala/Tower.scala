import TowerType.{PipingBag, RollingPin, SprinkleGun}
import scalafx.scene.image.Image

import scala.math.*
import scala.collection.mutable.Buffer

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int, val baseFireRate: Double, val baseProjSpeed: Double, val thumbnail: Image):
  case SprinkleGun extends TowerType(1.5, 50, 100, 60, 3, sprinkleGun1_lvl1)
  case PipingBag extends TowerType(1.3, 15, 150, 50, 3, pipingBag1_lvl1)
  case RollingPin extends TowerType(2, 100, 300, 120, 2, rollingPin1_lvl1)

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
  var normalFireRate: Double = fireRate
  var isSlowed = false

  var currentAngle: Double = 0

  var activeProjectiles = Buffer[Projectile]()

  var level1Frames = Seq[Image]()
  var level2Frames = Seq[Image]()
  var level3Frames = Seq[Image]()
  var currentFrames = level1Frames
  var fireFrame = 2

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0

  def animationSpeed = fireRate / (currentFrames.length).toDouble

  def applySlowing(amount: Double) =
    fireRate = normalFireRate * amount
    isSlowed = true

  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % currentFrames.length

  // Updates stuff :)
  def update(enemies: Seq[Enemy]) =
    val target = findTargetEnemy(enemies) // TODO: Update with obstacle targeting

    if reloadTime > 0 then
      reloadTime -= 1

      val prevFrame = currentAnimFrame
      updateAnimation()

      if currentAnimFrame == fireFrame && prevFrame != fireFrame then
        target.foreach( target => shoot(target) )

      if reloadTime == 0 then
        currentAnimFrame = 0
        frameClock = 0

    else if target.isDefined then
      reloadTime = fireRate

      if fireFrame == 0 then
        target.foreach( target => shoot(target) )

      updateAnimation()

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

        val angle = toDegrees(atan2(yDiff, xDiff)) - 90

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
      damage *= 1.1
      range *= 1.1
      level += 1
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
  level1Frames = Seq(sprinkleGun1_lvl1, sprinkleGun2_lvl1, sprinkleGun3_lvl1, sprinkleGun4_lvl1)
  level2Frames = Seq(sprinkleGun1_lvl2, sprinkleGun2_lvl2, sprinkleGun3_lvl2, sprinkleGun2_lvl2)
  level3Frames = Seq(sprinkleGun1_lvl3, sprinkleGun2_lvl3, sprinkleGun3_lvl3, sprinkleGun2_lvl3)
  currentFrames = level1Frames
  upgradeCost = 200
  fireFrame = 0

  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 300
      fireRate = 40
    else if level == 3 then
      fireRate = 25

    normalFireRate = fireRate


  def shoot(target: Enemy | Tile) = // TODO: Update to feature obstacles
    val projectile = new Sprinkle(this.x, this.y, this, target)
    activeProjectiles += projectile

class PipingBag(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, PipingBag):
  level1Frames = Seq(pipingBag1_lvl1, pipingBag2_lvl1, pipingBag3_lvl1, pipingBag4_lvl1)
  level2Frames = Seq(pipingBag2_lvl2, pipingBag2_lvl2, pipingBag3_lvl2, pipingBag4_lvl2)
  level3Frames = Seq(pipingBag1_lvl3, pipingBag2_lvl3, pipingBag3_lvl3, pipingBag4_lvl3)
  currentFrames = level1Frames

  var effectTime: Double = 5 * 60 // seconds * fps
  var effectAmount: Double = 0.7
  upgradeCost = 230

  def shoot(target: Enemy | Tile) =
    val projectile = new Piping(this.x, this.y, this, target)
    activeProjectiles += projectile

  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 270
      effectAmount = 0.5
      fireRate = 45
      effectTime *= 1.2
    else if level == 3 then
      effectAmount = 0.3
      fireRate = 40

    normalFireRate = fireRate


class RollingPin(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, RollingPin):
  level1Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  level2Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  level3Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  currentFrames = level1Frames

  upgradeCost = 350

  def shoot(target: Enemy | Tile) =
    val projectile = new Pin(this.x, this.y, this, target, engine)
    activeProjectiles += projectile

  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 450
      fireRate = 100
    else if level == 3 then
      fireRate = 80

    normalFireRate = fireRate
