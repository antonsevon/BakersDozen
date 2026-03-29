import EnemyType.{Doughnut, TestEnemy}

import scala.math.*

enum EnemyType(val HP: Double, val speed: Double, val reward: Int):
  case Doughnut extends EnemyType(150, 0.5, 15)
  case TestEnemy extends EnemyType(50, 1, 15)

trait Enemy(val waypoints: Vector[(Double, Double)], val enemyType: EnemyType):
  if waypoints.isEmpty then throw new IllegalArgumentException("Enemy needs waypoints!")

  var x = waypoints.head._1
  var y = waypoints.head._2

  private var HP: Double = enemyType.HP
  var baseSpeed: Double = enemyType.speed
  var currentSpeed: Double = baseSpeed
  var slowTimer: Int = 0
  var reward: Int = enemyType.reward
  var atGoal = false
  var isAlive = true
  var isSlowed = false

  var nextTargetIndx = 0
  var target = waypoints(nextTargetIndx)

  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0
  val animationSpeed = 15

  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % 3

  def applySlowing(amount: Double, duration: Int) =
    currentSpeed = baseSpeed * amount
    slowTimer = duration
    isSlowed = true

  def updateStatus() =
    if slowTimer > 0 then
      slowTimer -= 1
      if slowTimer == 0 then
        currentSpeed = baseSpeed
        isSlowed = false

  // Updates the state of an enemy
  def update(): Unit =
    updateStatus()
    updateAnimation()

    // Gets the index of the next waypoint, if enemy isn't on the last one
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
    HP -= amount
    if HP <= 0 then isAlive = false

class Doughnut(waypoints: Vector[(Double, Double)]) extends Enemy(waypoints, Doughnut)
class TestEnemy(waypoints: Vector[(Double, Double)]) extends Enemy(waypoints, TestEnemy)