package entities

import engine.GameWorld
import entities.EnemyType.{BossDoughnut, Croissant, Doughnut, IceCream}
import scalafx.scene.image.Image
import ui.HealthBar
import utilities.*

import scala.math.*

enum EnemyType(val HP: Double, val speed: Double, val reward: Int, val frames: Seq[Image]):
  case Doughnut extends EnemyType(50, 0.5, 20, Seq(doughnut1, doughnut2, doughnut3, doughnut4))
  case Croissant extends EnemyType(35, 1, 20, Seq(croissant1, croissant2, croissant3, croissant4))
  case IceCream extends EnemyType(100, 0.4, 30, Seq(iceCream1, iceCream2, iceCream3, iceCream4))
  case BossDoughnut extends EnemyType(300, 0.3, 50, Seq(doughnut1, doughnut2, doughnut3, doughnut4))

trait Enemy(val waypoints: Vector[(Double, Double)], val enemyType: EnemyType, waveDifficulty: Double, lvlDifficulty: Double):
  if waypoints.isEmpty then throw new IllegalArgumentException("Enemy needs waypoints!")

  var x = waypoints.head._1
  var y = waypoints.head._2

  private val maxHP = enemyType.HP * lvlDifficulty
  private var currentHP: Double = maxHP * waveDifficulty
  var baseSpeed: Double = enemyType.speed
  var currentSpeed: Double = baseSpeed
  var reward: Int = enemyType.reward
  var atGoal = false
  var isAlive = true
  
  var isSlowed = false
  var slowTimer: Double = 0
  
  var nextTargetIndx = 0
  var target = waypoints(nextTargetIndx)
  val healthBar = new HealthBar(this)
  
  var iceCreamRange: Double = 1.5 * Config.tileSize

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0
  var deathAnimFrame = 0
  val animationSpeed = Config.animationSpeed
  val deathFrames = Array(death1, death2, death3, death4)
  
    // Updates the state of an enemy
  def update(): Unit =
    updateStatus()
    updateAnimation()
    move()

  // Updates the animation if frameclock >= the animation speed
  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      if isAlive then
        currentAnimFrame = (currentAnimFrame + 1) % enemyType.frames.length
      else
        if deathAnimFrame < deathFrames.length then
          deathAnimFrame += 1
    
  // Returns the enemy's current health points
  def getHP = this.currentHP

  // Handles the movement logic of the enemy
  def move() = 
    if nextTargetIndx < waypoints.length then
      target = waypoints(nextTargetIndx)
      val (targetX, targetY) = target

      // Calculates the distance to the waypoint from location
      val distX = targetX - x
      val distY = targetY - y
      val distance = hypot(distX, distY)

      // If close enough to the next waypoint (distance < speed), update the location to the waypoint coordinates,
      // else get the location by vector normalization
      // else the enemy is at the final waypoint (goal)
      if distance < currentSpeed then
        x = targetX
        y = targetY
        nextTargetIndx += 1
      else
        if distance > 0 then
          x += (distX / distance) * currentSpeed
          y += (distY / distance) * currentSpeed
    else atGoal = true

  // Substracts the amount from enemy's HP
  def takeDamage(amount: Double) =
    currentHP -= amount
    if currentHP <= 0 then isAlive = false

  // Applies a slowing effect on this enemy
  def applySlowing(amount: Double, duration: Double) =
    currentSpeed = baseSpeed * amount
    slowTimer = duration
    isSlowed = true
    
  // Updates the enemy's status regarding slowing
  def updateStatus() =
    if slowTimer > 0 then
      slowTimer -= 1
      if slowTimer == 0 then
        currentSpeed = baseSpeed
        isSlowed = false

  // Defines the multiplier used in the Ice Cream's freeze method
  def iceCreamSlowing: Double =
    var multiplier = 1

    if waveDifficulty <= 10 then multiplier = 1
    else if waveDifficulty <= 20 then multiplier = 2
    else multiplier = 3

    2 * multiplier


class Doughnut(waypoints: Vector[(Double, Double)], wDifficulty: Double, lDifficulty: Double) extends Enemy(waypoints, Doughnut, wDifficulty, lDifficulty)

class Croissant(waypoints: Vector[(Double, Double)], wDifficulty: Double, lDifficulty: Double) extends Enemy(waypoints, Croissant, wDifficulty, lDifficulty)

class IceCream(waypoints: Vector[(Double, Double)], wDifficulty: Double, lDifficulty: Double) extends Enemy(waypoints, IceCream, wDifficulty, lDifficulty):

  // Applies a freeze effect to towers in range
  def freeze(engine: GameWorld) =
    engine.towers.foreach( tower =>
      if hypot( (this.x - tower.x), (this.y - tower.y) ) <= iceCreamRange then
        tower.applySlowing(iceCreamSlowing)
    )

class BossDoughnut(waypoints: Vector[(Double, Double)], wDifficulty: Double, lDifficulty: Double) extends Enemy(waypoints, BossDoughnut, wDifficulty, lDifficulty)