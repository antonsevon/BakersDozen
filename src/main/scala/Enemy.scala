import scala.math.*

class Enemy(val waypoints: Vector[(Double, Double)]):

  private var HP: Double = 150.0
  var speed: Double = 0.5
  var reward: Int = 100
  var (x, y) = waypoints.head // Location of the enemy (border of tile)
  var atGoal = false
  var isAlive = true

  var nextTargetIndx = 0
  var target = waypoints(nextTargetIndx)

  // Updates the state of an enemy
  def update(): Unit =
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
      if distance < speed then
        x = targetX
        y = targetY
        nextTargetIndx += 1
      else
        x += (distX / distance) * speed
        y += (distY / distance) * speed
    else atGoal = true

  // Substracts the amount from enemy's HP
  def takeDamage(amount: Double) =
    HP -= amount
    if HP <= 0 then isAlive = false
