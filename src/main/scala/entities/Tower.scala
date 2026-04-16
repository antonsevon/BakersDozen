package entities

import engine.GameEngine
import entities.TowerType.*
import entities.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun, *}
import scalafx.scene.image.Image
import utilities.*

import scala.collection.mutable.Buffer
import scala.math.*

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int, val baseFireRate: Double, val baseProjSpeed: Double, val thumbnail: Image):
  case SprinkleGun extends TowerType(1.5, 50, 100, 60, 3, sprinkleGun1_lvl1)
  case PipingBag extends TowerType(1.3, 15, 150, 50, 3, pipingBag1_lvl1)
  case RollingPin extends TowerType(2, 120, 300, 120, 2, rollingPin1_lvl1)
  case FlourMortar extends TowerType(2.5, 180, 300, 200, 4, flourMortar_lvl1)
  case EggTimer extends TowerType(0, 0, 350, 6000, 0, eggTimer1)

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

  // Slowing
  var normalFireRate: Double = fireRate
  var isSlowed = false
  var slowMult: Double = 1

  // Egg Timer boost vars
  var normalDamage: Double = towerType.baseDamage
  var boostTimer: Double = 0
  var isBoosted = false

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

  def applyBoostTimer() =
    isBoosted = boostTimer > 0
    if isBoosted then boostTimer -= 1

  def applySlowing(amount: Double) =
    slowMult = amount
    isSlowed = true

  def updateStats() =
    var newFireRate = normalFireRate
    damage = normalDamage

    if isBoosted then
      newFireRate /= 1.3
      damage *= 1.5

    if isSlowed then
      newFireRate *= slowMult

    fireRate = newFireRate

    isSlowed = false
    slowMult = 1

  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % currentFrames.length

  // Updates stuff :)
  def update(engine: GameEngine) =
    val target = findTargetEnemy(engine.enemies.toSeq)

    if reloadTime > 0 then
      reloadTime -= 1

      val prevFrame = currentAnimFrame
      updateAnimation()

      if currentAnimFrame == fireFrame && prevFrame != fireFrame then
        shoot(engine)

      if reloadTime == 0 then
        currentAnimFrame = 0
        frameClock = 0

    else if target.isDefined then
      reloadTime = fireRate

      if fireFrame == 0 then
        shoot(engine)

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
  def shoot(engine: GameEngine): Unit

  def sellValue() =
    (this.cost + spentOnUpgrades) / 2

  def upgrade(): Unit =
    if level < 3 then
      spentOnUpgrades += upgradeCost
      damage *= 1.1
      range *= 1.1
      level += 1
      currentFrames = if level == 2 then level2Frames else level3Frames
      normalDamage = damage

  def sell(engine: GameEngine): Unit =
    engine.towers -= this
    engine.player.money += sellValue()
    engine.mapManager.getTileAtPixel(x, y).foreach( _.clearTile() )
    engine.reportSale()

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


  def shoot(engine: GameEngine) = // TODO: Update to feature obstacles
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( t =>
      val projectile = new Sprinkle(this.x, this.y, this, t, engine)
      activeProjectiles += projectile
    )


class PipingBag(x: Double, y: Double, col: Int, row: Int) extends Tower(x, y, col, row, PipingBag):
  level1Frames = Seq(pipingBag1_lvl1, pipingBag2_lvl1, pipingBag3_lvl1, pipingBag4_lvl1)
  level2Frames = Seq(pipingBag2_lvl2, pipingBag2_lvl2, pipingBag3_lvl2, pipingBag4_lvl2)
  level3Frames = Seq(pipingBag1_lvl3, pipingBag2_lvl3, pipingBag3_lvl3, pipingBag4_lvl3)
  currentFrames = level1Frames

  var effectTime: Double = 5 * 60 // seconds * fps
  var effectAmount: Double = 0.7
  upgradeCost = 230

  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( t =>
      val projectile = new Piping(this.x, this.y, this, t, engine)
      activeProjectiles += projectile
    )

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


class RollingPin(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, RollingPin):
  level1Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  level2Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  level3Frames = Seq(rollingPin1_lvl1, rollingPin2_lvl1, rollingPin3_lvl1, rollingPin4_lvl1, rollingPin5_lvl1, rollingPin6_lvl1)
  currentFrames = level1Frames

  upgradeCost = 350

  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( t =>
      val projectile = new Pin(this.x, this.y, this, t, engine)
      activeProjectiles += projectile
    )

  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 450
      fireRate = 100
    else if level == 3 then
      fireRate = 80

    normalFireRate = fireRate


class FlourMortar(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, FlourMortar):
  level1Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  level2Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  level3Frames = Seq(flourMortar_lvl1, flourMortar_lvl2, flourMortar_lvl3, flourMortar_lvl4, flourMortar_lvl5, flourMortar_lvl6)
  currentFrames = level1Frames

  upgradeCost = 400

  fireFrame = 4

  var splashRadius: Double = 2 * Config.tileSize

  def shoot(engine: GameEngine) =
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( t =>
      val projectile = new FlourBomb(this.x, this.y, this, t, engine)
      activeProjectiles += projectile
    )

  override def upgrade(): Unit =
    super.upgrade()

    if level == 2 then
      upgradeCost = 500
      fireRate = 180
      splashRadius *= 1.2
    else if level == 3 then
      fireRate = 150

    normalFireRate = fireRate


class EggTimer(x: Double, y: Double, col: Int, row: Int, engine: GameEngine) extends Tower(x, y, col, row, EggTimer):
  currentFrames = Seq(eggTimer1, eggTimer2, eggTimer3, eggTimer4)

  fireRate = -1
  val boostTime = 15 * 60
  var animationTimer = 0

  override def animationSpeed: Double = Config.animationSpeed

  def shoot(engine: GameEngine): Unit =
    engine.towers.foreach( tower =>
      if tower.towerType != EggTimer then tower.boostTimer = boostTime
    )
    animationTimer = boostTime

  override def updateAnimation(): Unit =
    if animationTimer > 0 then
      frameClock += 1

      if frameClock >= animationSpeed then
        frameClock = 0

        if currentAnimFrame < 1 || currentAnimFrame >= 3 then
          currentAnimFrame = 1
        else
          currentAnimFrame += 1
    else
      currentAnimFrame = 0
      frameClock = 0

  override def update(engine: GameEngine): Unit =
    if reloadTime > 0 then
      reloadTime -= 1

    if animationTimer > 0 then animationTimer -= 1

    updateAnimation()

    activeProjectiles.clear()

  def activate(engine: GameEngine) =
    if reloadTime <= 0 then
      shoot(engine)
      reloadTime = fireRate
