import scala.math.hypot

class Projectile(var x: Double, var y: Double, val tower: Tower, target: Enemy | Tile):

  val speed: Double = tower.projSpeed
  var atGoal = false

  def update(): Unit =

    // Gets the target coordinates
    val (targetX, targetY) =
      target match
        case enemy: Enemy => (enemy.x, enemy.y)
        case obstacle: Tile => (obstacle.worldPos()._1, obstacle.worldPos()._2)

    // Calculates the distance between projectile and the target
    val distX = targetX - x
    val distY = targetY - y
    val distance = hypot(distX, distY)

    // Updates the position of the projectile, deleting it if it's at its target
    if distance < speed then
      x = targetX
      y = targetY
      atGoal = true

      target match
        case enemy: Enemy => enemy.takeDamage(tower.damage)
        case obstacle: Tile => ??? //TODO: Add obstacle damage

    else
      x += (distX / distance) * speed
      y += (distY / distance) * speed
