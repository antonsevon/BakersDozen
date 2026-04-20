package entities.towers

import engine.GameWorld
import entities.*
import entities.projectiles.Projectile
import utilities.*
import scalafx.scene.image.Image

import scala.collection.mutable.Buffer
import scala.math.*

enum TowerType(val baseRange: Double, val baseDamage: Double, val cost: Int, val baseFireRate: Double, val baseProjSpeed: Double, val thumbnail: Image):
  case SprinkleGun extends TowerType(1.5, 50, 100, 60, 3, sprinkleGun1_lvl1)
  case PipingBag extends TowerType(1.3, 15, 150, 50, 3, pipingBag1_lvl1)
  case RollingPin extends TowerType(2, 120, 300, 120, 2, rollingPin1_lvl1)
  case FlourMortar extends TowerType(2.5, 180, 300, 200, 4, flourMortar1_lvl1)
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
  
  var activeProjectiles = Buffer[Projectile]()

  // Slowing
  var normalFireRate: Double = fireRate
  var isSlowed = false
  var slowMult: Double = 1

  // Egg Timer boost vars
  var normalDamage: Double = towerType.baseDamage
  var boostTimer: Double = 0
  var isBoosted = false

  var currentAngle: Double = 0

  // Animation
  var level1Frames = Seq[Image]()
  var level2Frames = Seq[Image]()
  var level3Frames = Seq[Image]()
  var currentFrames = level1Frames
  var fireFrame = 2

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0

  // Defines the speed of the animation
  def animationSpeed = fireRate / (currentFrames.length).toDouble

  // Applies a boost effect on the tower
  def applyBoostTimer() =
    isBoosted = boostTimer > 0
    if isBoosted then boostTimer -= 1

  // Applies a slowing effect on the tower
  def applySlowing(amount: Double) =
    slowMult = amount
    isSlowed = true

  // Updates the status of the tower regards to slowing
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

  // Updates the tower's animation if frameclock >= the animation speed
  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % currentFrames.length

  // Updates the tower and projectiles. Matches animation to shooting time logic
  def update(engine: GameWorld) =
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

  // Finds the target enemy based on towers range
  def findTargetEnemy(enemies: Seq[Enemy]): Option[Enemy] =
    enemies.find( enemy =>
      enemy.isAlive && hypot( (enemy.x - x), (enemy.y - y) ) <= range
    )

  // Calculates the angle between the tower's target and the tower for pointing purposes
  def findAngle(enemies: Seq[Enemy]): Double =
    findTargetEnemy(enemies) match
      case Some(target) =>
        val xDiff = x - target.x
        val yDiff = y - target.y
        val angle = toDegrees(atan2(yDiff, xDiff)) - 90

        if !angle.isNaN && !angle.isInfinity then
          currentAngle = angle

      case None => ()

      currentAngle

  // Used for creating tower-specific projectiles.
  def newProjectile(target: Enemy, engine: GameWorld): Option[Projectile]

  // Shoots at the enemy
  def shoot(engine: GameWorld): Unit = 
    val targets = engine.enemies.toSeq
    val target = findTargetEnemy(targets)

    target.foreach( target =>
      val projectile = newProjectile(target, engine)
      projectile.foreach( activeProjectiles += _ )
    )

  // Defines the sell value of the tower
  def sellValue() = (this.cost + spentOnUpgrades) / 2

  // Defines if the tower can be upgraded.
  def upgradeAvailable = level < 3 && towerType != TowerType.EggTimer
  
  // Upgrades the tower
  def upgrade(): Unit =
    if upgradeAvailable then
      spentOnUpgrades += upgradeCost
      damage *= 1.1
      range *= 1.1
      level += 1
      currentFrames = if level == 2 then level2Frames else level3Frames
      normalDamage = damage

  // Sells the tower, adds money to player, clears the tower's old tile and reports the sale for achievement purposes
  def sell(engine: GameWorld): Unit =
    engine.towers -= this
    engine.player.money += sellValue()
    engine.mapManager.getTileAtPixel(x, y).foreach( _.clearTile() )
    engine.reportSale()